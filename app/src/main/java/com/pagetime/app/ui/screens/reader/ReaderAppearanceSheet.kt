package com.pagetime.app.ui.screens.reader

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pagetime.app.data.local.ReaderSettings
import androidx.compose.material3.Switch

private val FONT_OPTIONS = listOf(
    "serif" to "Serif",
    "sans" to "Sans",
    "literata" to "Literata",
    "mono" to "Mono"
)

private val LINE_SPACING_OPTIONS = listOf(
    "Tight" to 1.2f,
    "Book" to com.pagetime.app.data.local.DEFAULT_LINE_HEIGHT,
    "Cozy" to 1.5f,
    "Relaxed" to 1.8f,
    "Airy" to 2.1f
)

private val MARGIN_OPTIONS = listOf(
    "Narrow" to 12f,
    "Comfortable" to 20f,
    "Wide" to 34f
)

private const val SAMPLE_TEXT =
    "The quick brown fox leaps over the lazy dog, while the evening sun throws " +
        "long amber shadows across the quiet street. Reading should feel like " +
        "a real book — settled, comfortable, and entirely yours."

/**
 * The Kindle-style "Aa" panel. Every control applies immediately (no save button)
 * and the preview card at the top shows the result before you close it.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderAppearanceSheet(
    settings: ReaderSettings,
    onApply: (ReaderSettings) -> Unit,
    onDismiss: () -> Unit,
    /** What the room's light sets right now, when "Lit by the room" has a reading. */
    roomLook: RoomLight.Look? = null,
    /** Smoothed log10 lux, for saying how bright the room is. */
    roomLogLux: Float? = null,
) {
    var fontSize by remember(settings.fontSizeSp) { mutableStateOf(settings.fontSizeSp) }
    var lineHeight by remember(settings.lineHeight) { mutableStateOf(settings.lineHeight) }
    var fontFamily by remember(settings.fontFamily) { mutableStateOf(settings.fontFamily) }
    var theme by remember(settings.theme) { mutableStateOf(settings.theme) }
    var margin by remember(settings.marginDp) { mutableStateOf(settings.marginDp) }
    var alignment by remember(settings.alignment) { mutableStateOf(settings.alignment) }
    var conceptHints by remember(settings.conceptHints) { mutableStateOf(settings.conceptHints) }
    var brightness by remember(settings.brightness) { mutableStateOf(settings.brightness ?: 1f) }
    var useSystemBrightness by remember(settings.brightness == null) {
        mutableStateOf(settings.brightness == null)
    }
    var warmth by remember(settings.warmth) { mutableStateOf(settings.warmth) }
    var nightDim by remember(settings.nightDim) { mutableStateOf(settings.nightDim) }
    var volumeKeys by remember(settings.volumeKeysTurnPages) {
        mutableStateOf(settings.volumeKeysTurnPages)
    }
    var roomLight by remember(settings.roomLight) { mutableStateOf(settings.roomLight) }
    var roomNudge by remember(settings.roomNudge) { mutableStateOf(settings.roomNudge) }
    var paperTexture by remember(settings.paperTexture) { mutableStateOf(settings.paperTexture) }
    var bookLayout by remember(settings.bookLayout) { mutableStateOf(settings.bookLayout) }
    var textWeight by remember(settings.textWeight) { mutableStateOf(settings.textWeight) }
    // The sliders for light and paper stay folded away while a named look is
    // in use, and open by themselves when the settings are the reader's own.
    var fineTune by remember { mutableStateOf(ReadingLooks.matching(settings) == null) }
    val sensorPresent = hasLightSensor(androidx.compose.ui.platform.LocalContext.current)

    // The darkest this theme can go, at the warmth chosen, before its text is
    // hard to read. Drives the slider's end and what is saved.
    val dimCap = PaperVeilRules.maxDim(
        paletteFor(theme).background.toArgb(), paletteFor(theme).text.toArgb(), warmth,
    )

    fun current(): ReaderSettings =
            ReaderSettings(
                fontSizeSp = fontSize,
                lineHeight = lineHeight,
                fontFamily = fontFamily,
                theme = theme,
                marginDp = margin,
                alignment = alignment,
                conceptHints = conceptHints,
                brightness = brightness.takeIf { !useSystemBrightness },
                warmth = warmth,
                nightDim = nightDim.coerceAtMost(dimCap),
                volumeKeysTurnPages = volumeKeys,
                roomLight = roomLight,
                roomNudge = roomNudge,
                paperTexture = paperTexture,
                bookLayout = bookLayout,
                textWeight = textWeight,
            )

    fun apply() = onApply(current())

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text("Appearance", style = MaterialTheme.typography.titleLarge)
            Text(
                "Changes apply instantly, like a real e-reader.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))

            // Built from the live control values rather than from the saved
            // settings, so the preview shows what a drag is DOING, not what was
            // last committed.
            AppearancePreview(
                settings = ReaderSettings(
                    fontSizeSp = fontSize,
                    lineHeight = lineHeight,
                    fontFamily = fontFamily,
                    theme = theme,
                    marginDp = margin,
                    alignment = alignment,
                    conceptHints = conceptHints,
                    brightness = brightness.takeIf { !useSystemBrightness },
                    // Following the room, the preview shows what the room sets.
                    warmth = if (roomLight && roomLook != null) roomLook.warmth else warmth,
                    nightDim = if (roomLight && roomLook != null) roomLook.dim else nightDim.coerceAtMost(dimCap),
                    volumeKeysTurnPages = volumeKeys,
                    paperTexture = paperTexture,
                    bookLayout = bookLayout,
                    textWeight = textWeight,
                )
            )

            AppearanceSectionLabel("Look")
            val lookNow = ReadingLooks.matching(current())
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ReadingLooks.Look.entries
                    .filter { it != ReadingLooks.Look.ROOM || sensorPresent }
                    .forEach { look ->
                        SelectorPill(
                            selected = lookNow == look,
                            label = look.label,
                            onClick = {
                                val l = ReadingLooks.apply(look, current())
                                theme = l.theme
                                roomLight = l.roomLight
                                roomNudge = l.roomNudge
                                useSystemBrightness = l.brightness == null
                                l.brightness?.let { brightness = it }
                                warmth = l.warmth
                                nightDim = l.nightDim
                                paperTexture = l.paperTexture
                                apply()
                            }
                        )
                    }
                if (lookNow == null) {
                    SelectorPill(selected = true, label = "Your own", onClick = { fineTune = true })
                }
            }
            Text(
                lookNow?.hint ?: "Your own mix of theme, light and paper. Pick a look to start again from one.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            AppearanceSectionLabel("Text size")
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StepperButton(enabled = fontSize > 12f, decrease = true) {
                    fontSize = (fontSize - 1f).coerceAtLeast(12f)
                    apply()
                }
                Text(
                    "Aa",
                    fontFamily = readerFontFamily(fontFamily),
                    fontSize = fontSize.sp,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    "${fontSize.toInt()} sp",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.weight(1f))
                StepperButton(enabled = fontSize < 32f, decrease = false) {
                    fontSize = (fontSize + 1f).coerceAtMost(32f)
                    apply()
                }
            }
            Slider(
                value = fontSize,
                onValueChange = { fontSize = it },
                onValueChangeFinished = { apply() },
                valueRange = 12f..32f
            )
            // How many characters a line holds at this size, font and margin,
            // measured with the reader's own text style. See LineLength.
            val measurer = androidx.compose.ui.text.rememberTextMeasurer()
            val density = androidx.compose.ui.platform.LocalDensity.current
            val screenWidthDp = androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp
            val styleNow = readerTextStyle(
                MaterialTheme.typography.bodyLarge,
                settings.copy(fontSizeSp = fontSize, fontFamily = fontFamily, alignment = alignment),
            )
            val cpl = remember(fontSize, fontFamily, margin, screenWidthDp, density) {
                val sample = "the quick brown fox jumps over the lazy dog and reads on, page after page"
                val width = measurer.measure(sample, styleNow, softWrap = false, maxLines = 1).size.width.toFloat()
                val textWidthPx = with(density) { (screenWidthDp - 2 * margin).dp.toPx() }
                LineLength.charsPerLine(textWidthPx, width / sample.length)
            }
            val justified = alignment == "justify"
            if (cpl > 0) {
                Text(
                    "About $cpl characters a line",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            LineLength.advice(cpl, justified)?.let { advice ->
                Text(advice, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val suggested = LineLength.fontSizeFor(LineLength.TARGET, cpl, fontSize)
                    if (cpl < LineLength.SHORT && suggested < fontSize) {
                        TextButton(onClick = {
                            fontSize = suggested
                            apply()
                        }) { Text("Use ${suggested.toInt()} sp") }
                    }
                    if (justified) {
                        TextButton(onClick = {
                            alignment = "left"
                            apply()
                        }) { Text("Align left") }
                    }
                }
            }

            AppearanceSectionLabel("Font")
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FONT_OPTIONS.forEach { (key, label) ->
                    SelectorPill(
                        selected = fontFamily == key,
                        label = label,
                        onClick = {
                            fontFamily = key
                            apply()
                        }
                    )
                }
            }

            AppearanceSectionLabel("Text weight")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(400 to "Regular", 500 to "Medium", 600 to "Heavier").forEach { (weight, label) ->
                    SelectorPill(
                        selected = textWeight == weight,
                        label = label,
                        onClick = {
                            textWeight = weight
                            apply()
                        }
                    )
                }
            }
            Text(
                "Thin type on a dim screen reads grey. A step heavier looks printed. Truest with Literata.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )

            AppearanceSectionLabel("Line spacing")
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LINE_SPACING_OPTIONS.forEach { (label, value) ->
                    SelectorPill(
                        selected = lineHeight == value,
                        label = label,
                        onClick = {
                            lineHeight = value
                            apply()
                        }
                    )
                }
            }

            AppearanceSectionLabel("Margins")
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MARGIN_OPTIONS.forEach { (label, value) ->
                    SelectorPill(
                        selected = margin == value,
                        label = label,
                        onClick = {
                            margin = value
                            apply()
                        }
                    )
                }
            }

            AppearanceSectionLabel("Alignment")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                SelectorPill(
                    selected = alignment != "justify",
                    label = "Left",
                    onClick = {
                        alignment = "left"
                        apply()
                    }
                )
                SelectorPill(
                    selected = alignment == "justify",
                    label = "Justify",
                    onClick = {
                        alignment = "justify"
                        apply()
                    }
                )
            }

            AppearanceSectionLabel("Concept hints in EPUBs")
            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    "off" to "Off",
                    "subtle" to "Subtle",
                    "active" to "Active"
                ).forEach { (key, label) ->
                    SelectorPill(
                        selected = conceptHints == key,
                        label = label,
                        onClick = {
                            conceptHints = key
                            apply()
                        }
                    )
                }
            }
            Text(
                "Subtle marks a few high-confidence ideas. Active shows more.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            TextButton(onClick = { fineTune = !fineTune }) {
                Text(if (fineTune) "Hide fine-tuning" else "Fine-tune theme, light and paper")
            }
            if (fineTune) {
            AppearanceSectionLabel("Theme")
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                ReaderPalettes.forEach { p ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        ThemeSwatch(selected = theme == p.key, palette = p) {
                            theme = p.key
                            apply()
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(p.label, style = MaterialTheme.typography.labelSmall)
                    }
                }
            }

            AppearanceSectionLabel("Light")
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text("Lit by the room", style = MaterialTheme.typography.titleSmall)
                    Text(
                        if (sensorPresent) {
                            "Like paper: the page follows the light around you. Bright and neutral " +
                                "in daylight, dimmer and warmer under a lamp, a low amber glow in the dark."
                        } else {
                            "This phone has no light sensor, so the page cannot follow the room."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(
                    checked = roomLight,
                    enabled = sensorPresent,
                    onCheckedChange = {
                        roomLight = it
                        apply()
                    },
                )
            }
            if (roomLight) {
                Text(
                    roomLook?.let { look ->
                        val lux = roomLogLux?.let { kotlin.math.round(Math.pow(10.0, it.toDouble())).toInt() }
                        "Room ${lux?.let { "about $it lux" } ?: "light"}: brightness ${(look.brightness * 100).toInt()}%, " +
                            "warmth ${(look.warmth * 100).toInt()}%" +
                            if (look.dim > 0f) ", dimmed ${(look.dim * 100).toInt()}%" else ""
                    } ?: "Waiting for the light sensor…",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                )
                Text(
                    when {
                        roomNudge < -0.05f -> "Darker than the room suggests"
                        roomNudge > 0.05f -> "Brighter than the room suggests"
                        else -> "As the room suggests"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                )
                Slider(
                    value = roomNudge,
                    onValueChange = { roomNudge = it },
                    onValueChangeFinished = { apply() },
                    valueRange = -1f..1f,
                )
            }

            if (!roomLight) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    if (useSystemBrightness) "Follow system" else "Brightness — ${(brightness * 100).toInt()}%",
                    style = MaterialTheme.typography.bodyMedium
                )
                TextButton(onClick = {
                    useSystemBrightness = !useSystemBrightness
                    apply()
                }) {
                    Text(if (useSystemBrightness) "Adjust" else "Use system")
                }
            }
            Slider(
                value = brightness,
                onValueChange = { brightness = it },
                onValueChangeFinished = { apply() },
                valueRange = 0.15f..1f,
                enabled = !useSystemBrightness
            )
            }

            // The two controls that do most of what software can do to stop a
            // screen reading as a light source. Neither changes the backlight:
            // they lay warm, dim air over the page, which is the only way to
            // go below the brightness floor the display driver enforces.
            AppearanceSectionLabel("Paper feel")
            if (roomLight) {
                Text(
                    "Warmth and dimming follow the room while \"Lit by the room\" is on.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            } else {
            Text(
                if (warmth <= 0f) {
                    "Warmth — off"
                } else {
                    "Warmth — ${(warmth * 100).toInt()}%"
                },
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(
                "Screens are daylight-white; paper indoors is lit by something " +
                    "warmer. A little amber is most of the difference.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Slider(
                value = warmth,
                onValueChange = { warmth = it },
                onValueChangeFinished = { apply() },
                valueRange = 0f..1f,
            )

            val shownDim = nightDim.coerceAtMost(dimCap)
            Text(
                if (shownDim <= 0f) {
                    "Dim further — off"
                } else {
                    "Dim further — ${(shownDim * 100).toInt()}%"
                },
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(
                "For reading in the dark, below the lowest brightness Android " +
                    "allows. Only affects this book, never the whole phone.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Slider(
                value = shownDim,
                onValueChange = { nightDim = it },
                onValueChangeFinished = { apply() },
                // Ends where this theme's text would stop being readable, and
                // never past the settings' own limit, so the slider cannot
                // offer a value that would be refused or that hides the page.
                valueRange = 0f..dimCap.coerceAtLeast(0.01f),
                enabled = dimCap > 0.01f,
            )
            if (PaperVeilRules.atLimit(shownDim, dimCap)) {
                Text(
                    "As dark as this theme goes: any darker and the text gets hard to read. " +
                        "Lower the brightness or choose the Night theme to go further.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            }

            Text(
                if (paperTexture <= 0f) "Paper texture — off" else "Paper texture — ${(paperTexture * 100).toInt()}%",
                style = MaterialTheme.typography.bodyMedium,
            )
            Text(
                "A faint grain, like the tooth of real paper. Best on Paper, Light and Sepia.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Slider(
                value = paperTexture,
                onValueChange = { paperTexture = it },
                onValueChangeFinished = { apply() },
                valueRange = 0f..1f,
            )

            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text("Book page", style = MaterialTheme.typography.titleSmall)
                    Text(
                        "The book's title at the head of the page instead of the clock, and a soft " +
                            "shadow at the spine. Today's reading is still on the menu bar.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(
                    checked = bookLayout,
                    onCheckedChange = {
                        bookLayout = it
                        apply()
                    },
                )
            }
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(Modifier.weight(1f)) {
                    Text("Volume keys turn pages", style = MaterialTheme.typography.titleSmall)
                    Text(
                        // Says which way round, because wired the other way it
                        // feels wrong immediately and nobody can say why.
                        "Volume down for the next page, up for the previous one. " +
                            "Only while a book is open.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Switch(
                    checked = volumeKeys,
                    onCheckedChange = {
                        volumeKeys = it
                        apply()
                    },
                )
            }
        }
    }
}

@Composable
private fun AppearancePreview(
    settings: ReaderSettings,
) {
    val palette = paletteFor(settings.theme)
    // The veil sits over the sample exactly as it sits over the page, so
    // warmth and dimming can be judged while they are being dragged rather
    // than guessed at. The sheet is its own window, so the real page behind is
    // only partly visible and updates on release.
    Box {
        Surface(
            color = palette.background,
            contentColor = palette.text,
            shape = RoundedCornerShape(14.dp)
        ) {
            Column(Modifier.padding(16.dp)) {
                Text(
                    text = SAMPLE_TEXT,
                    // The reader's own style, so what is previewed is what is
                    // rendered — hyphenation and line breaking included.
                    style = readerTextStyle(MaterialTheme.typography.bodyLarge, settings),
                    color = palette.text,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "Aa · ${settings.fontSizeSp.toInt()}pt · ${FontWeight.Normal.weight}",
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.secondary
                )
            }
        }
        PaperVeil(settings, Modifier.matchParentSize())
    }
}

@Composable
private fun AppearanceSectionLabel(text: String) {
    Spacer(Modifier.height(6.dp))
    Text(text, style = MaterialTheme.typography.titleMedium)
}

@Composable
private fun StepperButton(enabled: Boolean, decrease: Boolean, onClick: () -> Unit) {
    IconButton(onClick = onClick, enabled = enabled) {
        Icon(
            if (decrease) Icons.Filled.Remove else Icons.Filled.Add,
            contentDescription = if (decrease) "Decrease" else "Increase"
        )
    }
}

@Composable
private fun SelectorPill(selected: Boolean, label: String, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
        contentColor = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant
    ) {
        Text(label, modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
    }
}

@Composable
private fun ThemeSwatch(selected: Boolean, palette: ReaderPalette, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(palette.background)
            .border(
                width = if (selected) 3.dp else 1.dp,
                // A fixed light grey here was all but invisible against the
                // light surface, which is the one place this outline has to do
                // any work. The theme has an outline colour for exactly this.
                color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
                shape = CircleShape
            )
            .clickable(onClick = onClick)
    )
}