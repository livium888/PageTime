package com.pagetime.app.ui.screens.reader

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageShader
import androidx.compose.ui.graphics.ShaderBrush
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.dp
import com.pagetime.app.data.local.ReaderSettings

/**
 * A sheet of warm, dim air laid over the page.
 *
 * WHY A VEIL RATHER THAN A BRIGHTNESS SETTING
 *
 * The reader already lowers the window's backlight, and that is the right
 * first move. It runs out at Android's minimum, which in a dark room is still
 * brighter than a lit page — and no application can go below it, because it is
 * the display driver's floor rather than a policy.
 *
 * What an app can do is draw over its own window. Black at low alpha takes the
 * page below that floor; multiplying by a warm colour shifts a 6500K
 * daylight-white page toward the colour paper takes under a lamp. Both are the same one-line
 * mechanism, and together they are most of what software can do to stop a
 * screen reading as a light source.
 *
 * WHAT IT IS NOT
 *
 * It is not a blue-light filter making a health claim, and it is not a
 * system-wide overlay: it covers this window only and disappears with the
 * reader, so nothing it does can outlive the book or reach another app.
 *
 * WHY IT CANNOT SWALLOW A TAP
 *
 * It draws and nothing else. Compose delivers touches to nodes that ask for
 * them, and this one never does, so page turns and the chrome toggle pass
 * straight through. A veil that ate the page-turn gesture would be a far worse
 * bug than the glare it was added to fix.
 */
@Composable
fun PaperVeil(settings: ReaderSettings, modifier: Modifier = Modifier) {
    val warmth = settings.warmth
    val palette = paletteFor(settings.theme)
    // Held to what this theme can take: a dim saved under another theme, or
    // with more warmth, must not leave the text unreadable. See PaperVeilRules.
    val dim = PaperVeilRules.effectiveDim(
        settings.nightDim, palette.background.toArgb(), palette.text.toArgb(), warmth,
    )
    val texture = settings.paperTexture
    val spine = settings.bookLayout
    if (warmth <= 0f && dim <= 0f && texture <= 0f && !spine) return
    // One small tile, made once and repeated across the page.
    val grain = remember {
        val px = PaperGrain.pixels()
        ShaderBrush(
            ImageShader(
                android.graphics.Bitmap.createBitmap(
                    px, PaperGrain.TILE, PaperGrain.TILE, android.graphics.Bitmap.Config.ARGB_8888,
                ).asImageBitmap(),
                TileMode.Repeated,
                TileMode.Repeated,
            )
        )
    }

    // Warm first (a multiply, so black stays black), then black over it. Two
    // passes rather than one blended colour because they are independent
    // controls: warming a bright page and darkening a warm one are different
    // requests, and the reader may want either on its own.
    //
    // Multiply blends with what is already drawn beneath this node in the
    // window, which is the page: the node must not be given its own offscreen
    // layer, where there would be nothing to multiply.
    //
    // drawBehind, not drawWithContent — this Box holds nothing. Everything it
    // covers is beneath it in the parent's stack, so the rectangles ARE the
    // whole of what it draws.
    Box(
        modifier
            .fillMaxSize()
            .drawBehind {
                // Grain first, so warmth and dimming apply to it like to the page.
                if (texture > 0f) {
                    drawRect(grain, alpha = PaperGrain.alphaFor(texture), blendMode = BlendMode.Multiply)
                }
                // The shadow where a page curves into the spine.
                if (spine) {
                    val width = 16.dp.toPx()
                    drawRect(
                        Brush.horizontalGradient(
                            listOf(Color.Black.copy(alpha = 0.12f), Color.Transparent),
                            endX = width,
                        ),
                        size = Size(width, size.height),
                    )
                }
                if (warmth > 0f) {
                    drawRect(Color(PaperVeilRules.tintArgb(warmth)), blendMode = BlendMode.Multiply)
                }
                if (dim > 0f) drawRect(Color.Black.copy(alpha = dim))
            }
    )
}
