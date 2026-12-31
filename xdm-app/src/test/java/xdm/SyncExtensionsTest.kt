package xdm

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import xdm.capture.MediaFilter
import xdm.integration.requestFileExts

class SyncExtensionsTest {

    @Test
    fun subtitleExtensionsAreSentWithoutLeadingDot() {
        val videoExts = listOf("MP4", "MKV")
        val result = requestFileExts(videoExts, detectSubtitles = true)

        assertTrue(result.containsAll(videoExts))
        assertTrue(result.containsAll(MediaFilter.SUBTITLE_EXTENSIONS))
        assertTrue(result.none { it.startsWith(".") }, "requestFileExts must not include leading dots: $result")
    }

    @Test
    fun subtitleExtensionsAreOmittedWhenDetectionDisabled() {
        val videoExts = listOf("MP4", "WEBM")
        val result = requestFileExts(videoExts, detectSubtitles = false)

        assertEquals(videoExts, result)
        assertFalse(result.any { it in MediaFilter.SUBTITLE_EXTENSIONS })
    }
}
