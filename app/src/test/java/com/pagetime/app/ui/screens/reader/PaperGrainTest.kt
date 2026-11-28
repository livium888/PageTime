package com.pagetime.app.ui.screens.reader

import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PaperGrainTest {

    private fun channels(argb: Int) = Triple((argb shr 16) and 0xFF, (argb shr 8) and 0xFF, argb and 0xFF)

    @Test
    fun `the tile is opaque, near white and never dark`() {
        val px = PaperGrain.pixels()
        assertEquals(PaperGrain.TILE * PaperGrain.TILE, px.size)
        px.forEach { p ->
            assertEquals(0xFF, (p ushr 24) and 0xFF)
            val (r, g, b) = channels(p)
            assertTrue(r >= 215 && g >= 210 && b >= 200)
        }
    }

    @Test
    fun `it is mostly light, with some texture`() {
        val reds = PaperGrain.pixels().map { channels(it).first }
        assertTrue(reds.average() > 240.0)
        assertTrue(reds.distinct().size > 10)
    }

    @Test
    fun `the same seed gives the same tile, so the page does not shimmer`() {
        assertArrayEquals(PaperGrain.pixels(seed = 3), PaperGrain.pixels(seed = 3))
    }

    @Test
    fun `specks are warmer than grey, like old paper`() {
        val (r, g, b) = channels(PaperGrain.argbFor(20))
        assertTrue(r > g && g > b)
        assertEquals(0xFFFFFFFF.toInt(), PaperGrain.argbFor(0))
    }

    @Test
    fun `texture strength maps to a gentle alpha`() {
        assertEquals(0f, PaperGrain.alphaFor(0f), 1e-6f)
        assertEquals(0.6f, PaperGrain.alphaFor(1f), 1e-6f)
        assertEquals(0.6f, PaperGrain.alphaFor(3f), 1e-6f)
    }
}
