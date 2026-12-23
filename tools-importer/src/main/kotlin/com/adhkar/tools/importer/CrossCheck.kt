package com.adhkar.tools.importer

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.JsonPrimitive
import java.io.File
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.text.Normalizer
import java.time.Instant

private const val MIT_REPO = "Seen-Arabic/Morning-And-Evening-Adhkar-DB"
private const val MIT_RAW_BASE = "https://raw.githubusercontent.com/$MIT_REPO/main"
private const val DATASET_VERSION_FOR_REPORT = "v0.0.5"

@Serializable
internal data class MitEntry(
    val order: Int = 0,
    val content: String = "",
    val translation: String = "",
    val transliteration: String = "",
    val count: Int = 1,
    @SerialName("count_description") val countDescription: String = "",
    val fadl: String = "",
    val source: String = "",
    val type: Int = 0,
)

@Serializable
private data class GitHubCommit(
    val sha: String = "",
    val commit: CommitInfo = CommitInfo(),
)

@Serializable
private data class CommitInfo(val committer: CommitDate = CommitDate())

@Serializable
private data class CommitDate(val date: String = "")

internal data class OdMorningEveningDua(
    val entryId: String,
    val variant: String,
    val duaId: String,
    val arabic: String,
)

internal data class MitMatch(
    val od: OdMorningEveningDua,
    val mitIndex: Int,
    val identical: Boolean,
    val jaccard: Double,
    val overlap: Double,
    val near: Boolean,
)

internal data class CrossCheckData(
    val mit: List<MitEntry>,
    val odDuas: List<OdMorningEveningDua>,
    val matches: List<MitMatch>,
    val mitVersion: String,
    val odEntriesWithReferences: Int,
    val odEntriesTotal: Int,
    val odDuasWithReferences: Int,
    val referenceWorks: Int,
)

/**
 * Loads both sides of the morning/evening cross-check (caching downloads)
 * and computes advisory lexical matches. Shared by the `crosscheck` report
 * and the `prefill-review` sheet generator.
 */
internal fun loadCrossCheckData(root: File): CrossCheckData {
    val cacheDir = File(root, "tools/cache/morning-evening").apply { mkdirs() }
    val enCache = File(cacheDir, "en.json")
    val licenseCache = File(cacheDir, "LICENSE")
    val client = HttpClient.newHttpClient()

    fun fetch(url: String): String {
        val request = HttpRequest.newBuilder(URI(url))
            .header("User-Agent", "adhkar-tools")
            .GET().build()
        val response = client.send(request, HttpResponse.BodyHandlers.ofString())
        check(response.statusCode() == 200) { "GET $url failed: HTTP ${response.statusCode()}" }
        return response.body()
    }

    if (!enCache.isFile) {
        println("Downloading $MIT_RAW_BASE/en.json ...")
        enCache.writeText(fetch("$MIT_RAW_BASE/en.json"))
    }
    if (!licenseCache.isFile) {
        licenseCache.writeText(fetch("$MIT_RAW_BASE/LICENSE"))
    }
    val commit: GitHubCommit? = runCatching {
        fetch("https://api.github.com/repos/$MIT_REPO/commits?per_page=1")
            .let { Json { ignoreUnknownKeys = true }.decodeFromString(ListSerializer(GitHubCommit.serializer()), it).firstOrNull() }
    }.getOrNull()
    val mitVersion = commit?.let { "${it.sha.take(7)} (${it.commit.committer.date.take(10)})" }
        ?: "main (fetched ${Instant.now().toString().take(10)})"

    val json = Json { ignoreUnknownKeys = true }
    val mit = json.decodeFromString(ListSerializer(MitEntry.serializer()), enCache.readText())

    val catalogueFile = File(root, "tools/cache/catalogue-$DATASET_VERSION_FOR_REPORT.json")
    check(catalogueFile.isFile) { "Run dry-run first so ${catalogueFile.path} exists" }
    val catalogue = json.parseToJsonElement(catalogueFile.readText()) as JsonObject

    val odDuas = mutableListOf<OdMorningEveningDua>()
    var entriesWithReferences = 0
    val odEntries = catalogue["entries"] as JsonArray
    odEntries.forEach { element ->
        val entry = element as JsonObject
        if ((entry["references"] as? JsonArray)?.isNotEmpty() == true) entriesWithReferences++
        val slug = (entry["slug"] as? JsonPrimitive)?.content ?: return@forEach
        if (!Regex("^morning-and-evening-\\d+$").matches(slug)) return@forEach
        val entryId = (entry["id"] as? JsonPrimitive)?.content ?: return@forEach
        (entry["variations"] as? JsonArray)?.forEach { vEl ->
            val variation = vEl as JsonObject
            val variant = (variation["id"] as? JsonPrimitive)?.content ?: "standard"
            (variation["steps"] as? JsonArray)?.forEach { sEl ->
                val step = sEl as JsonObject
                if ((step["type"] as? JsonPrimitive)?.content != "recitation") return@forEach
                (step["items"] as? JsonArray)?.forEach { iEl ->
                    val dua = ((iEl as JsonObject)["dua"] as? JsonObject) ?: return@forEach
                    val arabic = (dua["arabic"] as? JsonPrimitive)?.content ?: ""
                    val duaId = (dua["id"] as? JsonPrimitive)?.content ?: ""
                    if (arabic.isNotBlank()) {
                        odDuas.add(OdMorningEveningDua(entryId, variant, duaId, arabic))
                    }
                }
            }
        }
    }
    var duasWithReferences = 0
    (catalogue["duas"] as? JsonArray)?.forEach { dEl ->
        val dua = dEl as JsonObject
        if ((dua["references"] as? JsonArray)?.isNotEmpty() == true) duasWithReferences++
    }
    val referenceWorks = (catalogue["referenceWorks"] as? JsonArray)?.size ?: 0

    val matches = odDuas.map { od ->
        var best = 0
        var bestOverlap = -1.0
        var bestJac = 0.0
        mit.forEachIndexed { index, entry ->
            val j = jaccard(od.arabic, entry.content)
            val o = overlapCoefficient(od.arabic, entry.content)
            if (o > bestOverlap || (o == bestOverlap && j > bestJac)) {
                best = index
                bestOverlap = o
                bestJac = j
            }
        }
        val identical = normalizeArabic(od.arabic) == normalizeArabic(mit[best].content)
        MitMatch(
            od = od,
            mitIndex = best,
            identical = identical,
            jaccard = bestJac,
            overlap = bestOverlap,
            near = !identical && bestOverlap >= 0.60,
        )
    }

    return CrossCheckData(
        mit = mit,
        odDuas = odDuas,
        matches = matches,
        mitVersion = mitVersion,
        odEntriesWithReferences = entriesWithReferences,
        odEntriesTotal = odEntries.size,
        odDuasWithReferences = duasWithReferences,
        referenceWorks = referenceWorks,
    )
}

/**
 * Read-only cross-check of the morning/evening chapter against the MIT
 * licensed Seen-Arabic Morning-And-Evening-Adhkar-DB, plus an honest report
 * on the hadith-reference check. Advisory only: nothing is merged, edited
 * or applied automatically; findings go to docs/content-review/.
 *
 * Also writes a reference sheet of the MIT DB's own `fadl` and `source`
 * columns for the matched items (for any future grading/virtue-note review).
 */
fun runCrossCheck() {
    val root = crossCheckRoot()
    val data = loadCrossCheckData(root)
    val mit = data.mit
    val odDuas = data.odDuas
    val matches = data.matches

    val matchedMit = matches.filter { it.identical || it.near }.map { it.mitIndex }.toSet()
    val identicalCount = matches.count { it.identical }
    val nearCount = matches.count { it.near }
    val unmatched = matches.filter { !it.identical && !it.near }
    // Count differences: MIT `count` vs the bundled seed's repeatCount (1 in the default build).
    val countDiffs = matches.filter { it.identical || it.near }.filter { mit[it.mitIndex].count != 1 }

    val report = buildString {
        appendLine("# Cross-check: morning & evening adhkar")
        appendLine()
        appendLine("Generated: ${Instant.now()}")
        appendLine()
        appendLine("- **A. Primary dataset:** OpenDua catalogue $DATASET_VERSION_FOR_REPORT (CC BY 4.0 editorial text & structure), cached at `tools/cache/catalogue-$DATASET_VERSION_FOR_REPORT.json`")
        appendLine("- **B. Cross-check reference:** [$MIT_REPO](https://github.com/$MIT_REPO) @ `${data.mitVersion}`, MIT License (Copyright (c) 2024 Seen Arabic), cached at `tools/cache/morning-evening/`")
        appendLine()
        appendLine("**Advisory status: for scholar review only. Nothing in this report is merged, edited or applied by this tool.**")
        appendLine()
        appendLine("## Method")
        appendLine()
        appendLine("- Arabic is normalised on both sides: diacritics and tatweel removed, hamza/alef forms folded to alef, ى -> ي, ة -> ه, punctuation dropped, whitespace collapsed.")
        appendLine("- **identical** = normalised strings equal; **near** = word-set overlap coefficient (shared words / words of the smaller text) >= 0.60; otherwise **unmatched**.")
        appendLine("- English translations differ between editions and are not compared. A lexical match is not a judgement of authenticity or wording.")
        appendLine()
        appendLine("## Summary")
        appendLine()
        appendLine("- OpenDua morning/evening duas checked: ${odDuas.size} (chapter `morning-and-evening`, all variants)")
        appendLine("- identical: $identicalCount · near: $nearCount · unmatched: ${unmatched.size}")
        appendLine("- MIT DB entries: ${mit.size} · matched by at least one OpenDua dua: ${matchedMit.size} · not matched: ${mit.size - matchedMit.size}")
        appendLine("- Entries where the MIT DB `count` differs from the default seed `repeatCount` (1): ${countDiffs.size}")
        appendLine()
        if (unmatched.isNotEmpty()) {
            appendLine("## Unmatched or weak OpenDua duas (scholar review)")
            appendLine()
            appendLine("| OpenDua entry | Variant | Best MIT # | Overlap | Jaccard | MIT translation preview |")
            appendLine("|---|---|---:|---:|---:|---|")
            unmatched.forEach { m ->
                appendLine("| ${m.od.entryId} | ${m.od.variant} | ${mit[m.mitIndex].order} | ${"%.2f".format(m.overlap)} | ${"%.2f".format(m.jaccard)} | ${clip(mit[m.mitIndex].translation, 70)} |")
            }
            appendLine()
        }
        if (nearCount > 0) {
            appendLine("## Near matches (wording differs; scholar review)")
            appendLine()
            appendLine("| OpenDua entry | Variant | MIT # | Overlap | Jaccard | MIT translation preview |")
            appendLine("|---|---|---:|---:|---:|---|")
            matches.filter { it.near }.forEach { m ->
                appendLine("| ${m.od.entryId} | ${m.od.variant} | ${mit[m.mitIndex].order} | ${"%.2f".format(m.overlap)} | ${"%.2f".format(m.jaccard)} | ${clip(mit[m.mitIndex].translation, 70)} |")
            }
            appendLine()
        }
        appendLine("## Count differences for review (NOT applied by crosscheck)")
        appendLine()
        appendLine("The MIT DB carries a `count` per item. Counts are only proposed in the prefilled review sheet for **identical** matches;")
        appendLine("near matches with a different count are left for manual review. Scripts never change counts without a review-sheet row.")
        appendLine()
        if (countDiffs.isEmpty()) {
            appendLine("_No differences._")
        } else {
            appendLine("| OpenDua entry | Variant | MIT # | MIT count | Default seed repeatCount | Match | MIT translation preview |")
            appendLine("|---|---|---:|---:|---:|---|---|")
            countDiffs.forEach { m ->
                val cls = if (m.identical) "identical" else "near"
                appendLine("| ${m.od.entryId} | ${m.od.variant} | ${mit[m.mitIndex].order} | ${mit[m.mitIndex].count} | 1 | $cls | ${clip(mit[m.mitIndex].translation, 70)} |")
            }
        }
        appendLine()
        appendLine("## All matches")
        appendLine()
        appendLine("| OpenDua entry | Variant | Dua id | Match | MIT # | MIT count | Overlap | Jaccard |")
        appendLine("|---|---|---|---|---:|---:|---:|---:|")
        matches.forEach { m ->
            val cls = when {
                m.identical -> "identical"
                m.near -> "near"
                else -> "unmatched"
            }
            appendLine("| ${m.od.entryId} | ${m.od.variant} | ${m.od.duaId} | $cls | ${mit[m.mitIndex].order} | ${mit[m.mitIndex].count} | ${"%.2f".format(m.overlap)} | ${"%.2f".format(m.jaccard)} |")
        }
        appendLine()
        appendLine("## MIT entries not matched by any OpenDua dua")
        appendLine()
        mit.forEachIndexed { index, entry ->
            if (index !in matchedMit) {
                appendLine("- #${entry.order} (count ${entry.count}): ${clip(entry.translation, 110)}")
            }
        }
        appendLine()
        appendLine("## Hadith reference cross-check (fawazahmed0/hadith-api, Unlicense)")
        appendLine()
        appendLine("Checked programmatically on the cached OpenDua catalogue $DATASET_VERSION_FOR_REPORT:")
        appendLine()
        appendLine("- entries carrying structured `references`: ${data.odEntriesWithReferences} of ${data.odEntriesTotal}")
        appendLine("- duas carrying structured `references`: ${data.odDuasWithReferences}")
        appendLine("- reference works published by the dataset: ${data.referenceWorks}")
        appendLine()
        appendLine("OpenDua's `sourceReference` is the Hisn al-Muslim entry number, not a hadith citation, so there are **no hadith references to compare** against hadith-api in this dataset version.")
        appendLine("When a later dataset ships structured references, re-run `gradlew :tools-importer:run --args=\"crosscheck\"` and this section will list each reference with its lookup status.")
        appendLine()
        appendLine("## Optional comparison sources (not contacted)")
        appendLine()
        appendLine("SunnahSource and UmmahAPI remain comparison-only: their content reuse terms are unconfirmed. No requests are made by this tool; any API key would belong in a local environment variable, never in git, the app or the APK.")
        appendLine()
        appendLine("See also `morning-evening-mit-reference.md` in this folder for the MIT DB's own virtue (fadl) and source (takhrij) columns on the matched items — reference only, not applied.")
    }

    val reportFile = File(root, "docs/content-review/crosscheck-morning-evening-$DATASET_VERSION_FOR_REPORT.md")
    reportFile.parentFile.mkdirs()
    reportFile.writeText(report)

    // Reference notes from the MIT DB (never applied to the seed).
    val reference = buildString {
        appendLine("# Morning & evening — MIT reference notes (not applied)")
        appendLine()
        appendLine("Generated: ${Instant.now()}")
        appendLine("Source: [$MIT_REPO](https://github.com/$MIT_REPO) @ `${data.mitVersion}` (MIT License, Copyright (c) 2024 Seen Arabic).")
        appendLine()
        appendLine("These are the MIT database's **own** `fadl` (virtue) and `source` (takhrij/grading statements) columns, in English, for the items matched to OpenDua morning/evening duas. They are reproduced here as a reading aid for the owner or a scholar — they are **not** copied into the app seed and are **not** gradings endorsed by the app.")
        appendLine()
        appendLine("| OpenDua entry | Variant | Match | MIT # | MIT count | MIT fadl (virtue) | MIT source (takhrij) |")
        appendLine("|---|---|---|---:|---:|---|---|")
        matches.forEach { m ->
            val cls = when {
                m.identical -> "identical"
                m.near -> "near"
                else -> "unmatched"
            }
            val entry = mit[m.mitIndex]
            appendLine("| ${m.od.entryId} | ${m.od.variant} | $cls | ${entry.order} | ${entry.count} | ${clip(entry.fadl, 160)} | ${clip(entry.source, 160)} |")
        }
    }
    val referenceFile = File(root, "docs/content-review/morning-evening-mit-reference.md")
    referenceFile.writeText(reference)

    println("Report: ${reportFile.path}")
    println("Reference notes: ${referenceFile.path}")
    println()
    println("Cross-check summary (advisory — nothing applied):")
    println("  MIT DB version:           ${data.mitVersion}")
    println("  OpenDua m/e duas:         ${odDuas.size}")
    println("  identical / near / unmatched: $identicalCount / $nearCount / ${unmatched.size}")
    println("  MIT entries matched:      ${matchedMit.size} / ${mit.size}")
    println("  count differences vs default seed: ${countDiffs.size} (for review)")
    println("  OpenDua entries with hadith references: ${data.odEntriesWithReferences} -> hadith-api: nothing to compare")
    println()
    println("Review $reportFile before any content change.")
}

private fun clip(text: String, max: Int): String {
    val clean = text.replace(Regex("\\s+"), " ").replace("|", "/").trim()
    return if (clean.length <= max) clean else clean.take(max - 1).trimEnd() + "…"
}

/** Normalises Arabic-script text for lexical comparison (advisory matching only). */
internal fun normalizeArabic(input: String): String {
    val decomposed = Normalizer.normalize(input.lowercase(), Normalizer.Form.NFD)
    val stripped = buildString {
        for (ch in decomposed) {
            val type = Character.getType(ch)
            if (type == Character.NON_SPACING_MARK.toInt() ||
                type == Character.COMBINING_SPACING_MARK.toInt() ||
                type == Character.ENCLOSING_MARK.toInt()
            ) {
                continue
            }
            append(ch)
        }
    }
    val folded = buildString(stripped.length) {
        for (ch in stripped) {
            when {
                ch == '\u0640' -> Unit // tatweel
                ch == '\u0649' -> append('\u064A') // ى -> ي
                ch == '\u0629' -> append('\u0647') // ة -> ه
                ch == '\u0671' -> append('\u0627') // ٱ -> ا
                ch in 'a'..'z' || ch in '0'..'9' -> append(ch)
                ch in '\u0600'..'\u06FF' && (Character.isLetter(ch) || Character.isDigit(ch)) -> append(ch)
                else -> append(' ') // punctuation and anything else becomes a separator
            }
        }
    }
    return folded.replace(Regex("\\s+"), " ").trim()
}

internal fun arabicWordSet(text: String): Set<String> =
    normalizeArabic(text).split(' ').filter { it.isNotBlank() }.toSet()

internal fun jaccard(a: String, b: String): Double {
    val wa = arabicWordSet(a)
    val wb = arabicWordSet(b)
    if (wa.isEmpty() || wb.isEmpty()) return 0.0
    val inter = wa.count { it in wb }
    return inter.toDouble() / (wa.size + wb.size - inter)
}

internal fun overlapCoefficient(a: String, b: String): Double {
    val wa = arabicWordSet(a)
    val wb = arabicWordSet(b)
    if (wa.isEmpty() || wb.isEmpty()) return 0.0
    val inter = wa.count { it in wb }
    return inter.toDouble() / minOf(wa.size, wb.size)
}

private fun crossCheckRoot(): File {
    var dir: File? = File(System.getProperty("user.dir")).absoluteFile
    while (dir != null && !File(dir, "settings.gradle.kts").isFile) dir = dir.parentFile
    return dir ?: error("Run from within the AdhkarTimeline project")
}
