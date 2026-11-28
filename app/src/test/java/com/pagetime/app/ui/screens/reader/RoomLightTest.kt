package com.pagetime.app.ui.screens.reader

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RoomLightTest {

    private fun look(lux: Float, nudge: Float = 0f) = RoomLight.lookFor(RoomLight.logLux(lux), nudge)

    @Test
    fun `daylight is full brightness and neutral`() {
        assertEquals(RoomLight.Look(1f, 0f, 0f), look(5_000f))
    }

    @Test
    fun `a dark room is the lowest backlight, warm and dimmed`() {
        val dark = look(1f)
        assertEquals(0.15f, dark.brightness, 1e-6f)
        assertTrue(dark.warmth >= 0.8f)
        assertTrue(dark.dim > 0.3f)
    }

    @Test
    fun `as the room darkens the page never gets brighter or cooler`() {
        val rooms = listOf(3_000f, 1_000f, 500f, 300f, 150f, 100f, 50f, 20f, 8f, 3f, 0.5f).map { look(it) }
        rooms.zipWithNext().forEach { (lighter, darker) ->
            assertTrue(darker.brightness <= lighter.brightness)
            assertTrue(darker.warmth >= lighter.warmth)
            assertTrue(darker.dim >= lighter.dim)
        }
    }

    @Test
    fun `a living room sits in between`() {
        val room = look(100f)
        assertEquals(0.35f, room.brightness, 0.02f)
        assertEquals(0.35f, room.warmth, 0.02f)
        assertEquals(0f, room.dim, 1e-6f)
    }

    @Test
    fun `the nudge moves the page brighter or darker than the room`() {
        assertTrue(look(100f, 1f).brightness > look(100f).brightness)
        assertTrue(look(100f, -1f).brightness < look(100f).brightness)
        assertEquals(look(100f, 5f), look(100f, 1f))
    }

    @Test
    fun `values are rounded so small drifts do not re-light the window`() {
        val l = look(123f)
        listOf(l.brightness, l.warmth, l.dim).forEach { v ->
            assertEquals(0f, (v * 50f) - Math.round(v * 50f), 1e-4f)
        }
    }

    @Test
    fun `smoothing starts at the first reading, falls slowly and rises faster`() {
        val start = RoomLight.smooth(null, 100f)
        assertEquals(2f, start, 1e-4f)
        val fell = RoomLight.smooth(start, 1f) - start
        val rose = RoomLight.smooth(start, 10_000f) - start
        assertTrue(fell < 0f && rose > 0f)
        assertTrue(-fell < rose)
        // A hand over the sensor for one reading barely moves it.
        assertTrue(RoomLight.smooth(start, 0f) > 1.8f)
    }
}
