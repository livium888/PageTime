package com.pagetime.app.ui.screens.reader

/** Keeps accidental taps separate from deliberate reading gestures. */
object ReaderInteractionPolicy {
    fun togglesChromeOnTap(): Boolean = true

    /**
     * On, as on a Kindle or Kobo: the outer thirds of the page turn it (see
     * PageTurning). It was off for fear of accidental turns; a tap on the other
     * side undoes one, and an e-reader without it feels broken.
     */
    fun turnsPageOnEdgeTap(): Boolean = true

    fun turnsPageOnSwipe(): Boolean = true
}
