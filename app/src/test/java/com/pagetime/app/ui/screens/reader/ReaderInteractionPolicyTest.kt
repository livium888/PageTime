package com.pagetime.app.ui.screens.reader

import org.junit.Assert.assertTrue
import org.junit.Test

class ReaderInteractionPolicyTest {
    @Test
    fun `a tap in the middle toggles the chrome and the edges turn the page`() {
        assertTrue(ReaderInteractionPolicy.togglesChromeOnTap())
        assertTrue(ReaderInteractionPolicy.turnsPageOnEdgeTap())
    }

    @Test
    fun `swipe remains the deliberate page movement gesture`() {
        assertTrue(ReaderInteractionPolicy.turnsPageOnSwipe())
    }
}
