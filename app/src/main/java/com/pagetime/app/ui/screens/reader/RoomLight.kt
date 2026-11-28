package com.pagetime.app.ui.screens.reader

import kotlin.math.log10
import kotlin.math.roundToInt

/**
 * The page lit by the room, the way paper is.
 *
 * WHY THIS IS THE PART THAT MATTERS
 *
 * Paper and e-ink give off no light: they return a share of whatever falls on
 * them, so a page is never brighter than the room it is in. A phone is a lamp,
 * and at a fixed setting it is too dim in sunlight and a torch in bed. What
 * reads as "a screen" is mostly that mismatch, more than any colour or texture.
 *
 * So the light sensor's reading (in lux) picks the backlight, the warmth and
 * the extra dimming together, along one curve:
 *
 *  - daylight, 1000 lux and up: full brightness, neutral page
 *  - a bright room, about 300: brightness 0.6, a touch warm
 *  - a living room, about 100: brightness 0.35, warmer
 *  - a lamp in the evening, about 20: the lowest backlight, warm, a little dim
 *  - a dark room, 3 and under: lowest backlight, amber, dimmed like a front light
 *
 * The points are judgement, not measurement: they follow how e-readers' own
 * front lights behave (dimmer and warmer as the room darkens), and the reader
 * can nudge the whole curve brighter or darker. The dimming is still held
 * above a readable contrast by [PaperVeilRules] at draw time.
 *
 * WHY IT MOVES SLOWLY
 *
 * A hand passing over the sensor or a shadow across the page would otherwise
 * flash the screen. The reading is smoothed on a log scale (the eye judges
 * light by ratios), slowly when it falls and a little faster when it rises,
 * and the result is rounded so the window is not re-lit for every flicker.
 */
object RoomLight {

    data class Look(val brightness: Float, val warmth: Float, val dim: Float)

    /** (log10 lux, brightness, warmth, dim), darkest first. Values sit on the 0.02 grid [step] rounds to; 0.16 is the lowest backlight, just above the reader's 0.15 floor. */
    private val CURVE = listOf(
        floatArrayOf(0.5f, 0.16f, 0.85f, 0.35f),
        floatArrayOf(1.3f, 0.16f, 0.60f, 0.10f),
        floatArrayOf(2.0f, 0.35f, 0.35f, 0.00f),
        floatArrayOf(2.5f, 0.60f, 0.15f, 0.00f),
        floatArrayOf(3.0f, 1.00f, 0.00f, 0.00f),
    )

    /** How far a full nudge moves the curve, in decades of lux. */
    private const val NUDGE_DECADES = 0.8f

    fun logLux(lux: Float): Float = log10(lux.coerceAtLeast(0.1f))

    /** The look for a room at [logLux] (log10 of lux), nudged by [nudge] in -1..1. */
    fun lookFor(logLux: Float, nudge: Float = 0f): Look {
        val x = logLux + nudge.coerceIn(-1f, 1f) * NUDGE_DECADES
        val first = CURVE.first()
        val last = CURVE.last()
        val point = when {
            x <= first[0] -> first
            x >= last[0] -> last
            else -> {
                val upper = CURVE.indexOfFirst { it[0] >= x }
                val a = CURVE[upper - 1]
                val b = CURVE[upper]
                val t = (x - a[0]) / (b[0] - a[0])
                FloatArray(4) { i -> a[i] + (b[i] - a[i]) * t }
            }
        }
        return Look(step(point[1]), step(point[2]), step(point[3]))
    }

    /**
     * The next smoothed reading, from [previous] (log lux, or null for the first)
     * and a new sensor value in lux.
     */
    fun smooth(previous: Float?, lux: Float): Float {
        val target = logLux(lux)
        if (previous == null) return target
        val rate = if (target < previous) FALLING else RISING
        return previous + (target - previous) * rate
    }

    private const val FALLING = 0.05f
    private const val RISING = 0.15f

    /** Rounded to 0.02, so small drifts do not re-light the window. */
    private fun step(v: Float): Float = (v * 50f).roundToInt() / 50f
}
