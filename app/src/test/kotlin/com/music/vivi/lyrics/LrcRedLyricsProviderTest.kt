package com.music.vivi.lyrics

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LrcRedLyricsProviderTest {
    @Test
    fun wordLevelTimestamps() {
        val ttml = """<tt xmlns="http://www.w3.org/ns/ttml"><body><div><p begin="0:05.500" end="0:08.000"><span begin="0:05.500" end="0:06.500">hello</span> <span begin="0:06.500" end="0:08.000">world</span></p></div></body></tt>"""
        assertEquals(
            "[00:05.50]<00:05.50>hello <00:06.50>world<00:08.00>",
            LrcRedLyricsProvider.parseTtmlToLrc(ttml),
        )
    }

    @Test
    fun skipsTranslationAndSeparatesBackground() {
        val ttml = """<tt xmlns="http://www.w3.org/ns/ttml"><body><div><p ttm:agent="v1" begin="0:59.996" end="1:02.500"><span begin="0:59.996" end="1:01.000">Love</span> <span begin="1:01.000" end="1:02.000">again</span><span ttm:role="x-bg"><span begin="1:01.500" end="1:02.500">(again)</span></span><span ttm:role="x-translation">Amor</span></p></div></body></tt>"""
        val lrc = LrcRedLyricsProvider.parseTtmlToLrc(ttml)
        assertEquals(
            "[00:59.99]{agent:v1}<00:59.99>Love <01:01.00>again<01:02.00>\n[00:59.99]{bg}{agent:v1}<01:01.50>(again)<01:02.50>",
            lrc,
        )
        assertFalse(lrc.contains("Amor"))
    }

    @Test
    fun nestedSpansRestoreOuterTimingAndIgnoreExtraClosingTags() {
        val ttml = """<tt><body><div><p begin="0:01.000" end="0:05.000"><span begin="0:02.000" end="0:04.000">outer <span begin="0:03.000" end="0:03.500">inner</span> back</span></span></p></div></body></tt>"""
        assertEquals(
            "[00:01.00]<00:02.00>outer <00:03.00>inner<00:02.00> back<00:04.00>",
            LrcRedLyricsProvider.parseTtmlToLrc(ttml),
        )
    }

    @Test
    fun emptyAndPlainParagraphHandled() {
        assertEquals("", LrcRedLyricsProvider.parseTtmlToLrc(""))
        val plain = """<tt><body><div><p begin="0:01.000" end="0:03.000">plain line</p></div></body></tt>"""
        assertTrue(LrcRedLyricsProvider.parseTtmlToLrc(plain) == "[00:01.00]plain line")
    }
}
