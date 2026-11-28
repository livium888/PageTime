package com.pagetime.app.ui.screens.reader

import kotlin.random.Random

/**
 * A small tile of paper grain, drawn over the page by multiplying.
 *
 * Paper is never one flat colour: it has a fine tooth and the odd fibre. The
 * tile is near-white with faint brownish specks and a few short fibres, so
 * multiplying it over the page darkens by only a few percent at most: felt
 * rather than seen. It tiles seamlessly (every pixel is independent, and
 * fibres wrap at the edges), and it is the same every time for a given seed,
 * so the page does not shimmer between frames or visits.
 *
 * Pure: it returns ARGB pixels, and the reader turns them into a bitmap.
 */
object PaperGrain {

    const val TILE = 128

    /** How dark the darkest speck may be, out of 255, before the draw alpha. */
    private const val GRAIN_DEPTH = 34
    private const val FIBRE_DEPTH = 22
    private const val FIBRES = 18

    fun pixels(size: Int = TILE, seed: Int = 7): IntArray {
        val random = Random(seed)
        val shade = IntArray(size * size) {
            // The mean of three uniforms: a soft bell, mostly light, rarely dark.
            val n = (random.nextFloat() + random.nextFloat() + random.nextFloat()) / 3f
            (kotlin.math.abs(n - 0.5f) * 2f * GRAIN_DEPTH).toInt()
        }
        repeat(FIBRES) {
            var x = random.nextInt(size)
            var y = random.nextInt(size)
            val length = 6 + random.nextInt(14)
            val horizontal = random.nextBoolean()
            repeat(length) {
                val i = y * size + x
                shade[i] = maxOf(shade[i], FIBRE_DEPTH)
                if (horizontal) x = (x + 1) % size else y = (y + 1) % size
                if (random.nextInt(4) == 0) {
                    if (horizontal) y = (y + 1) % size else x = (x + 1) % size
                }
            }
        }
        return IntArray(size * size) { i -> argbFor(shade[i]) }
    }

    /** White darkened by [shade], a little more in blue than red, like old paper. */
    fun argbFor(shade: Int): Int {
        val r = 255 - shade
        val g = 255 - (shade * 1.1f).toInt()
        val b = 255 - (shade * 1.35f).toInt()
        return (0xFF shl 24) or (r.coerceIn(0, 255) shl 16) or (g.coerceIn(0, 255) shl 8) or b.coerceIn(0, 255)
    }

    /** The draw alpha for a texture setting of 0..1. */
    fun alphaFor(texture: Float): Float = texture.coerceIn(0f, 1f) * 0.6f
}
