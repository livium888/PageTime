package com.pagetime.app.ui.screens.reader

import com.pagetime.app.ui.screens.reader.PageTurning.Zone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class PageTurningTest {

    @Test
    fun `the page is split in thirds, back, menu, forward`() {
        assertEquals(Zone.BACK, PageTurning.zoneFor(10f, 900f))
        assertEquals(Zone.BACK, PageTurning.zoneFor(299f, 900f))
        assertEquals(Zone.MENU, PageTurning.zoneFor(450f, 900f))
        assertEquals(Zone.FORWARD, PageTurning.zoneFor(601f, 900f))
        assertEquals(Zone.FORWARD, PageTurning.zoneFor(899f, 900f))
        assertEquals(Zone.MENU, PageTurning.zoneFor(10f, 0f))
    }

    @Test
    fun `a turn never leaves the book`() {
        assertEquals(4, PageTurning.target(Zone.FORWARD, 3, 10))
        assertEquals(2, PageTurning.target(Zone.BACK, 3, 10))
        assertNull(PageTurning.target(Zone.BACK, 0, 10))
        assertNull(PageTurning.target(Zone.FORWARD, 9, 10))
        assertNull(PageTurning.target(Zone.MENU, 3, 10))
    }

    @Test
    fun `a turn is reported once`() {
        assertTrue(PageTurning.shouldReport(5, 4))
        assertFalse(PageTurning.shouldReport(5, 5))
    }
}
