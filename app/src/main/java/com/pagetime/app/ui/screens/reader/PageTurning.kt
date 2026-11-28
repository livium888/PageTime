package com.pagetime.app.ui.screens.reader

/**
 * Where a tap on the page goes, and when a page turn is worth reporting.
 *
 * TAPPING TURNS, AND THE PAGE JUST APPEARS
 *
 * On a Kindle or a Kobo the page is turned by a tap at the edge, and the next
 * page simply replaces it: e-ink cannot animate, and the stillness turned out
 * to be part of what makes those devices calm. The text reader used to turn
 * only by swiping, with a sliding animation, and a tap at either edge did
 * nothing. Now the page is split in thirds as on a Kobo: the left third goes
 * back, the right third forward, and the middle opens the menu. Swiping still
 * works and still slides, because a drag that jumped would feel broken.
 *
 * A turn is reported once. A tap turns the page instantly and reports it
 * itself, since an instant move may never show as "scrolling" to the pager's
 * own listener; that listener then skips the page already reported, or the
 * reading guard would see two turns and think the reader was racing.
 */
object PageTurning {

    enum class Zone { BACK, MENU, FORWARD }

    fun zoneFor(x: Float, width: Float): Zone = when {
        width <= 0f -> Zone.MENU
        x < width / 3f -> Zone.BACK
        x > width * 2f / 3f -> Zone.FORWARD
        else -> Zone.MENU
    }

    /** The page a tap in [zone] goes to from [current], or null when there is none. */
    fun target(zone: Zone, current: Int, pageCount: Int): Int? {
        val next = when (zone) {
            Zone.BACK -> current - 1
            Zone.FORWARD -> current + 1
            Zone.MENU -> return null
        }
        return next.takeIf { it in 0 until pageCount }
    }

    /** Whether a move to [page] still needs reporting, given the last page reported. */
    fun shouldReport(page: Int, lastReported: Int): Boolean = page != lastReported
}
