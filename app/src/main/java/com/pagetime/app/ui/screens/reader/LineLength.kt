package com.pagetime.app.ui.screens.reader

import kotlin.math.roundToInt

/**
 * How many characters fit on a line, and what to suggest when it is too few.
 *
 * WHY THIS MATTERS MORE THAN IT LOOKS
 *
 * Typographers put comfortable reading at about 45 to 80 characters a line,
 * around 60 for a practised reader, and on-screen studies found longer lines
 * read no slower. A phone at a large font size lands near 30: the eye jumps
 * back every few words, pages turn constantly, and justified text has so few
 * words per line that the spaces between them stretch into gaps and long words
 * break at the end of almost every line.
 *
 * Nothing is changed for the reader. The sheet says how many characters a
 * line holds and offers the font size that would give about [TARGET], and
 * left alignment when the lines are narrow and justified.
 */
object LineLength {

    /** Below this, lines are short enough to say so. */
    const val SHORT = 40

    /** Justified text below this many characters a line gaps visibly. */
    const val JUSTIFY_MIN = 45

    /** What a suggested font size aims for. */
    const val TARGET = 50

    fun charsPerLine(textWidthPx: Float, avgCharWidthPx: Float): Int =
        if (avgCharWidthPx <= 0f) 0 else (textWidthPx / avgCharWidthPx).toInt()

    /**
     * The whole font size, within the reader's 12 to 32, that gives about
     * [target] characters a line. Character width grows in step with font
     * size, so the current measurement scales.
     */
    fun fontSizeFor(target: Int, currentCpl: Int, currentSize: Float): Float {
        if (currentCpl <= 0 || target <= 0) return currentSize
        return (currentSize * currentCpl / target).roundToInt().toFloat().coerceIn(12f, 32f)
    }

    /** What to say about [cpl], or null when there is nothing worth saying. */
    fun advice(cpl: Int, justified: Boolean): String? = when {
        cpl <= 0 -> null
        cpl < SHORT && justified ->
            "Short lines: the eye jumps back every few words, and justified text stretches the gaps between them."
        cpl < SHORT -> "Short lines: the eye jumps back every few words. Books usually hold 45 to 75."
        cpl < JUSTIFY_MIN && justified -> "Lines this narrow justify unevenly. Left alignment keeps the spacing even."
        else -> null
    }
}
