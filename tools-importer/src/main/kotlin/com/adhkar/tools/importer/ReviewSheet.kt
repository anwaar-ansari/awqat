package com.adhkar.tools.importer

/**
 * CSV helpers for the human review workflow.
 *
 * 1. `review-sheet` writes every seed entry as a CSV row.
 * 2. The owner / scholar edits columns: repeat_count, verified, essential,
 *    grading, virtue_note, window_override, category_override.
 *    `window_override` may list several windows separated by `|`
 *    (e.g. "fajr_morning|asr_evening"): the entry stays in the first window
 *    and is duplicated into the others with ids "<id>-<window>". When several
 *    windows are given, `category_override` may give one category per window
 *    ("MORNING|EVENING").
 * 3. `apply-review <csv>` applies those edits to a freshly built seed and
 *    writes tools/output/seed_reviewed.json — never copied into the app
 *    automatically.
 *
 * Structural edits (text, translation, etc.) are deliberately not supported
 * here: they must come from an approved source, never be typed into a sheet.
 */
object ReviewCsv {

    val HEADER = listOf(
        "id",
        "window",
        "category",
        "variant",
        "source",
        "repeat_count",
        "verified",
        "essential",
        "grading",
        "virtue_note",
        "window_override",
        "category_override",
    )

    fun escape(value: String): String {
        val needsQuotes = value.any { it == ',' || it == '"' || it == '\n' || it == '\r' }
        val doubled = value.replace("\"", "\"\"")
        return if (needsQuotes) "\"$doubled\"" else doubled
    }

    /** RFC-4180 style parser: quoted fields, doubled quotes, embedded newlines, CRLF or LF. */
    fun parse(text: String): List<List<String>> {
        val rows = mutableListOf<List<String>>()
        var row = mutableListOf<String>()
        val field = StringBuilder()
        var inQuotes = false
        val s = text.removePrefix("\uFEFF")
        var i = 0
        while (i < s.length) {
            val c = s[i]
            if (inQuotes) {
                if (c == '"') {
                    if (i + 1 < s.length && s[i + 1] == '"') {
                        field.append('"')
                        i++
                    } else {
                        inQuotes = false
                    }
                } else {
                    field.append(c)
                }
            } else {
                when (c) {
                    '"' -> inQuotes = true
                    ',' -> {
                        row.add(field.toString())
                        field.setLength(0)
                    }
                    '\r' -> Unit
                    '\n' -> {
                        row.add(field.toString())
                        field.setLength(0)
                        rows.add(row)
                        row = mutableListOf()
                    }
                    else -> field.append(c)
                }
            }
            i++
        }
        if (field.isNotEmpty() || row.isNotEmpty()) {
            row.add(field.toString())
            rows.add(row)
        }
        return rows.filter { r -> r.any { it.isNotBlank() } }
    }

    fun sheet(seed: SeedFile): String = buildString {
        appendLine(HEADER.joinToString(","))
        seed.entries.forEach { e ->
            appendLine(
                listOf(
                    e.id,
                    e.window,
                    e.category,
                    e.variant,
                    e.source,
                    e.repeatCount.toString(),
                    e.verified.toString(),
                    e.essential.toString(),
                    e.grading,
                    e.virtueNote,
                    "",
                    "",
                ).joinToString(",") { escape(it) },
            )
        }
    }

    data class ReviewResult(
        val seed: SeedFile,
        val verifiedCount: Int,
        val gradingCount: Int,
        val noteCount: Int,
        val repeatCountChanges: Int,
        val windowMoves: Int,
        val categoryMoves: Int,
        val duplicatesCreated: Int,
        val problems: List<String>,
    )

    private val CATEGORY_PATTERN = Regex("[A-Z0-9_]+")
    private val VALID_WINDOWS = WindowMapping.timelineWindowIds + "none"

    fun apply(seed: SeedFile, csvText: String): ReviewResult {
        val rows = parse(csvText)
        check(rows.isNotEmpty()) { "Review sheet is empty" }
        val header = rows.first().map { it.trim().lowercase() }
        fun col(name: String) = header.indexOf(name)

        val idCol = col("id").also { check(it >= 0) { "Review sheet has no id column" } }
        val repeatCol = col("repeat_count")
        val verifiedCol = col("verified")
        val essentialCol = col("essential")
        val gradingCol = col("grading")
        val noteCol = col("virtue_note")
        val windowCol = col("window_override")
        val categoryCol = col("category_override")

        val original = seed.entries.associateBy { it.id }
        val updated = original.toMutableMap()
        val windowPlan = mutableMapOf<String, List<String>>()
        val categoryPlan = mutableMapOf<String, List<String>>()
        val problems = mutableListOf<String>()
        var repeatChanges = 0
        var categoryMoves = 0

        rows.drop(1).forEachIndexed { index, cells ->
            val rowNo = index + 2
            val id = cells.getOrNull(idCol)?.trim().orEmpty()
            if (id.isBlank()) return@forEachIndexed
            val start = original[id]
            if (start == null) {
                problems.add("Row $rowNo: unknown id '$id' (skipped)")
                return@forEachIndexed
            }
            var entry = start

            if (repeatCol >= 0) {
                val raw = cells.getOrNull(repeatCol)?.trim().orEmpty()
                if (raw.isNotEmpty()) {
                    val n = raw.toIntOrNull()
                    if (n == null || n < 1) {
                        problems.add("Row $rowNo ($id): repeat_count '$raw' is not a whole number >= 1 (kept ${start.repeatCount})")
                    } else if (n != entry.repeatCount) {
                        repeatChanges++
                        entry = entry.copy(repeatCount = n)
                    }
                }
            }

            if (verifiedCol >= 0) {
                when (cells.getOrNull(verifiedCol)?.trim()?.lowercase().orEmpty()) {
                    "" -> Unit
                    "true", "yes", "1", "y" -> entry = entry.copy(verified = true)
                    "false", "no", "0", "n" -> entry = entry.copy(verified = false)
                    else -> problems.add("Row $rowNo ($id): verified must be true or false (kept ${start.verified})")
                }
            }

            if (essentialCol >= 0) {
                when (cells.getOrNull(essentialCol)?.trim()?.lowercase().orEmpty()) {
                    "" -> Unit
                    "true", "yes", "1", "y" -> entry = entry.copy(essential = true)
                    "false", "no", "0", "n" -> entry = entry.copy(essential = false)
                    else -> problems.add("Row $rowNo ($id): essential must be true or false (kept ${start.essential})")
                }
            }

            if (gradingCol >= 0) {
                val value = cells.getOrNull(gradingCol)?.trim().orEmpty()
                if (value != entry.grading) entry = entry.copy(grading = value)
            }

            if (noteCol >= 0) {
                val value = cells.getOrNull(noteCol)?.trim().orEmpty()
                if (value != entry.virtueNote) entry = entry.copy(virtueNote = value)
            }

            if (windowCol >= 0) {
                val raw = cells.getOrNull(windowCol)?.trim()?.lowercase().orEmpty()
                if (raw.isNotEmpty()) {
                    val windows = raw.split('|').map { it.trim() }.filter { it.isNotEmpty() }
                    val invalid = windows.filter { it !in VALID_WINDOWS }
                    if (windows.isEmpty() || invalid.isNotEmpty()) {
                        problems.add("Row $rowNo ($id): window_override '$raw' contains an unknown window (kept ${start.window})")
                    } else if (windows != listOf(entry.window)) {
                        windowPlan[id] = windows.distinct()
                    }
                }
            }

            if (categoryCol >= 0) {
                val raw = cells.getOrNull(categoryCol)?.trim().orEmpty()
                if (raw.isNotEmpty()) {
                    val cats = raw.split('|').map { it.trim().uppercase() }
                    if (cats.any { !CATEGORY_PATTERN.matches(it) }) {
                        problems.add("Row $rowNo ($id): category_override '$raw' must be A-Z, 0-9 and underscores (kept ${start.category})")
                    } else {
                        categoryPlan[id] = cats
                    }
                }
            }

            updated[id] = entry
        }

        // Assemble: apply first window/category to the original entry and
        // duplicate into any additional windows.
        val seenIds = original.keys.toMutableSet()
        val outEntries = mutableListOf<SeedEntry>()
        var windowMoves = 0
        var duplicates = 0
        for (entry in seed.entries) {
            val base = updated.getValue(entry.id)
            val windows = windowPlan[entry.id] ?: listOf(entry.window)
            val cats = categoryPlan[entry.id]
            if (windows.size > 1 && cats != null && cats.size != 1 && cats.size != windows.size) {
                problems.add("${entry.id}: category_override has ${cats.size} parts for ${windows.size} windows (using original category where missing)")
            }
            fun categoryFor(index: Int): String = when {
                cats == null -> if (index == 0) base.category else entry.category
                cats.size == 1 -> if (index == 0) cats[0] else entry.category
                index < cats.size -> cats[index]
                else -> entry.category
            }

            val firstWindow = windows.first()
            val firstCategory = categoryFor(0)
            if (firstWindow != entry.window) windowMoves++
            if (firstCategory != entry.category) categoryMoves++
            val first = base.copy(window = firstWindow, category = firstCategory)
            outEntries.add(first)

            windows.drop(1).forEachIndexed { offset, window ->
                val index = offset + 1
                val cat = categoryFor(index)
                if (cat != entry.category) categoryMoves++
                val dupId = "${entry.id}-$window"
                if (!seenIds.add(dupId)) {
                    problems.add("${entry.id}: cannot duplicate into $window (id $dupId already exists)")
                } else {
                    duplicates++
                    outEntries.add(first.copy(id = dupId, window = window, category = cat))
                }
            }
        }

        return ReviewResult(
            seed = seed.copy(entries = outEntries),
            verifiedCount = outEntries.count { it.verified },
            gradingCount = outEntries.count { it.grading.isNotBlank() },
            noteCount = outEntries.count { it.virtueNote.isNotBlank() },
            repeatCountChanges = repeatChanges,
            windowMoves = windowMoves,
            categoryMoves = categoryMoves,
            duplicatesCreated = duplicates,
            problems = problems,
        )
    }
}
