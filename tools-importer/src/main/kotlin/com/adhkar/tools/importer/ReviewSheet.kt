package com.adhkar.tools.importer

/**
 * CSV helpers for the human review workflow.
 *
 * 1. `review-sheet` writes every seed entry as a CSV row.
 * 2. The owner / scholar edits columns: repeat_count, verified, grading,
 *    virtue_note, window_override, category_override.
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
        val problems: List<String>,
    )

    fun apply(seed: SeedFile, csvText: String): ReviewResult {
        val rows = parse(csvText)
        check(rows.isNotEmpty()) { "Review sheet is empty" }
        val header = rows.first().map { it.trim().lowercase() }
        fun col(name: String) = header.indexOf(name)

        val idCol = col("id").also { check(it >= 0) { "Review sheet has no id column" } }
        val repeatCol = col("repeat_count")
        val verifiedCol = col("verified")
        val gradingCol = col("grading")
        val noteCol = col("virtue_note")
        val windowCol = col("window_override")
        val categoryCol = col("category_override")

        val original = seed.entries.associateBy { it.id }
        val updated = original.toMutableMap()
        val problems = mutableListOf<String>()
        var repeatChanges = 0
        var windowMoves = 0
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
                if (raw.isNotEmpty() && raw != entry.window) {
                    if (raw in WindowMapping.timelineWindowIds || raw == "none") {
                        windowMoves++
                        entry = entry.copy(window = raw)
                    } else {
                        problems.add("Row $rowNo ($id): window_override '$raw' is not a known window id (kept ${start.window})")
                    }
                }
            }

            if (categoryCol >= 0) {
                val raw = cells.getOrNull(categoryCol)?.trim()?.uppercase().orEmpty()
                if (raw.isEmpty() || raw == entry.category) {
                    // unchanged
                } else if (raw.matches(Regex("[A-Z0-9_]+"))) {
                    categoryMoves++
                    entry = entry.copy(category = raw)
                } else {
                    problems.add("Row $rowNo ($id): category_override '$raw' must be A-Z, 0-9 and underscores (kept ${start.category})")
                }
            }

            updated[id] = entry
        }

        val outEntries = seed.entries.map { updated.getValue(it.id) }
        return ReviewResult(
            seed = seed.copy(entries = outEntries),
            verifiedCount = outEntries.count { it.verified },
            gradingCount = outEntries.count { it.grading.isNotBlank() },
            noteCount = outEntries.count { it.virtueNote.isNotBlank() },
            repeatCountChanges = repeatChanges,
            windowMoves = windowMoves,
            categoryMoves = categoryMoves,
            problems = problems,
        )
    }
}
