package com.pagetime.app.ui.screens.reader

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class LineLengthTest {

    @Test
    fun `characters per line is width over average character width`() {
        assertEquals(33, LineLength.charsPerLine(1000f, 30f))
        assertEquals(0, LineLength.charsPerLine(1000f, 0f))
    }

    @Test
    fun `the suggested size gives about fifty characters, inside the reader's range`() {
        // 33 a line at 24 sp: about 16 sp gives 50.
        assertEquals(16f, LineLength.fontSizeFor(50, 33, 24f), 0f)
        assertEquals(12f, LineLength.fontSizeFor(50, 10, 24f), 0f)
        assertEquals(32f, LineLength.fontSizeFor(50, 200, 12f), 0f)
        assertEquals(18f, LineLength.fontSizeFor(50, 0, 18f), 0f)
    }

    @Test
    fun `short lines are pointed out, and narrow justified lines too`() {
        assertNotNull(LineLength.advice(33, justified = true))
        assertNotNull(LineLength.advice(33, justified = false))
        assertTrue(LineLength.advice(42, justified = true)!!.contains("Left alignment"))
        assertNull(LineLength.advice(42, justified = false))
        assertNull(LineLength.advice(60, justified = true))
        assertNull(LineLength.advice(0, justified = true))
    }
}
