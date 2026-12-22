package com.adhkar.tools.importer

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonObject

/**
 * Tolerant models for the pinned OpenDua catalogue
 * (https://opendua.org/v0.0.5/catalogue.json). Every field has a default so
 * a dataset shape drift degrades to "missing in report", never a crash.
 */
@Serializable
data class OpenduaEntry(
    val id: String = "",
    val slug: String = "",
    val title: String = "",
    val type: String = "",
    val collectionId: String = "",
    val chapterId: String? = null,
    val sourceReference: String? = null,
    val tags: List<String> = emptyList(),
    val references: List<JsonObject> = emptyList(),
    val variations: List<Variation> = emptyList(),
)

@Serializable
data class Variation(
    val id: String = "",
    val steps: List<Step> = emptyList(),
)

@Serializable
data class Step(
    val type: String = "",
    val items: List<RecitationItem> = emptyList(),
    val recordings: List<Recording> = emptyList(),
)

@Serializable
data class RecitationItem(
    val dua: Dua? = null,
)

@Serializable
data class Dua(
    val id: String = "",
    val arabic: String = "",
    val transliteration: String = "",
    val translation: String = "",
    val references: List<JsonObject> = emptyList(),
)

@Serializable
data class Recording(
    val id: String = "",
    val reciterId: String = "",
    val url: String = "",
)
