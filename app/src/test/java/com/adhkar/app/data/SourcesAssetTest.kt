package com.adhkar.app.data

import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File

/** Guards the attribution and licence notices shown on the Sources screen. */
class SourcesAssetTest {

    private val raw: String by lazy {
        val file = listOf(
            File("src/main/assets/sources/sources.json"),
            File("app/src/main/assets/sources/sources.json"),
        ).first { it.isFile }
        file.readText()
    }

    @Test
    fun `openDua attribution wording and audio credit are present`() {
        assertTrue(raw.contains("OpenDua dataset v0.0.5 (https://opendua.org), by Ihsan Labs at the Human Development Fund."))
        assertTrue(raw.contains("Based on Hisn al-Muslim by Sa'id ibn Ali ibn Wahf al-Qahtani."))
        assertTrue(raw.contains("OpenDua editorial text and dataset structure are licensed CC BY 4.0."))
        assertTrue(raw.contains("OpenDua makes no ownership claim over the underlying religious texts."))
        assertTrue(raw.contains("https://creativecommons.org/licenses/by/4.0/"))
        assertTrue(raw.contains("Recitation by Muhammad Jumah for OpenDua."))
    }

    @Test
    fun `changes made are stated`() {
        assertTrue(raw.contains("\"changes\":"))
        assertTrue(raw.contains("mapped to the app's timeline windows"))
    }

    @Test
    fun `MIT notice for the cross-check database is included verbatim`() {
        assertTrue(raw.contains("MIT License"))
        assertTrue(raw.contains("Copyright (c) 2024 Seen Arabic"))
        assertTrue(raw.contains("Permission is hereby granted, free of charge, to any person obtaining a copy"))
        assertTrue(raw.contains("THE SOFTWARE IS PROVIDED \\\"AS IS\\\", WITHOUT WARRANTY OF ANY KIND"))
    }

    @Test
    fun `cross-check and comparison sources are labelled honestly`() {
        assertTrue(raw.contains("\"status\": \"CROSS_CHECK_ONLY\""))
        assertTrue(raw.contains("\"status\": \"COMPARISON_ONLY\""))
        assertTrue(raw.contains("Unlicense"))
        assertTrue(raw.contains("no structured references"))
        assertTrue(raw.contains("Content reuse terms unconfirmed"))
    }
}
