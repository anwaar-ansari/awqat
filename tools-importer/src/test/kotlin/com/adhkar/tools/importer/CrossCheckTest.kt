package com.adhkar.tools.importer

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class CrossCheckTest {

    @Test
    fun `normalisation strips marks, tatweel and folds letter variants`() {
        // Single-letter checks only (no religious text authored here).
        assertEquals("\u0627", normalizeArabic("\u0623"))
        assertEquals("\u0627", normalizeArabic("\u0625"))
        assertEquals("\u064A", normalizeArabic("\u0649"))
        assertEquals("\u0647", normalizeArabic("\u0629"))
        assertEquals("a b", normalizeArabic("  a\u0640 b\u064E\u0652  "))
        assertEquals("", normalizeArabic("،؛؟"))
    }

    @Test
    fun `identical after normalisation gives similarity 1`() {
        assertEquals(1.0, jaccard("a b c", "a b c"), 0.0001)
        assertEquals(1.0, overlapCoefficient("a b c", "a b c"), 0.0001)
    }

    @Test
    fun `partial overlap is measured against the smaller word set`() {
        // 2 shared words out of 3 in each set: jaccard = 2/4, overlap = 2/3.
        assertEquals(0.5, jaccard("a b c", "a b d"), 0.0001)
        assertEquals(2.0 / 3.0, overlapCoefficient("a b c", "a b d"), 0.0001)
        // A short text fully contained in a longer one overlaps 1.0.
        assertEquals(1.0, overlapCoefficient("a b", "a b c d"), 0.0001)
        assertEquals(0.0, jaccard("", "a b"), 0.0001)
        assertTrue(overlapCoefficient("a b", "c d") < 0.01)
        assertFalse(normalizeArabic("a b") == normalizeArabic("a c"))
    }
}
