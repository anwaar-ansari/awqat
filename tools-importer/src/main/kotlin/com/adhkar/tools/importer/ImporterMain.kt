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
 * Commands (run via `gradlew :tools-importer:run [--args="<command>"]`):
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

private val json = Json { ignoreUnknownKeys = true; isLenient = true }

fun main(args: Array<String>) {
    when (args.firstOrNull() ?: "dry-run") {
        "dry-run" -> runImport(emitSeed = false)
        "emit-seed" -> runImport(emitSeed = true)
        "crosscheck" -> crosscheckSkeleton()
        else -> {
            println(
                """
                OpenDua import tool (pinned dataset $DATASET_VERSION)
                Usage: gradlew :tools-importer:run [--args="dry-run|emit-seed|crosscheck"]
                """.trimIndent(),
            )
        }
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
        println("Seed:   ${seedFile.path} (NOT bundled; copy into app assets after approval)")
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
    val id: String,
    val hasArabic: Boolean,
    val hasTransliteration: Boolean,
    val hasTranslation: Boolean,
    val referenceCount: Int,
)

private data class EntryDecision(
    val entry: OpenduaEntry,
    val collectionSlug: String?,
    val detection: String,
    val mapping: Mapping,
    val duas: List<DuaSummary>,
    val recordingCount: Int,
    val isInvocation: Boolean,
)

private fun buildDecisions(entries: List<Pair<OpenduaEntry, JsonObject>>): List<EntryDecision> {
    val knownSlugs = WindowMapping.mapping.keys.toList()
    return entries.map { (entry, raw) ->
        val slug = detectCollectionSlug(raw, entry.slug, knownSlugs)
        val mapping = WindowMapping.decisionFor(slug)
        val duas = extractDuas(entry).map { dua ->
            DuaSummary(
                id = dua.id,
                hasArabic = dua.arabic.isNotBlank(),
                hasTransliteration = dua.transliteration.isNotBlank(),
                hasTranslation = dua.translation.isNotBlank(),
                referenceCount = dua.references.size,
            )
        }
        EntryDecision(
            entry = entry,
            collectionSlug = slug,
            detection = slug?.let {
                if (explicitSlugField(raw) != null) "explicit-field" else "slug-prefix"
            } ?: "none",
            mapping = mapping,
            duas = duas,
            recordingCount = entry.variations.sumOf { v ->
                v.steps.sumOf { it.recordings.size }
            },
            isInvocation = entry.type == "invocation",
        )
    }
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

private fun extractDuas(entry: OpenduaEntry): List<Dua> {
    val variation = entry.variations.firstOrNull { it.id == "standard" }
        ?: entry.variations.firstOrNull()
        ?: return emptyList()
    return variation.steps
        .filter { it.type == "recitation" }
        .flatMap { step -> step.items.mapNotNull { it.dua } }
}

// ---------------------------------------------------------------- reporting

private fun buildReport(catalogue: Catalogue, decisions: List<EntryDecision>): String {
    val byWindow = decisions.filter { it.mapping is Mapping.ToWindow }
        .groupBy { (it.mapping as Mapping.ToWindow).windowId }
    val bySituational = decisions.filter { it.mapping is Mapping.Situational }
        .groupBy { (it.mapping as Mapping.Situational).category }
    val ambiguous = decisions.filter { it.mapping is Mapping.Ambiguous }
    val held = decisions.filter { it.mapping is Mapping.Held }
    val unknown = decisions.filter { it.mapping is Mapping.Unknown }

    val invocationDuas = decisions.filter { it.isInvocation }.sumOf { it.duas.size }
    val withRecordings = decisions.count { it.recordingCount > 0 }
    val missingArabic = decisions.count { d -> d.duas.isNotEmpty() && d.duas.any { !it.hasArabic } }

    fun table(rows: List<String>): String =
        if (rows.isEmpty()) "_none_\n" else "| Collection | Entries | Duas |\n|---|---:|---:|\n" +
            rows.joinToString("\n") + "\n"

    return buildString {
        appendLine("# OpenDua import dry-run — dataset $DATASET_VERSION")
        appendLine()
        appendLine("Generated: ${Instant.now()}")
        appendLine("Pinned URL: $DATASET_URL")
        appendLine("SHA-256: `${catalogue.sha256}` · ${catalogue.bytes} bytes (cached at `${catalogue.file.relativeTo(projectRoot()).path}`)")
        appendLine()
        appendLine("**This is a proposal for review. Nothing has been bundled into the app.**")
        appendLine("Arabic, transliteration and translation are copied unchanged from OpenDua (CC BY 4.0);")
        appendLine("window/category assignment is the app's own mapping and is what needs sign-off.")
        appendLine()
        appendLine("## Totals")
        appendLine()
        appendLine("- entries in dataset: ${decisions.size}")
        appendLine("- invocation entries with duas: ${decisions.count { it.isInvocation && it.duas.isNotEmpty() }} (dua items: $invocationDuas)")
        appendLine("- entries with audio recordings: $withRecordings (NOT bundled in this phase; audio ships from Phase 3 under the OpenDua Audio Licence)")
        appendLine("- entries with missing Arabic text: $missingArabic")
        appendLine()
        appendLine("## Timeline window proposals")
        appendLine()
        val windowRows = byWindow.entries.sortedBy { (window, _) ->
            WindowMapping.timelineWindowIds.indexOf(window)
        }.map { (window, list) ->
            val collections = list.mapNotNull { it.collectionSlug }.distinct().size
            "| $window | $collections | ${list.size} | ${list.sumOf { it.duas.size }} |"
        }
        append("| Window | Collections | Entries | Duas |\n|---|---:|---:|---:|\n")
        if (windowRows.isEmpty()) appendLine("| _none_ | | | |") else appendLine(windowRows.joinToString("\n"))
        appendLine()
        appendLine("Note: `fajr_morning` and `asr_evening` have no dedicated collections; their entries")
        appendLine("come from the morning-and-evening chapter once its entry-level split is approved.")
        appendLine()
        appendLine("## Situational category proposals")
        appendLine()
        append("| Category | Collections | Entries | Duas |\n|---|---:|---:|---:|\n")
        appendLine(bySituational.entries.sortedBy { it.key }.joinToString("\n") { (cat, list) ->
            val collections = list.mapNotNull { it.collectionSlug }.distinct().size
            "| $cat | $collections | ${list.size} | ${list.sumOf { it.duas.size }} |"
        }.ifEmpty { "| _none_ | | | |" })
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
        held.forEach { d ->
            appendLine("- **${d.collectionSlug}** (${d.entry.id})")
        }
        appendLine()
        appendLine("## Unknown slugs (must be resolved before approval)")
        appendLine()
        unknown.forEach { d ->
            appendLine("- `${d.collectionSlug}` — ${d.entry.id} “${d.entry.title}”")
        }
        if (unknown.isEmpty()) appendLine("_none_")
        appendLine()
        appendLine("## Essential-mode proposal (editorial picks, no text changed)")
        appendLine()
        appendLine("Rule: first invocation of each timeline collection plus the single repentance dua.")
        appendLine()
        WindowMapping.essentialSlugs.sorted().forEach { slug ->
            val hits = decisions.filter { it.entry.slug == slug }
            appendLine("- `$slug` -> ${hits.joinToString { it.entry.id } }")
        }
        appendLine()
        appendLine("## Field coverage gaps (resolve during scholar review)")
        appendLine()
        appendLine("- **Grading:** OpenDua exposes structured references; this tool does NOT interpret")
        appendLine("  them. Every emitted entry has `grading = \"\"` pending the cross-check against")
        appendLine("  Morning-And-Evening-Adhkar-DB (MIT) and hadith-api (Unlicense) plus scholar review.")
        appendLine("- **Virtue notes:** held narration/instruction entries are the raw material; extraction is manual.")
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
    val byWindow = decisions.filter { it.mapping is Mapping.ToWindow }
        .groupBy { (it.mapping as Mapping.ToWindow).windowId }
    println()
    println("Dry-run summary (dataset $DATASET_VERSION):")
    println("  entries:            ${decisions.size}")
    println("  -> timeline windows: ${byWindow.entries.sortedBy { WindowMapping.timelineWindowIds.indexOf(it.key) }.joinToString { "${it.key}=${it.value.size}" }}")
    println("  -> situational:      ${decisions.count { it.mapping is Mapping.Situational }}")
    println("  -> ambiguous:        ${decisions.count { it.mapping is Mapping.Ambiguous }} (morning/evening split pending)")
    println("  -> held (virtue):    ${decisions.count { it.mapping is Mapping.Held }}")
    println("  -> unknown slugs:    ${decisions.count { it.mapping is Mapping.Unknown }}")
    println("  -> with recordings:  ${decisions.count { it.recordingCount > 0 }} (not bundled yet)")
    println()
    println("Review docs/content-review/import-dryrun-$DATASET_VERSION.md before approving anything.")
}

// ---------------------------------------------------------------- seed build

private fun buildSeed(catalogue: Catalogue, decisions: List<EntryDecision>): SeedFile {
    val entries = decisions
        .filter { it.mapping is Mapping.ToWindow || it.mapping is Mapping.Situational || it.mapping is Mapping.Ambiguous }
        .flatMapIndexed { index, decision ->
            val (windowId, category) = when (val m = decision.mapping) {
                is Mapping.ToWindow -> m.windowId to m.category
                is Mapping.Situational -> "none" to m.category
                is Mapping.Ambiguous -> "none" to "PENDING_REVIEW_SPLIT"
                else -> return@flatMapIndexed emptyList()
            }
            decision.duas.mapIndexed { duaIndex, _ ->
                val dua = extractDuas(decision.entry)[duaIndex]
                SeedEntry(
                    id = if (decision.duas.size > 1) "${decision.entry.id}-${duaIndex + 1}" else decision.entry.id,
                    window = windowId,
                    category = category,
                    arabic = dua.arabic,
                    transliteration = dua.transliteration,
                    translation = dua.translation,
                    repeatCount = 1,
                    virtueNote = "",
                    source = buildString {
                        append("Hisn al-Muslim ")
                        append(decision.entry.sourceReference ?: "—")
                        append(" · OpenDua ")
                        append(decision.entry.id)
                    },
                    grading = "",
                    audioPath = null,
                    verified = false,
                    essential = WindowMapping.isEssentialProposal(decision.entry.slug),
                    sortOrder = index,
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

// ---------------------------------------------------------------- crosscheck

private fun crosscheckSkeleton() {
    println(
        """
        Cross-check skeleton (to be wired in the content phase):
          1. Morning/evening adhkar vs Seen-Arabic/Morning-And-Evening-Adhkar-DB (MIT)
          2. Hadith references vs fawazahmed0/hadith-api (Unlicense)
        Mismatch reports will be written to docs/content-review/ for scholar
        review. Nothing is merged or "fixed" automatically.

        SunnahSource and UmmahAPI stay comparison-only: any API key belongs
        in a local environment variable, never in git, the app or the APK.
        """.trimIndent(),
    )
}

// ---------------------------------------------------------------- helpers

private fun projectRoot(): File {
    var dir: File? = File(System.getProperty("user.dir")).absoluteFile
    while (dir != null && !File(dir, "settings.gradle.kts").isFile) {
        dir = dir.parentFile
    }
    return dir ?: error("Run from within the AdhkarTimeline project")
}
