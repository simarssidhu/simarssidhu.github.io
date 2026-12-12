package com.mealmap.app.share

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SilentShareUrlExtractorTest {

    @Test
    fun extractsUrlFromTikTokShareCaption() {
        val raw = "Check out this creamy garlic chicken! https://www.tiktok.com/@mealmap/video/734120118821112."
        assertEquals(
            "https://www.tiktok.com/@mealmap/video/734120118821112",
            SilentShareReceiverActivity.extractFirstHttpUrl(raw)
        )
    }

    @Test
    fun extractsUrlFromInstagramReelText() {
        val raw = "https://www.instagram.com/reel/C8xMealMapSalmon01/?igsh=abc"
        assertEquals(
            "https://www.instagram.com/reel/C8xMealMapSalmon01/?igsh=abc",
            SilentShareReceiverActivity.extractFirstHttpUrl(raw)
        )
    }

    @Test
    fun returnsNullWhenNoHttpUrlPresent() {
        assertNull(SilentShareReceiverActivity.extractFirstHttpUrl("Just some plain grocery notes"))
        assertNull(SilentShareReceiverActivity.extractFirstHttpUrl(null))
    }
}
