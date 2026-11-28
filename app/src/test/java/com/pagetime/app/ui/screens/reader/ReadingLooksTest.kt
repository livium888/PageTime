package com.pagetime.app.ui.screens.reader

import com.pagetime.app.data.local.ReaderSettings
import com.pagetime.app.ui.screens.reader.ReadingLooks.Look
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ReadingLooksTest {

    private val mine = ReaderSettings(fontSizeSp = 21f, fontFamily = "literata", marginDp = 34f, textWeight = 500)

    @Test
    fun `every look is recognised once applied`() {
        Look.entries.forEach { look ->
            assertEquals(look, ReadingLooks.matching(ReadingLooks.apply(look, mine)))
        }
    }

    @Test
    fun `a look never touches font, size, spacing, margins or weight`() {
        Look.entries.forEach { look ->
            val l = ReadingLooks.apply(look, mine)
            assertEquals(mine.fontSizeSp, l.fontSizeSp)
            assertEquals(mine.fontFamily, l.fontFamily)
            assertEquals(mine.lineHeight, l.lineHeight)
            assertEquals(mine.marginDp, l.marginDp)
            assertEquals(mine.textWeight, l.textWeight)
        }
    }

    @Test
    fun `nudging a look makes it your own`() {
        val day = ReadingLooks.apply(Look.DAY, mine)
        assertNull(ReadingLooks.matching(day.copy(warmth = 0.3f)))
        assertNull(ReadingLooks.matching(day.copy(theme = "light")))
        val room = ReadingLooks.apply(Look.ROOM, mine)
        assertNull(ReadingLooks.matching(room.copy(roomNudge = 0.5f)))
    }

    @Test
    fun `following the room ignores the manual light it leaves behind`() {
        val room = ReadingLooks.apply(Look.ROOM, mine.copy(warmth = 0.9f, brightness = 0.2f))
        assertEquals(Look.ROOM, ReadingLooks.matching(room))
    }

    @Test
    fun `the night look stays readable under the dim limit`() {
        val night = ReadingLooks.apply(Look.NIGHT, mine)
        val p = paletteForTest(night.theme)
        assertTrue(PaperVeilRules.contrast(p.first, p.second, night.warmth, night.nightDim) >= PaperVeilRules.MIN_CONTRAST)
    }

    private fun paletteForTest(theme: String): Pair<Int, Int> = when (theme) {
        "night" -> 0xFF000000.toInt() to 0xFFB0B0B0.toInt()
        else -> error(theme)
    }
}
