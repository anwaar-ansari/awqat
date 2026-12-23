package com.adhkar.tools.importer

import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.decodeFromJsonElement
import java.io.File
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.security.MessageDigest
import java.time.Instant

/**
 * OpenDua import tooling. Runs on the developer machine; never in the APK.
 *
 * Commands (run via `gradlew :tools-importer:run --args="<command>"`):
 *  - dry-run    download the pinned catalogue (cached), analyse the mapping
 *               and write a review report to docs/content-review/.
 *  - emit-seed  also write a full seed JSON to tools/output/ for approval.
 *               The seed is NEVER copied into the app automatically; the
 *               user reviews it and copies it into app assets on approval.
 *  - crosscheck skeleton for the morning/evening + hadith reference
 *               cross-check (wired up in a later phase).
 */
private const val DATASET_VERSION = "v0.0.5"
private const val DATASET_URL = "https://opendua.org/$DATASET_VERSION/catalogue.json"
private const val AUDIO_VERSION = "v0.0.3"
private const val AUDIO_URL_PREFIX = "https://audio.opendua.org/hisn/$AUDIO_VERSION/"
private const val AUDIO_ASSET_PREFIX = "audio/hisn/$AUDIO_VERSION"

private val json = Json { ignoreUnknownKeys = true; isLenient = true }

fun main(args: Array<String>) {
    when (args.firstOrNull() ?: "dry-run") {
        "dry-run" -> runImport(emitSeed = false)
        "emit-seed" -> runImport(emitSeed = true)
        "crosscheck" -> runCrossCheck()
        "review-sheet" -> runReviewSheet()
        "apply-review" -> runApplyReview(args.drop(1).firstOrNull() ?: "tools/output/review-sheet.csv")
        "prefill-review" -> runPrefillReview()
        else -> {
            println(
                """
                OpenDua import tool (pinned dataset $DATASET_VERSION, audio $AUDIO_VERSION)
                Usage: gradlew :tools-importer:run --args="<command>"
                  dry-run                 download + analyse, write the review report
                  emit-seed               also write tools/output/seed_from_opendua.json
                  crosscheck              cross-check morning/evening (MIT DB) + hadith refs report
                  review-sheet            write tools/output/review-sheet.csv for human review
                  prefill-review          write review-sheet-prefilled.csv (sourced values + owner sign-off)
                  apply-review <csv>      apply reviewed columns -> tools/output/seed_reviewed.json
                """.trimIndent(),
            )
        }
    }
}

/** Builds the seed straight from the pinned catalogue (no review applied). */
internal fun buildSeedFromCatalogue(root: File): SeedFile {
    val catalogue = fetchCatalogue(root)
    val decisions = buildDecisions(parseCatalogue(catalogue.text))
    return buildSeed(catalogue, decisions)
}

private fun runReviewSheet() {
    val root = projectRoot()
    val catalogue = fetchCatalogue(root)
    val decisions = buildDecisions(parseCatalogue(catalogue.text))
    val seed = buildSeed(catalogue, decisions)
    val file = File(root, "tools/output/review-sheet.csv")
    file.parentFile.mkdirs()
    file.writeText(ReviewCsv.sheet(seed))
    println("Review sheet: ${file.path} (${seed.entries.size} rows)")
    println("Fill repeat_count / verified / grading / virtue_note / window_override / category_override,")
    println("then run: gradlew :tools-importer:run --args=\"apply-review tools/output/review-sheet.csv\"")
}

private fun runApplyReview(pathArg: String) {
    val root = projectRoot()
    val csvFile = File(pathArg).let { if (it.isAbsolute) it else File(root, pathArg) }
    check(csvFile.isFile) { "Review sheet not found: ${csvFile.path}. Run review-sheet first." }
    val catalogue = fetchCatalogue(root)
    val decisions = buildDecisions(parseCatalogue(catalogue.text))
    val seed = buildSeed(catalogue, decisions)
    val result = ReviewCsv.apply(seed, csvFile.readText())
    val out = File(root, "tools/output/seed_reviewed.json")
    out.parentFile.mkdirs()
    out.writeText(SeedJson.json.encodeToString(SeedFile.serializer(), result.seed))
    println("Reviewed seed written: ${out.path} (NOT bundled; copy into app assets after approval)")
    println("  verified: ${result.verifiedCount} / ${result.seed.entries.size}")
    println("  with grading: ${result.gradingCount} · with virtue note: ${result.noteCount}")
    println("  repeat count changes: ${result.repeatCountChanges} · window moves: ${result.windowMoves} · category moves: ${result.categoryMoves} · duplicates created: ${result.duplicatesCreated}")
    println("  entries after apply: ${result.seed.entries.size}")
    if (result.problems.isNotEmpty()) {
        println("  problems (${result.problems.size}):")
        result.problems.forEach { println("    - $it") }
    }
}

// ---------------------------------------------------------------- pipeline

private fun runImport(emitSeed: Boolean) {
    val root = projectRoot()
    val catalogue = fetchCatalogue(root)
    val entries = parseCatalogue(catalogue.text)
    val decisions = buildDecisions(entries)
    val report = buildReport(catalogue, decisions)

    val reportFile = File(root, "docs/content-review/import-dryrun-$DATASET_VERSION.md")
    reportFile.parentFile.mkdirs()
    reportFile.writeText(report)
    println("Report: ${reportFile.path}")

    if (emitSeed) {
        val seed = buildSeed(catalogue, decisions)
        val seedFile = File(root, "tools/output/seed_from_opendua.json")
        seedFile.parentFile.mkdirs()
        seedFile.writeText(SeedJson.json.encodeToString(SeedFile.serializer(), seed))
        val audioFiles = seed.entries.mapNotNull { it.audioPath }.toSet()
        println("Seed:   ${seedFile.path} (NOT bundled; copy into app assets after approval)")
        println("Audio files referenced by seed: ${audioFiles.size} (from $AUDIO_URL_PREFIX)")
    }

    printSummary(decisions)
}

private data class Catalogue(val file: File, val text: String, val sha256: String, val bytes: Long)

private fun fetchCatalogue(root: File): Catalogue {
    val cache = File(root, "tools/cache/catalogue-$DATASET_VERSION.json")
    if (!cache.isFile) {
        cache.parentFile.mkdirs()
        println("Downloading $DATASET_URL ...")
        val client = HttpClient.newHttpClient()
        val request = HttpRequest.newBuilder(URI(DATASET_URL)).GET().build()
        val response = client.send(request, HttpResponse.BodyHandlers.ofFile(cache.toPath()))
        check(response.statusCode() == 200) { "Download failed: HTTP ${response.statusCode()}" }
    } else {
        println("Using cached ${cache.path}")
    }
    val bytes = cache.readBytes()
    return Catalogue(
        file = cache,
        text = cache.readText(),
        sha256 = MessageDigest.getInstance("SHA-256").digest(bytes)
            .joinToString("") { "%02x".format(it) },
        bytes = bytes.size.toLong(),
    )
}

private fun parseCatalogue(text: String): List<Pair<OpenduaEntry, JsonObject>> {
    val element = json.parseToJsonElement(text)
    val array = when (element) {
        is JsonArray -> element
        is JsonObject -> element["entries"] as? JsonArray
            ?: element["data"] as? JsonArray
            ?: error("Unexpected catalogue shape: top-level object without entries/data")
        else -> error("Unexpected catalogue shape")
    }
    return array.map { item ->
        val obj = item as? JsonObject ?: error("Catalogue entry is not an object")
        json.decodeFromJsonElement(OpenduaEntry.serializer(), obj) to obj
    }
}

// ---------------------------------------------------------------- decisions

private data class DuaSummary(
    val dua: Dua,
    val variant: String,
    val audioFile: String?,
    val audioNote: String?,
) {
    val id: String get() = dua.id
    val hasArabic: Boolean get() = dua.arabic.isNotBlank()
    val hasTransliteration: Boolean get() = dua.transliteration.isNotBlank()
    val hasTranslation: Boolean get() = dua.translation.isNotBlank()
    val referenceCount: Int get() = dua.references.size
}

private data class EntryDecision(
    val entry: OpenduaEntry,
    val collectionSlug: String?,
    val detection: String,
    val mapping: Mapping,
    val duas: List<DuaSummary>,
    val isInvocation: Boolean,
) {
    val mappedDuas: List<DuaSummary> get() = duas.filter { it.audioFile != null }
}

private fun buildDecisions(entries: List<Pair<OpenduaEntry, JsonObject>>): List<EntryDecision> {
    val knownSlugs = WindowMapping.mapping.keys.toList()
    return entries.map { (entry, raw) ->
        val slug = detectCollectionSlug(raw, entry.slug, knownSlugs)
        EntryDecision(
            entry = entry,
            collectionSlug = slug,
            detection = slug?.let {
                if (explicitSlugField(raw) != null) "explicit-field" else "slug-prefix"
            } ?: "none",
            mapping = WindowMapping.decisionFor(slug),
            duas = extractDuaSummaries(entry),
            isInvocation = entry.type == "invocation",
        )
    }
}

/**
 * Collects every recitation dua across ALL variations of an entry, in
 * catalogue order. A dua repeated across variations (same dua id) is kept
 * once, under its first variation.
 *
 * Audio mapping rules (never guessed):
 *  - step has as many recordings as duas -> pair by index;
 *  - step has no recording                -> no audio;
 *  - anything else (e.g. several duas, one recording) -> no audio, flagged.
 */
private fun extractDuaSummaries(entry: OpenduaEntry): List<DuaSummary> {
    val result = mutableListOf<DuaSummary>()
    val seenDuaIds = mutableSetOf<String>()
    entry.variations.forEach { variation ->
        variation.steps
            .filter { it.type == "recitation" }
            .forEach { step ->
                val duas = step.items.mapNotNull { it.dua }
                val files = step.recordings.mapNotNull { recording ->
                    recording.url.takeIf { it.isNotBlank() }?.substringAfterLast('/')
                }
                val oneToOne = duas.isNotEmpty() && files.size == duas.size
                val note = when {
                    files.isEmpty() -> "no recording published"
                    oneToOne -> null
                    else -> "ambiguous: ${duas.size} duas / ${files.size} recordings in one step"
                }
                duas.forEachIndexed { index, dua ->
                    if (!seenDuaIds.add(dua.id)) return@forEachIndexed
                    result.add(
                        DuaSummary(
                            dua = dua,
                            variant = variation.id,
                            audioFile = if (oneToOne) files[index] else null,
                            audioNote = note,
                        ),
                    )
                }
            }
    }
    return result
}

private fun explicitSlugField(raw: JsonObject): String? =
    listOf("collectionSlug", "chapterSlug").firstNotNullOfOrNull { key ->
        (raw[key] as? JsonPrimitive)?.content
    } ?: listOf("collection", "chapter").firstNotNullOfOrNull { key ->
        ((raw[key] as? JsonObject)?.get("slug") as? JsonPrimitive)?.content
    }

private fun detectCollectionSlug(raw: JsonObject, entrySlug: String, known: List<String>): String? {
    explicitSlugField(raw)?.let { return it }
    return collectionSlugFor(entrySlug, known)
}

/**
 * Derives the collection (chapter) slug from an entry slug.
 * The catalogue's entry slugs are either the chapter slug exactly
 * ("going-to-the-mosque") or the chapter slug with a numeric suffix
 * ("when-you-wake-up-3"), so the longest known slug that equals the entry
 * slug or is its "-"-delimited prefix wins.
 */
internal fun collectionSlugFor(entrySlug: String, known: List<String>): String? {
    if (entrySlug.isBlank()) return null
    return known
        .filter { entrySlug == it || entrySlug.startsWith("$it-") }
        .maxByOrNull { it.length }
}

// ---------------------------------------------------------------- seed build

/** Seed entry id + display variant for one dua item of an entry. */
private data class IdPlan(val id: String, val variant: String)

private fun planIds(entry: OpenduaEntry, items: List<DuaSummary>): List<IdPlan> {
    val distinctVariants = items.map { it.variant }.distinct()
    val multiVariant = distinctVariants.size > 1 || distinctVariants.singleOrNull() != "standard"
    val counts = items.groupingBy { it.variant }.eachCount()
    val seenInVariant = mutableMapOf<String, Int>()
    return items.map { item ->
        val indexInVariant = (seenInVariant[item.variant] ?: 0) + 1
        seenInVariant[item.variant] = indexInVariant
        val groupSize = counts.getValue(item.variant)
        val plan = when {
            !multiVariant ->
                if (groupSize == 1) IdPlan(entry.id, "")
                else IdPlan("${entry.id}-$indexInVariant", "")
            else ->
                if (groupSize == 1) IdPlan("${entry.id}-${item.variant}", item.variant)
                else IdPlan("${entry.id}-${item.variant}-$indexInVariant", item.variant)
        }
        plan
    }
}

private fun buildSeed(catalogue: Catalogue, decisions: List<EntryDecision>): SeedFile {
    var sortOrder = 0
    val entries = decisions.flatMap { decision ->
        val mapping = decision.mapping
        val (windowId, category) = when (mapping) {
            is Mapping.ToWindow -> mapping.windowId to mapping.category
            is Mapping.Situational -> "none" to mapping.category
            is Mapping.Ambiguous -> "none" to "PENDING_REVIEW_SPLIT"
            else -> return@flatMap emptyList()
        }
        val items = extractDuaSummaries(decision.entry)
        if (items.isEmpty()) return@flatMap emptyList()
        val plans = planIds(decision.entry, items)
        items.mapIndexed { index, item ->
            SeedEntry(
                id = plans[index].id,
                window = windowId,
                category = category,
                arabic = item.dua.arabic,
                transliteration = item.dua.transliteration,
                translation = item.dua.translation,
                repeatCount = 1,
                virtueNote = "",
                source = buildString {
                    append("Hisn al-Muslim ")
                    append(decision.entry.sourceReference ?: "—")
                    append(" · OpenDua ")
                    append(decision.entry.id)
                },
                grading = "",
                audioPath = item.audioFile?.let { "$AUDIO_ASSET_PREFIX/$it" },
                verified = false,
                essential = WindowMapping.isEssentialProposal(decision.entry.slug),
                variant = plans[index].variant,
                sortOrder = sortOrder++,
            )
        }
    }

    return SeedFile(
        schemaVersion = 1,
        source = SeedSource(
            id = "opendua",
            version = DATASET_VERSION,
            contentHash = catalogue.sha256,
        ),
        entries = entries,
    )
}

// ---------------------------------------------------------------- reporting

private fun buildReport(catalogue: Catalogue, decisions: List<EntryDecision>): String {
    val seedable = decisions.filter {
        it.mapping is Mapping.ToWindow || it.mapping is Mapping.Situational || it.mapping is Mapping.Ambiguous
    }
    val totalDuas = seedable.sumOf { it.duas.size }
    val mappedAudio = seedable.sumOf { d -> d.duas.count { it.audioFile != null } }
    val unmappedAudio = seedable.flatMap { d -> d.duas.filter { it.audioFile == null }.map { d to it } }

    val byWindow = seedable.filter { it.mapping is Mapping.ToWindow }
        .groupBy { (it.mapping as Mapping.ToWindow).windowId }
    val bySituational = seedable.filter { it.mapping is Mapping.Situational }
        .groupBy { (it.mapping as Mapping.Situational).category }
    val ambiguous = decisions.filter { it.mapping is Mapping.Ambiguous }
    val held = decisions.filter { it.mapping is Mapping.Held }
    val unknown = decisions.filter { it.mapping is Mapping.Unknown }
    val multiVariant = seedable.filter { d -> d.duas.map { it.variant }.distinct().size > 1 }

    return buildString {
        appendLine("# OpenDua import dry-run — dataset $DATASET_VERSION (audio $AUDIO_VERSION)")
        appendLine()
        appendLine("Generated: ${Instant.now()}")
        appendLine("Pinned URL: $DATASET_URL")
        appendLine("SHA-256: `${catalogue.sha256}` · ${catalogue.bytes} bytes (cached at `${catalogue.file.relativeTo(projectRoot()).path}`)")
        appendLine()
        appendLine("**This is a proposal for review. Nothing has been bundled into the app by this tool.**")
        appendLine("Arabic, transliteration and translation are copied unchanged from OpenDua (CC BY 4.0);")
        appendLine("window/category, essential flags and audio pairing are the app's own mapping and need sign-off.")
        appendLine()
        appendLine("## Totals")
        appendLine()
        appendLine("- entries in dataset: ${decisions.size}")
        appendLine("- seed dua entries emitted (all variations): $totalDuas")
        appendLine("- with a paired recording: $mappedAudio")
        appendLine("- without a paired recording: ${unmappedAudio.size} (reasons below)")
        appendLine("- entries with missing Arabic text: ${seedable.count { d -> d.duas.any { !it.hasArabic } }}")
        appendLine()
        appendLine("## Timeline window proposals")
        appendLine()
        append("| Window | Collections | Entries | Duas |\n|---|---:|---:|---:|\n")
        byWindow.entries.sortedBy { WindowMapping.timelineWindowIds.indexOf(it.key) }.forEach { (window, list) ->
            appendLine("| $window | ${list.mapNotNull { it.collectionSlug }.distinct().size} | ${list.size} | ${list.sumOf { it.duas.size }} |")
        }
        appendLine()
        appendLine("Note: `fajr_morning` and `asr_evening` have no dedicated collections; their entries")
        appendLine("come from the morning-and-evening chapter once its entry-level split is approved.")
        appendLine()
        appendLine("## Situational category proposals")
        appendLine()
        append("| Category | Collections | Entries | Duas |\n|---|---:|---:|---:|\n")
        bySituational.entries.sortedBy { it.key }.forEach { (cat, list) ->
            appendLine("| $cat | ${list.mapNotNull { it.collectionSlug }.distinct().size} | ${list.size} | ${list.sumOf { it.duas.size }} |")
        }
        appendLine()
        appendLine("## Variants (an entry with several variations contributes one seed entry per variant)")
        appendLine()
        if (multiVariant.isEmpty()) {
            appendLine("_none_")
        } else {
            appendLine("| Entry | Variants with duas |")
            appendLine("|---|---|")
            multiVariant.forEach { d ->
                val variants = d.duas.groupBy { it.variant }.mapValues { it.value.size }
                appendLine("| ${d.entry.id} `${d.entry.slug}` | ${variants.entries.joinToString { "${it.key} (${it.value})" }} |")
            }
        }
        appendLine()
        appendLine("## Audio pairing (OpenDua audio $AUDIO_VERSION)")
        appendLine()
        appendLine("Rule: paired by index only when a recitation step has as many recordings as duas;")
        appendLine("otherwise no audio path is set (never guessed).")
        appendLine()
        if (unmappedAudio.isEmpty()) {
            appendLine("_All seed dua entries have a paired recording._")
        } else {
            appendLine("| Entry | Dua | Variant | Reason |")
            appendLine("|---|---|---|---|")
            unmappedAudio.forEach { (d, dua) ->
                appendLine("| ${d.entry.id} `${d.entry.slug}` | ${dua.id} | ${dua.variant} | ${dua.audioNote} |")
            }
        }
        appendLine()
        appendLine("## Ambiguous — needs an entry-level split before import")
        appendLine()
        appendLine(ambiguous.firstOrNull()?.mapping?.let { (it as Mapping.Ambiguous).note } ?: "_none_")
        appendLine()
        if (ambiguous.isNotEmpty()) {
            appendLine("Entries in the ambiguous collections (titles are dataset metadata, shown for review):")
            appendLine()
            appendLine("| Entry id | Slug | Title | Source ref |")
            appendLine("|---|---|---|---|")
            ambiguous.forEach { d ->
                appendLine("| ${d.entry.id} | ${d.entry.slug} | ${d.entry.title} | ${d.entry.sourceReference ?: "—"} |")
            }
            appendLine()
        }
        appendLine("## Held — virtue context, not standalone duas")
        appendLine()
        held.forEach { d -> appendLine("- **${d.collectionSlug}** (${d.entry.id})") }
        appendLine()
        appendLine("## Unknown slugs (must be resolved before approval)")
        appendLine()
        if (unknown.isEmpty()) appendLine("_none_") else unknown.forEach { d ->
            appendLine("- `${d.collectionSlug}` — ${d.entry.id} “${d.entry.title}”")
        }
        appendLine()
        appendLine("## Essential-mode proposal (editorial picks, no text changed)")
        appendLine()
        appendLine("Rule: first invocation of each timeline collection plus the single repentance dua.")
        appendLine()
        WindowMapping.essentialSlugs.sorted().forEach { slug ->
            val hits = decisions.filter { it.entry.slug == slug }
            appendLine("- `$slug` -> ${hits.joinToString { it.entry.id }}")
        }
        appendLine()
        appendLine("## Field coverage gaps (resolve during scholar review)")
        appendLine()
        appendLine("- **Grading / virtueNote:** OpenDua exposes structured references, not gradings; this tool does NOT interpret")
        appendLine("  them. Every emitted entry has `grading = \"\"` and `virtueNote = \"\"` pending the cross-check against")
        appendLine("  Morning-And-Evening-Adhkar-DB (MIT) and hadith-api (Unlicense) plus scholar review.")
        appendLine("- **Repeat counts:** not carried in the parsed fields; default 1 pending review.")
        appendLine()
        appendLine("## Collection mapping detail")
        appendLine()
        appendLine("| Slug | Decision | Detection |")
        appendLine("|---|---|---|")
        decisions.forEach { d ->
            val decision = when (val m = d.mapping) {
                is Mapping.ToWindow -> "window: ${m.windowId} (${m.category})"
                is Mapping.Situational -> "situational: ${m.category}"
                is Mapping.Ambiguous -> "ambiguous"
                is Mapping.Held -> "held (virtue)"
                is Mapping.Unknown -> "UNKNOWN"
            }
            appendLine("| `${d.collectionSlug}` | $decision | ${d.detection} |")
        }
    }
}

private fun printSummary(decisions: List<EntryDecision>) {
    val seedable = decisions.filter {
        it.mapping is Mapping.ToWindow || it.mapping is Mapping.Situational || it.mapping is Mapping.Ambiguous
    }
    val byWindow = seedable.filter { it.mapping is Mapping.ToWindow }
        .groupBy { (it.mapping as Mapping.ToWindow).windowId }
    println()
    println("Import summary (dataset $DATASET_VERSION, audio $AUDIO_VERSION):")
    println("  catalogue entries:   ${decisions.size}")
    println("  seed dua entries:    ${seedable.sumOf { it.duas.size }} (all variations)")
    println("  -> timeline windows: ${byWindow.entries.sortedBy { WindowMapping.timelineWindowIds.indexOf(it.key) }.joinToString { "${it.key}=${it.value.sumOf { d -> d.duas.size }}" }}")
    println("  -> situational:      ${seedable.count { it.mapping is Mapping.Situational }} collections, ${seedable.filter { it.mapping is Mapping.Situational }.sumOf { it.duas.size }} duas")
    println("  -> ambiguous:        ${decisions.count { it.mapping is Mapping.Ambiguous }} entries (morning/evening split pending)")
    println("  -> held (virtue):    ${decisions.count { it.mapping is Mapping.Held }}")
    println("  -> unknown slugs:    ${decisions.count { it.mapping is Mapping.Unknown }}")
    println("  -> audio paired:     ${seedable.sumOf { d -> d.duas.count { it.audioFile != null } }} / ${seedable.sumOf { it.duas.size }} dua entries")
    println()
    println("Review docs/content-review/import-dryrun-$DATASET_VERSION.md before approving anything.")
}

// ---------------------------------------------------------------- helpers

internal fun projectRoot(): File {
    var dir: File? = File(System.getProperty("user.dir")).absoluteFile
    while (dir != null && !File(dir, "settings.gradle.kts").isFile) {
        dir = dir.parentFile
    }
    return dir ?: error("Run from within the AdhkarTimeline project")
}
