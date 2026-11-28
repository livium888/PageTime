package com.pagetime.app.ui.screens.reader

import com.pagetime.app.data.local.ReaderSettings
import kotlin.math.abs

/**
 * Named looks for the page, so choosing how it looks is one tap rather than
 * five sliders.
 *
 * A Kindle opens its display settings on a short list of themes and keeps the
 * fine controls behind them. The sliders here are kept for correcting a look
 * that is nearly right, but they are no longer the first thing to touch.
 *
 * A look sets only the light and paper: theme, brightness, warmth, dimming,
 * room light and texture. Font, size, spacing and margins are the reader's
 * and no look changes them. When the settings match no look, the sheet shows
 * "Your own", which is simply whatever was last tuned.
 */
object ReadingLooks {

    enum class Look(val label: String, val hint: String) {
        DAY("Day", "Cream paper, your phone's brightness"),
        EVENING("Evening", "Sepia, dimmer and warmer"),
        NIGHT("Night", "Black page, low and amber"),
        ROOM("Follow the room", "The light sensor decides"),
    }

    fun apply(look: Look, s: ReaderSettings): ReaderSettings = when (look) {
        Look.DAY -> s.copy(
            theme = "paper", roomLight = false, brightness = null,
            warmth = 0f, nightDim = 0f, paperTexture = 0.4f,
        )
        Look.EVENING -> s.copy(
            theme = "sepia", roomLight = false, brightness = 0.35f,
            warmth = 0.4f, nightDim = 0f, paperTexture = 0.4f,
        )
        Look.NIGHT -> s.copy(
            theme = "night", roomLight = false, brightness = 0.15f,
            warmth = 0.5f, nightDim = 0.25f, paperTexture = 0f,
        )
        Look.ROOM -> s.copy(
            theme = "paper", roomLight = true, roomNudge = 0f, paperTexture = 0.4f,
        )
    }

    /** The look [s] is in, or null for "Your own". */
    fun matching(s: ReaderSettings): Look? = Look.entries.firstOrNull { look ->
        val l = apply(look, s)
        l.theme == s.theme && l.roomLight == s.roomLight &&
            close(l.paperTexture, s.paperTexture) &&
            (s.roomLight && close(l.roomNudge, s.roomNudge) ||
                !s.roomLight && l.brightness.sameAs(s.brightness) &&
                close(l.warmth, s.warmth) && close(l.nightDim, s.nightDim))
    }

    private fun close(a: Float, b: Float) = abs(a - b) < 0.011f
    private fun Float?.sameAs(other: Float?) =
        if (this == null || other == null) this == other else close(this, other)
}
