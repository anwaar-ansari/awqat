package com.adhkar.app.core.model

/** How a source relates to the app. Drives the Sources & licences screen. */
enum class SourceStatus { BUNDLED, PENDING_IMPORT, CROSS_CHECK_ONLY, COMPARISON_ONLY }

data class SourceInfo(
    val id: String,
    val name: String,
    val url: String,
    val licence: String,
    val licenceUrl: String?,
    val version: String,
    val attribution: String,
    val audioCredit: String?,
    val changes: String?,
    /** Full licence notice to display verbatim (e.g. the MIT notice). */
    val notice: String? = null,
    val status: SourceStatus,
)
