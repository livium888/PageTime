package com.pagetime.app.ui.screens.reader

import android.graphics.RectF

import android.Manifest
import android.app.Activity
import android.content.pm.PackageManager
import android.os.Build
import android.app.Application
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.os.Bundle
import android.os.SystemClock
import android.view.WindowManager
import android.view.ActionMode
import android.view.Menu
import android.view.MenuItem
import android.widget.FrameLayout
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.ExpandMore
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.outlined.Bookmark
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.CopyAll
import androidx.compose.material.icons.outlined.Brightness5
import androidx.compose.material.icons.outlined.FindInPage
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.NightsStay
import androidx.compose.material.icons.outlined.NoteAdd
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Rule
import androidx.compose.material.icons.outlined.School
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material.icons.outlined.Timer
import androidx.compose.material.icons.outlined.Highlight
import androidx.compose.material.icons.outlined.PauseCircle
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.PlaylistPlay
import androidx.compose.material.icons.outlined.StopCircle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.AnnotatedString
import com.pagetime.app.data.library.MarkdownText
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import com.pagetime.app.data.learning.CardNudge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.produceState
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.displayCutout
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.fragment.app.FragmentActivity
import androidx.fragment.app.commitNow
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.pagetime.app.R
import com.pagetime.app.data.LumenAddress
import com.pagetime.app.data.LumenDraft
import com.pagetime.app.data.local.LumenCardEntity
import com.pagetime.app.data.local.MapMoment
import com.pagetime.app.data.PagemarkSession
import com.pagetime.app.data.TextHighlightSpans
import com.pagetime.app.data.local.PagemarkEntity
import com.pagetime.app.data.local.TextHighlightEntity
import com.pagetime.app.data.local.ReaderSettings
import com.pagetime.app.data.local.isReadiumBook
import com.pagetime.app.data.local.isReflowedText
import com.pagetime.app.ui.formatClock
import com.pagetime.app.ui.formatMinutes
import kotlinx.coroutines.launch
import kotlinx.coroutines.delay
import kotlinx.coroutines.yield
import org.json.JSONObject
import org.readium.r2.navigator.epub.EpubNavigatorFactory
import org.readium.r2.navigator.epub.EpubNavigatorFragment
import org.readium.r2.navigator.epub.EpubPreferences
import org.readium.r2.navigator.input.InputListener
import org.readium.r2.navigator.input.TapEvent
import org.readium.r2.navigator.preferences.Color as ReadiumColor
import org.readium.r2.navigator.preferences.FontFamily as ReadiumFontFamily
import org.readium.r2.navigator.preferences.Theme
import org.readium.r2.navigator.preferences.TextAlign as ReadiumTextAlign
import org.readium.r2.shared.ExperimentalReadiumApi
import org.readium.r2.shared.InternalReadiumApi
import org.readium.r2.shared.publication.Link
import org.readium.r2.shared.publication.Locator
import org.readium.r2.shared.publication.Publication
import org.readium.r2.shared.publication.indexOfFirstWithHref

private const val NAVIGATOR_TAG = "readium_navigator"

/**
 * The plain-text page's own vertical padding.
 *
 * Named because the long-press maths has to subtract it to turn a tap into a
 * character: the gesture handler sits outside the padding and the text does
 * not. Two literals that have to agree is how a tap starts selecting the line
 * above the word.
 */
private val PageVerticalPadding = 10.dp

/** The strip above the page that holds the clock. */
private val ReaderHeaderHeight = 28.dp

/** The one line under the page: time left and how far in. */
private val ReaderFooterHeight = 36.dp

/** Slack kept below a page's measured height, so rounding can never hide a last line. */
private val PAGE_FIT_MARGIN = 4.dp

/** Item ids for the actions added to the text-selection menu. */
private const val MENU_EXPLAIN = 1
private const val MENU_SIMPLER = 2
private const val MENU_SAVE_HIGHLIGHT = 3
private const val MENU_CAPTURE = 4

private enum class TapZone { CENTER }

@Composable
private fun MapMomentPrompt(
    moment: MapMoment,
    onExplore: () -> Unit,
    onDismiss: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.secondaryContainer,
        contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
        shape = RoundedCornerShape(20.dp),
        tonalElevation = 4.dp,
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("A new map moment", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "${moment.conceptCount} new ideas · ${moment.relationshipCount} connections",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Filled.Close, contentDescription = "Dismiss")
                }
            }
            moment.featuredConcept?.let { concept ->
                Text(
                    moment.featuredRelationship?.let { "$concept $it" } ?: concept,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Button(onClick = onExplore) { Text("Explore in 2 minutes") }
                TextButton(onClick = onDismiss) { Text("Not now") }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReaderScreen(
    bookId: String,
    onBack: () -> Unit,
    onOpenConcepts: (String) -> Unit = {},
    onExplainBack: (bookId: String, chapterIndex: Int, chapterTitle: String, bookTitle: String, locatorJson: String?, textOffset: Int?) -> Unit = { _, _, _, _, _, _ -> },
    onOpenLumenCards: (String) -> Unit = {},
    onOpenPagemarks: () -> Unit = {},
    onOpenHighlights: (String) -> Unit = {},
    onOpenReview: () -> Unit = {},
    /** "See more" on the finished-book card: opens Discover's reader picks. */
    onSeeMorePicks: () -> Unit = {},
) {
    val context = LocalContext.current
    val app = context.applicationContext as Application
    val vm: ReaderViewModel = viewModel(factory = ReaderViewModelFactory(app, bookId))
    // Cards from your own LLM (docs/decisions/0002). Its own view model so the
    // sheet's state survives the reader recomposing while the reader is away.
    val cardsVm: ManualCardsViewModel =
        viewModel(key = "make-cards-$bookId", factory = ManualCardsViewModelFactory(app, bookId))
    // A Socratic conversation about the same stretch, in the reader's own AI app.
    val talkVm: TalkViewModel =
        viewModel(key = "talk-$bookId", factory = TalkViewModelFactory(app, bookId))

    val book by vm.book.collectAsStateWithLifecycle()
    val bookText by vm.bookText.collectAsStateWithLifecycle()
    val textContent = bookText?.text
    val initialTextFraction by vm.initialTextFraction.collectAsStateWithLifecycle()
    val initialTextOffset by vm.initialTextOffset.collectAsStateWithLifecycle()
    val sessionSeconds by vm.sessionSeconds.collectAsStateWithLifecycle()
    val bookWords by vm.bookWords.collectAsStateWithLifecycle()
    val creditedSeconds by vm.creditedSeconds.collectAsStateWithLifecycle()
    val balanceSeconds by vm.balanceSeconds.collectAsStateWithLifecycle()
    val readerError by vm.error.collectAsStateWithLifecycle()
    val guardState by vm.guardState.collectAsStateWithLifecycle()
    val progress by vm.progress.collectAsStateWithLifecycle()
    val savedSettings by vm.readerSettings.collectAsStateWithLifecycle()
    // With "Lit by the room" on, the light sensor supplies brightness, warmth
    // and dimming; everything below draws from these effective settings. The
    // saved manual values are kept for when it is turned off. See RoomLight.
    val roomLogLux by rememberRoomLogLux(savedSettings.roomLight)
    val roomLook = roomLogLux?.let { RoomLight.lookFor(it, savedSettings.roomNudge) }
    val settings = if (savedSettings.roomLight && roomLook != null) {
        savedSettings.copy(brightness = roomLook.brightness, warmth = roomLook.warmth, nightDim = roomLook.dim)
    } else {
        savedSettings
    }
    val publication by vm.publication.collectAsStateWithLifecycle()
    val initialLocatorJson by vm.initialLocatorJson.collectAsStateWithLifecycle()
    val initialLocatorReady by vm.initialLocatorReady.collectAsStateWithLifecycle()
    val bookmarkPresent by vm.bookmarkPresent.collectAsStateWithLifecycle()
    val checkpointPresent by vm.checkpointPresent.collectAsStateWithLifecycle()
    val pendingFormat by vm.pendingFormat.collectAsStateWithLifecycle()
    val formatError by vm.formatError.collectAsStateWithLifecycle()
    val resumeNotice by vm.resumeNotice.collectAsStateWithLifecycle()
    val mapMoment by vm.mapMoment.collectAsStateWithLifecycle()
    val conceptMap by vm.conceptMap.collectAsStateWithLifecycle()
    val lumenDraft by vm.lumenDraft.collectAsStateWithLifecycle()
    val lumenCapturing by vm.lumenCapturing.collectAsStateWithLifecycle()
    val answer by vm.answer.collectAsStateWithLifecycle()
    val pendingAsk by vm.pendingAsk.collectAsStateWithLifecycle()
    val askError by vm.askError.collectAsStateWithLifecycle()
    val answerError by vm.answerError.collectAsStateWithLifecycle()
    val lumenFileSuggestions by vm.lumenFileSuggestions.collectAsStateWithLifecycle()
    val bookSearch by vm.bookSearch.collectAsStateWithLifecycle()
    val promptState by vm.promptState.collectAsStateWithLifecycle()
    val pagemarks by vm.pagemarks.collectAsStateWithLifecycle()
    val activePagemark: PagemarkEntity? = pagemarks.firstOrNull { it.state == "READING" }
    // The span the reader is inside, in words. A chunk's start and end are
    // otherwise nowhere on the screen, which is why the feature reads as
    // invisible however well it works.
    val activeChunkSpan: String? = activePagemark?.let {
        PagemarkSession.spanLabel(it.startFraction, it.endFraction)
    }
    val highlights by vm.highlights.collectAsStateWithLifecycle()
    val pendingHighlightStart by vm.pendingTxtHighlightStart.collectAsStateWithLifecycle()
    val sentenceGrab by vm.sentenceGrab.collectAsStateWithLifecycle()

    val palette = paletteFor(settings.theme)

    var showSettings by remember { mutableStateOf(false) }
    var showToc by remember { mutableStateOf(false) }
    var showChapterReviewPrompt by remember { mutableStateOf(false) }
    // The chapter the prompt is offering to explain — captured at the moment
    // the reader crosses into the next one, since by the time they tap
    // "Explain what you learned" currentChapterIndex has already moved on.
    var reviewPromptChapterIndex by remember { mutableStateOf<Int?>(null) }
    // Highest chapter already offered this sitting, so paging back and forth
    // across the same boundary doesn't nag on every crossing.
    var lastPromptedChapterIndex by remember { mutableStateOf(-1) }
    var showStats by remember { mutableStateOf(false) }
    var showSleepTimer by remember { mutableStateOf(false) }
    var showCloseChunk by remember { mutableStateOf(false) }
    // The question sheet for a re-read chunk: the one place a chunk turns into
    // something that outlives it.
    var showChunkCard by remember { mutableStateOf(false) }
    var showGoTo by remember { mutableStateOf(false) }
    var showBookSearch by remember { mutableStateOf(false) }
    var showPromptList by remember { mutableStateOf(false) }
    var showMakeCards by remember { mutableStateOf(false) }
    val cardOffer by vm.cardOffer.collectAsStateWithLifecycle()
    val cardOfferOwed by vm.cardOfferOwed.collectAsStateWithLifecycle()
    var showCardOfferOnExit by remember { mutableStateOf(false) }
    val chapterRecall by vm.chapterRecall.collectAsStateWithLifecycle()
    chapterRecall?.let { prompt ->
        // The card suggestion and this are both "between chapters" moments; one at a time.
        if (cardOffer == null) ChapterRecallSheet(prompt = prompt, onDone = vm::dismissChapterRecall)
    }
    val openMakeCards: () -> Unit = {
        book?.let { b ->
            // The sheet reads the position once, as it opens, so the
            // span does not move while the reader looks at its edges.
            cardsVm.open(
                b,
                startHere = vm.currentSpanPoint(forStart = true),
                endHere = vm.currentSpanPoint(forStart = false),
            )
            showMakeCards = true
        }
    }
    var showTalk by remember { mutableStateOf(false) }
    val openTalk: () -> Unit = {
        book?.let { b ->
            talkVm.open(
                b,
                startHere = vm.currentSpanPoint(forStart = true),
                endHere = vm.currentSpanPoint(forStart = false),
            )
            showTalk = true
        }
    }
    // Closing the book with a suggestion owed that never found a break to
    // appear at: ask once on the way out. Declining it closes the book.
    val closeBook: () -> Unit = {
        if (cardOfferOwed != null && !showMakeCards) showCardOfferOnExit = true else onBack()
    }
    BackHandler(enabled = cardOfferOwed != null && !showMakeCards && !showCardOfferOnExit) {
        showCardOfferOnExit = true
    }
    var showMapMoment by remember { mutableStateOf(false) }
    // Show the chrome briefly on entry so the reader's options are discoverable;
    // it fades away automatically and can be recalled with a center tap.
    var controlsVisible by remember { mutableStateOf(true) }
    // The Options dropdown is rendered inside the top bar, but the chrome's idle
    // timer is owned here — and it has to stand down while that menu is open, or
    // the menu is disposed with the bar while the reader is still working
    // through it. A state object rather than a boolean plus a callback so the
    // menu's rows keep closing it by plain assignment.
    val optionsMenuOpen = remember { mutableStateOf(false) }
    var textPageLabel by remember { mutableStateOf<String?>(null) }
    var navigator by remember { mutableStateOf<EpubNavigatorFragment?>(null) }
    var chapterLabel by remember { mutableStateOf<String?>(null) }
    var currentChapterHref by remember { mutableStateOf<String?>(null) }
    var currentChapterIndex by remember { mutableStateOf<Int?>(null) }
    var currentLocator by remember { mutableStateOf<Locator?>(null) }
    var activeConceptId by remember { mutableStateOf<String?>(null) }
    var sleepDeadline by remember { mutableStateOf<Long?>(null) }
    var txtGoRequest by remember { mutableStateOf<Pair<Float, Long>?>(null) }
    var txtOffsetRequest by remember { mutableStateOf<Pair<Int, Long>?>(null) }
    // A text book's headings, as its chapter list. Pasted markdown and tidied
    // transcripts carry headings; without this they had no way to move around
    // except page by page.
    val textHeadings = remember(bookText) {
        val book = bookText ?: return@remember emptyList<Triple<String, Int, Int>>()
        book.spans
            .filter { it.kind == MarkdownText.Kind.HEADING && it.end <= book.text.length }
            .map { Triple(book.text.substring(it.start, it.end).trim(), it.start, it.level) }
            .filter { it.first.isNotEmpty() }
            .sortedBy { it.second }
    }
    var progressMode by remember { mutableStateOf(ProgressIndicatorMode.PERCENT) }
    var sleepRemainingMs by remember { mutableStateOf<Long?>(null) }
    // While the Kobo-style edge gesture is dragging, this preview overrides the
    // window brightness live; the saved setting is only written on drag end.
    var previewBrightness by remember { mutableStateOf<Float?>(null) }

    val tocEntries = remember(publication) {
        publication?.let { pub ->
            pub.tableOfContents.takeIf { it.isNotEmpty() }?.let { flattenToc(it) }
                ?: pub.readingOrder.mapIndexed { index, link ->
                    TocEntry(
                        title = link.title?.takeIf { it.isNotBlank() } ?: "Chapter ${index + 1}",
                        depth = 0,
                        link = link
                    )
                }
        }
    }

    LaunchedEffect(mapMoment) {
        showMapMoment = mapMoment?.let { it.conceptCount > 0 || it.relationshipCount > 0 } == true
    }

    // Auto-hide the top controls after a short idle so reading becomes immersive.
    // Standing down while the Options menu is open is the point: a menu the
    // reader is working through must not close itself, and dismissing it starts a
    // fresh countdown rather than leaving the chrome to vanish the instant it
    // shuts.
    LaunchedEffect(controlsVisible, optionsMenuOpen.value) {
        if (!controlsVisible || optionsMenuOpen.value) return@LaunchedEffect
        delay(5_000)
        controlsVisible = false
    }

    // Kobo-style sleep timer: count down, then gracefully leave the book.
    LaunchedEffect(sleepDeadline) {
        sleepRemainingMs = null
        val deadline = sleepDeadline ?: return@LaunchedEffect
        while (true) {
            val remaining = deadline - SystemClock.elapsedRealtime()
            if (remaining <= 0) {
                onBack()
                break
            }
            sleepRemainingMs = remaining
            delay(1_000)
        }
    }

    // Keep the screen on while the reader is in the foreground.
    val rootView = LocalView.current
    DisposableEffect(rootView) {
        val previous = rootView.keepScreenOn
        rootView.keepScreenOn = true
        onDispose { rootView.keepScreenOn = previous }
    }

    // Apply the reader's brightness only to this window, then restore the user's
    // device setting as soon as they leave the book. The edge-drag gesture feeds a
    // transient preview value so dragging dims the screen in real time before the
    // setting is saved.
    val window = (context as? Activity)?.window

    // Reading takes the whole screen, and keeps it while the controls are
    // showing too. The app's own layout is padded by the system bars, so
    // bringing them back with the controls made the whole reader smaller and
    // every line on the page moved; a swipe from the edge still shows them,
    // over the page and not beside it. Re-applied whenever the controls toggle
    // in case a dialog or another app brought the bars back.
    DisposableEffect(window, controlsVisible) {
        if (window != null) {
            val bars = WindowInsetsControllerCompat(window, window.decorView)
            bars.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            bars.hide(WindowInsetsCompat.Type.systemBars())
        }
        onDispose { }
    }
    DisposableEffect(window) {
        onDispose {
            if (window != null) {
                WindowInsetsControllerCompat(window, window.decorView).show(WindowInsetsCompat.Type.systemBars())
            }
        }
    }
    DisposableEffect(window, settings.brightness, previewBrightness) {
        if (window == null) {
            onDispose { }
        } else {
            val previousBrightness = window.attributes.screenBrightness
            val attributes = window.attributes
            attributes.screenBrightness = previewBrightness
                ?: settings.brightness
                ?: WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_NONE
            window.attributes = attributes
            onDispose {
                val restored = window.attributes
                restored.screenBrightness = previousBrightness
                window.attributes = restored
            }
        }
    }

    // Run the reading timer while the reader is in the foreground.
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> {
                    // Coming back from another app can bring the system bars
                    // back with it.
                    window?.let {
                        WindowInsetsControllerCompat(it, it.decorView).hide(WindowInsetsCompat.Type.systemBars())
                    }
                    vm.startReading()
                }
                Lifecycle.Event.ON_PAUSE -> vm.stopReading()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            vm.stopReading()
        }
    }

    // The reading surface always owns the full viewport. Controls float above it,
    // so showing or hiding them never changes pagination or scroll geometry.
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.background)
    ) {
        // The page sits between a thin header (the clock) and a one-line
        // footer, and nothing floats over it: what is laid out is what is seen.
        Box(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Top))
                .padding(top = ReaderHeaderHeight, bottom = ReaderFooterHeight)
        ) {
        when {
            book == null -> CenteredMessage(
                icon = { Icon(Icons.Outlined.MenuBook, null, tint = palette.text, modifier = Modifier.size(48.dp)) },
                title = "No book to read yet.",
                subtitle = "Download a book from Discover first.",
                color = palette.text
            )

            publication != null -> ReadiumNavigatorHost(
                publication = publication!!,
                initialLocatorReady = initialLocatorReady,
                initialLocatorJson = initialLocatorJson,
                settings = settings,
                onPageAnchor = vm::onPageAnchor,
                onLocatorChanged = { locator ->
                    currentLocator = locator
                    vm.onLocatorChanged(locator)
                    publication?.let { pub ->
                        currentChapterHref = locator.href.toString()
                        val idx = pub.readingOrder.indexOfFirstWithHref(locator.href)
                        val previousIdx = currentChapterIndex
                        currentChapterIndex = idx
                        val size = pub.readingOrder.size
                        if (idx != null && size > 0) {
                            chapterLabel = "${idx + 1} of $size"
                        }
                        // Moving into a later chapter than any seen this
                        // sitting means the previous one is done — offer to
                        // explain it while it's still fresh. previousIdx == null
                        // on the very first locator (nothing read yet to
                        // explain), so that case is excluded by construction.
                        if (idx != null && previousIdx != null && idx > previousIdx &&
                            previousIdx > lastPromptedChapterIndex
                        ) {
                            lastPromptedChapterIndex = previousIdx
                            reviewPromptChapterIndex = previousIdx
                            showChapterReviewPrompt = true
                        }
                    }
                },
                onTapZone = { controlsVisible = !controlsVisible },
                onNavigatorChanged = {
                    navigator = it
                    // A rebuilt reading surface finds its place again; nothing
                    // it reports on the way is saved.
                    if (it != null) vm.beginEpubRestore()
                },
                volumeKeysTurnPages = settings.volumeKeysTurnPages,
                onRestoreComplete = {
                    vm.markEpubRestoreComplete()
                },
                onExplainSelection = vm::explainSelection,
                onSimplifySelection = vm::simplifySelection,
                onSaveHighlight = vm::saveEpubHighlight,
                onCaptureSelection = { locatorJson, text ->
                    vm.captureLumenCard(selectionLocatorJson = locatorJson, selectedText = text)
                }
            )

            // A book no layout engine owns is text this app lays out itself:
            // an imported .txt, a YouTube transcript, or a PDF imported before
            // PDFs were converted on import (see PdfToEpub). A PDF imported
            // since is an EPUB by the time it reaches here, and Readium reads it
            // — figures and all — through the branch above.
            // Rebuilt from nothing when the text itself is replaced, so pages laid
            // out for the old text are never drawn against the new one.
            book?.isReflowedText == true && textContent != null -> androidx.compose.runtime.key(bookText?.version ?: 0) { TextReaderHost(
                content = textContent!!,
                styleSpans = bookText?.spans.orEmpty(),
                initialFraction = initialTextFraction,
                initialOffset = initialTextOffset,
                settings = settings,
                palette = palette,
                concepts = conceptMap.concepts,
                conceptLevel = settings.conceptHints,
                activeConceptId = activeConceptId,
                goRequest = txtGoRequest,
                goOffsetRequest = txtOffsetRequest,
                highlights = highlights,
                sentenceGrab = sentenceGrab,
                onGrabSentence = vm::grabSentenceAt,
                onExtendGrabForward = vm::extendSentenceGrab,
                onExtendGrabBackward = vm::extendSentenceGrabBack,
                onClearGrab = vm::clearSentenceGrab,
                chunkStartFraction = activePagemark?.startFraction,
                chunkEndFraction = activePagemark?.endFraction ?: 0f,
                onPageChanged = { page, pageCount, pageStartOffset, pageEndOffset, userInitiated ->
                    textPageLabel = "Page ${page + 1} of $pageCount"
                    vm.onTextPageChanged(page, pageCount, userInitiated, pageStartOffset, pageEndOffset)
                },
                onRestoreComplete = vm::markTxtRestoreComplete,
                onToggleChrome = { controlsVisible = !controlsVisible }
            ) }

            else -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                if (readerError != null) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(24.dp)
                    ) {
                        Text(readerError ?: "", color = MaterialTheme.colorScheme.error, textAlign = TextAlign.Center)
                        Spacer(Modifier.height(8.dp))
                        TextButton(onClick = { vm.retry() }) { Text("Retry") }
                    }
                } else {
                    CircularProgressIndicator()
                }
            }
        }
        }

        // The time, where the status bar would be; the controls' own bar
        // covers this strip while they are showing.
        if (!controlsVisible && settings.bookLayout) {
            // A running head, as in a printed book: the title, small and spaced.
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Top))
                    .height(ReaderHeaderHeight)
                    .padding(horizontal = settings.marginDp.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    (book?.title ?: "").uppercase(),
                    color = palette.secondary,
                    style = MaterialTheme.typography.labelSmall.copy(letterSpacing = 2.sp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        } else if (!controlsVisible) {
            val today by vm.gate.collectAsStateWithLifecycle()
            val showCountdown by vm.showCountdown.collectAsStateWithLifecycle()
            val chapterMinutesLeft by vm.chapterMinutesLeft.collectAsStateWithLifecycle()
            ReaderClock(
                color = palette.secondary,
                today = ReadingToday.label(
                    readSeconds = today.readToday,
                    targetSeconds = today.target,
                    lockOn = today.enabled,
                    notCounting = ReadingToday.notCounting(
                        idle = !guardState.crediting && !guardState.tooFast,
                        tooFast = guardState.tooFast,
                    ),
                    showCountdown = showCountdown,
                    chapterMinutesLeft = chapterMinutesLeft,
                ),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .windowInsetsPadding(WindowInsets.displayCutout.only(WindowInsetsSides.Top))
                    .height(ReaderHeaderHeight)
                    .padding(horizontal = settings.marginDp.dp),
            )
        }

        if (publication != null) {
            EpubConceptDecorationLayer(
                navigator = navigator,
                concepts = conceptMap.concepts,
                chapterIndex = currentChapterIndex,
                currentLocator = currentLocator,
                level = settings.conceptHints,
                onConceptActivated = { activeConceptId = it }
            )
            EpubHighlightDecorationLayer(
                navigator = navigator,
                highlights = highlights,
                currentLocator = currentLocator
            )
        }

        // Kobo-style left-edge gesture: drag vertically to dim or brighten the
        // book without opening any menu. Lives under the chrome so the back button
        // and bars always stay responsive.
        if (book != null && (publication != null || textContent != null)) {
            BrightnessSwipeOverlay(
                modifier = Modifier
                    .align(Alignment.CenterStart)
                    .fillMaxHeight()
                    .width(44.dp),
                currentBrightness = settings.brightness,
                onDrag = { previewBrightness = it },
                onDragEnd = {
                    previewBrightness = null
                    if (savedSettings.roomLight && roomLook != null) {
                        // Following the room: a drag moves the curve, so the
                        // page stays brighter or darker than the room suggests.
                        val nudge = (savedSettings.roomNudge + (it - roomLook.brightness) * 2f).coerceIn(-1f, 1f)
                        vm.applyReaderSettings(savedSettings.copy(roomNudge = nudge))
                    } else {
                        vm.setReaderBrightness(it)
                    }
                },
                onToggleChrome = { controlsVisible = !controlsVisible }
            )
        }

        AnimatedVisibility(
            visible = controlsVisible,
            modifier = Modifier.align(Alignment.TopCenter),
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            ReaderTopBar(
                title = book?.title ?: "Reading",
                hasChapters = tocEntries != null || textHeadings.isNotEmpty(),
                hasGoTo = book?.isReflowedText == true && textContent != null,
                balanceSeconds = balanceSeconds,
                bookmarkPresent = bookmarkPresent,
                checkpointPresent = checkpointPresent,
                sleepRemainingSeconds = sleepRemainingMs?.let { (it / 1000).toInt().coerceAtLeast(0) },
                palette = palette,
                onBack = closeBook,
                onToc = { showToc = true },
                onGoTo = { showGoTo = true },
                onSearchBook = {
                    vm.refreshSearchState()
                    showBookSearch = true
                },
                onSeePrompts = { showPromptList = true },
                promptsPending = promptState.pending.size,
                onStats = { showStats = true },
                onSleepTimer = { showSleepTimer = true },
                onBookmark = vm::toggleBookmark,
                onSettings = { showSettings = true },
                onCopyTranscript = if (textContent != null) {
                    {
                        val clipboard = context.getSystemService(ClipboardManager::class.java)
                        clipboard?.setPrimaryClip(ClipData.newPlainText(book?.title ?: "Transcript", textContent!!))
                    }
                } else null,
                onShareTranscript = if (textContent != null) {
                    {
                        context.startActivity(Intent.createChooser(Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, book?.title ?: "Transcript")
                            putExtra(Intent.EXTRA_TEXT, textContent.orEmpty())
                        }, "Share transcript"))
                    }
                } else null,
                onSetCheckpoint = vm::setLearningCheckpoint,
                onMakeCards = openMakeCards,
                onTalkItThrough = openTalk,
                // This is an explicit reader action, so it must work mid-chapter;
                // the chapter-completion prompt is reserved for automatic reminders.
                onExplainBack = {
                    val chIdx = currentChapterIndex ?: book?.currentChapterIndex
                    if (chIdx != null) {
                        val chTitle = chapterLabel ?: "Chapter ${chIdx + 1}"
                        onExplainBack(
                            bookId,
                            chIdx,
                            chTitle,
                            book?.title ?: "Book",
                            currentLocator?.toJSON()?.toString(),
                            vm.currentLearningPosition().second
                        )
                    }
                },
                isTextBook = book?.isReflowedText == true && textContent != null,
                onEnhance = vm::enhanceWithAI,
                lumenCapturing = lumenCapturing,
                onCaptureLumen = vm::captureLumenCard,
                onOpenLumen = { onOpenLumenCards(bookId) },
                activePagemark = activePagemark,
                onStartPagemark = vm::startChunkHere,
                onClosePagemark = { showCloseChunk = true },
                onSuspendPagemark = vm::suspendChunkHere,
                onOpenPagemarks = { onOpenPagemarks() },
                pendingHighlightStart = pendingHighlightStart != null,
                onStartHighlight = vm::startHighlightHere,
                onEndHighlight = vm::endHighlightHere,
                onClearHighlight = vm::clearPendingHighlight,
                optionsMenuOpen = optionsMenuOpen,
                onOpenHighlights = { onOpenHighlights(bookId) }
            )
        }

        // THE FOOT OF THE PAGE, WHICH IS WHERE A QUESTION BELONGS
        //
        // The prompt used to be emitted after the reading surface closed, with
        // no layout parent and no alignment, so it landed at the TOP of the
        // screen — a lid over the text rather than a footer under it. Reported
        // from the device, and rightly: a question about the paragraph you
        // just read, floating above a paragraph you have not read yet, reads
        // as a question about the wrong thing.
        //
        // Quantum Country never has this problem because its prompts are
        // blocks in the document, always below the section they test. This is
        // the closest a paginated reader gets without owning pagination: the
        // question sits under the page, after the text, in the reading order a
        // person expects.
        //
        // One column, so the status line, the question and the bottom bar
        // stack in that order instead of covering one another — and so the
        // question rises above the bar when the controls are showing rather
        // than hiding behind it.
        Column(
            modifier = Modifier.align(Alignment.BottomCenter),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            // A grabbed sentence's controls, sitting in the same bottom stack as
            // the status line and the bottom bar so they cannot cover each
            // other. The page keeps the two arrows; the verbs live here, where
            // a thumb already is.
            if (sentenceGrab != null) {
                SentenceGrabBar(
                    canUndo = sentenceGrab?.previous != null,
                    palette = palette,
                    onSave = vm::saveSentenceGrab,
                    onParagraph = vm::grabWholeParagraph,
                    onUndo = vm::undoSentenceGrabStep,
                    onCancel = vm::clearSentenceGrab,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
            // Clear of the gesture bar when the chrome is hidden. With the
            // chrome showing, the bar below already occupies that space, so
            // padding here as well would float the question needlessly high.
            // The card carries buttons; one sitting under the navigation bar
            // is one the reader cannot answer.
            Column(
                modifier = if (controlsVisible) Modifier else Modifier.navigationBarsPadding(),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // A question about the paragraph just read. Never a dialog: it has
                // to be ignorable, because the one thing this must not become is a
                // toll booth on the page turn.
                promptState.surfaced?.let { card ->
                    ChapterPromptCard(
                        card = card,
                        stillAhead = promptState.stillAhead,
                        onGrade = { rating -> vm.gradePrompt(card.id, rating) },
                        onSkip = { vm.skipPrompt(card.id) },
                    )
                }

                ReviewPermissionRequest(
                    ask = vm.askReminderPermission.collectAsStateWithLifecycle().value,
                    onAnswered = vm::reminderPermissionAnswered,
                )
            }

            AnimatedVisibility(
                visible = controlsVisible,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                Column(horizontalAlignment = Alignment.End) {
                    activePagemark?.let { chunk ->
                        ChunkBanner(
                            title = chunk.title,
                            span = activeChunkSpan ?: "",
                            reRead = PagemarkSession.isReRead(chunk),
                            palette = palette,
                            onKeep = { showChunkCard = true },
                            onFinish = { showCloseChunk = true }
                        )
                    }
                }
            }
            // One quiet line, always there: how much is left and how far in.
            // Session and counted time are in Reading stats, in the menu; the
            // guard speaks here only when it has stopped counting.
            ReaderBottomBar(
                palette = palette,
                progress = progress,
                guardState = guardState,
                timeLeft = ReadingTimeLeft.label(bookWords, progress),
                placeLabel = chapterLabel?.let { "Chapter $it" } ?: textPageLabel,
                showPlace = progressMode == ProgressIndicatorMode.TIME_LEFT,
                horizontalPadding = settings.marginDp.dp,
                onToggle = {
                    progressMode = if (progressMode == ProgressIndicatorMode.PERCENT) {
                        ProgressIndicatorMode.TIME_LEFT
                    } else {
                        ProgressIndicatorMode.PERCENT
                    }
                }
            )
        }

        if (guardState.showIdleGate) {
            IdleGate(onContinue = { vm.resumeAfterIdle() })
        }

        if (resumeNotice != null) {
            ResumeNotice(text = resumeNotice!!)
        }


        // Until now the only sign a capture was running was the spinner on the
        // menu item that started it — and starting it closes the menu, so the
        // reader tapped and then watched an unchanged page for the better part
        // of ten seconds with nothing to say the app had heard them. The
        // dialog owns this once it opens, so the notice steps aside for it.
        if (lumenCapturing && lumenDraft == null) {
            CapturingNotice()
        }

        if (showMapMoment) {
            mapMoment?.let { moment ->
                MapMomentPrompt(
                    moment = moment,
                    onExplore = {
                        showMapMoment = false
                        onOpenConcepts(moment.bookId)
                    },
                    onDismiss = { showMapMoment = false }
                )
            }
        }

    

        // The end of the book: what readers of this genre rate highly. Once
        // per book, and it waits its turn behind the card suggestion.
        val nextBooks by vm.nextBooks.collectAsStateWithLifecycle()
        var aboutPick by remember { mutableStateOf<com.pagetime.app.data.recommend.ReaderPicks.Pick?>(null) }
        aboutPick?.let { pick ->
            com.pagetime.app.ui.screens.discover.PickDetailSheet(
                pick = pick,
                onFind = null,
                onDismiss = { aboutPick = null },
            )
        }
        // The end of anything: ask the reader's AI what to read next. It comes
        // before the catalogue picks below, which wait until it is dealt with.
        val keepReading by vm.keepReading.collectAsStateWithLifecycle()
        var keepReadingOpen by remember { mutableStateOf(false) }
        if (keepReadingOpen) {
            keepReading?.let { offer ->
                com.pagetime.app.ui.screens.keepreading.KeepReadingSheet(
                    finished = offer.finished,
                    onDismiss = { keepReadingOpen = false; vm.dismissKeepReading() },
                )
            }
        }
        AnimatedVisibility(
            visible = keepReading != null && !keepReadingOpen && cardOffer == null && !showMakeCards,
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = ReaderFooterHeight),
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            keepReading?.let { offer ->
                com.pagetime.app.ui.screens.keepreading.KeepReadingCard(
                    title = offer.finished.title,
                    onChoose = { keepReadingOpen = true },
                    onDismiss = vm::dismissKeepReading,
                )
            }
        }
        AnimatedVisibility(
            visible = nextBooks != null && keepReading == null && cardOffer == null && !showMakeCards,
            modifier = Modifier.align(Alignment.BottomCenter),
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            nextBooks?.let { next ->
                NextBooksCard(
                    next = next,
                    onAbout = { aboutPick = it },
                    onSeeMore = {
                        com.pagetime.app.data.recommend.ReaderPicks.Handoff.ask(next.genre)
                        vm.dismissNextBooks()
                        onSeeMorePicks()
                    },
                    onDismiss = vm::dismissNextBooks,
                )
            }
        }

        // A finished chapter, offered once, quietly. "Not now" leaves it on the
        // Talks list in Recall. See TalkQueue for when it appears.
        val talkOffer by vm.talkOffer.collectAsStateWithLifecycle()
        AnimatedVisibility(
            visible = talkOffer != null && cardOffer == null && !showMakeCards && !showTalk && keepReading == null,
            modifier = Modifier.align(Alignment.BottomCenter),
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            talkOffer?.let { offer ->
                TalkOfferCard(
                    offer = offer.waiting,
                    onStart = {
                        vm.acceptTalkOffer()
                        book?.let { b ->
                            talkVm.openFor(b, offer.waiting)
                            showTalk = true
                        }
                    },
                    onNotNow = vm::dismissTalkOffer,
                )
            }
        }

        // The suggestion to make cards: a bar the reader can read past, never a
        // dialog. See CardNudge for when it appears.
        AnimatedVisibility(
            visible = cardOffer != null && !showMakeCards,
            modifier = Modifier.align(Alignment.BottomCenter),
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            cardOffer?.let { offer ->
                CardOfferBar(
                    offer = offer,
                    onMakeCards = {
                        vm.cardOfferLater()
                        openMakeCards()
                    },
                    onLater = vm::cardOfferLater,
                )
            }
        }

        // Last child of the reading surface, so it covers the page and the
        // floating controls alike — the whole window warms and dims together
        // rather than the text sitting in a bright frame.
        //
        // Sheets and dialogs are separate windows and stay untouched, which is
        // what keeps the sliders that control this readable while they are
        // being dragged.
        PaperVeil(settings)
    }

    conceptMap.concepts.firstOrNull { it.id == activeConceptId }?.let { concept ->
        EpubConceptSheet(
            concept = concept,
            relationships = conceptMap.relationships,
            concepts = conceptMap.concepts,
            onOpenMap = {
                activeConceptId = null
                onOpenConcepts(bookId)
            },
            onDismiss = { activeConceptId = null }
        )
    }

    if (showChapterReviewPrompt) {
        val promptChapterIndex = reviewPromptChapterIndex
        ChapterReviewPrompt(
            chapterLabel = promptChapterIndex?.let { "Chapter ${it + 1}" } ?: "the chapter you just finished",
            onExplain = {
                showChapterReviewPrompt = false
                // The chapter just finished, not the one the reader has since
                // moved into — reviewPromptChapterIndex was captured at the
                // exact moment of that crossing for this reason. No locator is
                // passed: it belongs to the new chapter now, and a null one
                // makes extractLearningContext take the whole finished chapter
                // (from the checkpoint, if any) instead of a mismatched window.
                if (promptChapterIndex != null) {
                    val chTitle = "Chapter ${promptChapterIndex + 1}"
                    val bTitle = book?.title ?: "Book"
                    onExplainBack(
                        bookId,
                        promptChapterIndex,
                        chTitle,
                        bTitle,
                        null,
                        null
                    )
                }
            },
            onDismiss = { showChapterReviewPrompt = false }
        )
    }

    if (showCardOfferOnExit) {
        val offer = cardOfferOwed
        if (offer == null) {
            showCardOfferOnExit = false
        } else {
            AlertDialog(
                onDismissRequest = { showCardOfferOnExit = false },
                title = { Text("Make cards before you go?") },
                text = {
                    Text(
                        "You have read ${"%,d".format(java.util.Locale.US, offer.words)} words since your last cards. " +
                            "That is worth about ${offer.cards} ${if (offer.cards == 1) "card" else "cards"}."
                    )
                },
                confirmButton = {
                    TextButton(onClick = {
                        showCardOfferOnExit = false
                        vm.cardOfferLater()
                        openMakeCards()
                    }) { Text("Make cards") }
                },
                dismissButton = {
                    TextButton(onClick = {
                        showCardOfferOnExit = false
                        vm.cardOfferLater()
                        onBack()
                    }) { Text("Not now") }
                },
            )
        }
    }

    if (showTalk) {
        TalkSheet(vm = talkVm, onDismiss = { showTalk = false })
    }

    if (showMakeCards) {
        MakeCardsSheet(
            vm = cardsVm,
            onDismiss = { showMakeCards = false },
            onOpenReview = onOpenReview,
        )
    }

    if (showPromptList) {
        ChapterPromptListSheet(
            prompts = promptState.pending,
            progression = promptState.progression,
            onDismiss = { showPromptList = false },
        )
    }

    if (showSettings) {
        ReaderAppearanceSheet(
            // The saved values, not the room's: saving from the sheet must not
            // turn what the sensor set into the manual settings.
            settings = savedSettings,
            onApply = vm::applyReaderSettings,
            onDismiss = { showSettings = false },
            roomLook = roomLook,
            roomLogLux = roomLogLux,
        )
    }

    pendingAsk?.let { ask ->
        com.pagetime.app.ui.components.AskYourAiDialog(
            title = ask.heading,
            prompt = ask.prompt,
            error = askError,
            onReply = vm::submitAskReply,
            onDismiss = vm::dismissAsk,
        )
    }

    if (answer != null || answerError != null) {
        AnswerSheet(
            heading = answer?.heading.orEmpty(),
            answer = answer,
            error = answerError,
            onDismiss = vm::dismissAnswer
        )
    }

    pendingFormat?.let { pending ->
        com.pagetime.app.ui.components.AskYourAiDialog(
            title = "Tidy the text with your AI",
            prompt = pending.prompt,
            error = formatError,
            onReply = vm::submitFormatReply,
            onDismiss = vm::dismissFormat,
        )
    }

    val pendingDraftAsk by vm.pendingDraftAsk.collectAsStateWithLifecycle()
    val draftAskError by vm.draftAskError.collectAsStateWithLifecycle()
    pendingDraftAsk?.let { ask ->
        com.pagetime.app.ui.components.AskYourAiDialog(
            title = ask.heading,
            prompt = ask.prompt,
            error = draftAskError,
            onReply = vm::submitLumenDraftReply,
            onDismiss = vm::dismissLumenDraftAsk,
        )
    }

    lumenDraft?.let { draft ->
        LumenDraftDialog(
            draft = draft,
            suggestions = lumenFileSuggestions,
            boxCards = vm.lumenBoxCards.collectAsStateWithLifecycle().value,
            onAskYourAi = vm::askAiForLumenDraft,
            onSave = { front, back, afterIndex -> vm.saveLumenCard(front, back, afterIndex) },
            onDismiss = vm::dismissLumenDraft
        )
    }

    if (showToc && tocEntries == null && textHeadings.isNotEmpty()) {
        TextHeadingsSheet(
            headings = textHeadings,
            onSelect = { offset ->
                txtOffsetRequest = offset to SystemClock.elapsedRealtime()
                showToc = false
            },
            onDismiss = { showToc = false }
        )
    }

    if (showToc && tocEntries != null) {
        TocSheet(
            entries = tocEntries,
            currentHref = currentChapterHref,
            onSelect = { entry ->
                navigator?.go(entry.link)
                showToc = false
            },
            onDismiss = { showToc = false }
        )
    }

    if (showSleepTimer) {
        SleepTimerSheet(
            currentRemainingSeconds = sleepRemainingMs?.let { (it / 1000).toInt() },
            onPick = { minutes ->
                sleepDeadline = if (minutes == null) {
                    null
                } else {
                    SystemClock.elapsedRealtime() + minutes * 60_000L
                }
                showSleepTimer = false
            },
            onDismiss = { showSleepTimer = false }
        )
    }

    if (showStats) {
        ReadingStatsSheet(
            bookTitle = book?.title ?: "Book",
            sessionSeconds = sessionSeconds,
            creditedSeconds = creditedSeconds,
            progress = progress,
            balanceSeconds = balanceSeconds,
            onDismiss = { showStats = false }
        )
    }

    if (showChunkCard) {
        // The extract step, one tap from the chunk bar. What the reader writes
        // here goes on the same FSRS calendar as the chapter questions, so the
        // chunk can be retired without losing what was in it.
        CardCreationSheet(
            bookTitle = book?.title ?: "Book",
            chapterLabel = chapterLabel,
            title = "Keep a question from this chunk",
            context = activePagemark?.let { chunk ->
                "${chunk.title} \u00b7 ${activeChunkSpan.orEmpty()}"
            },
            onSave = { prompt, answer, explanation ->
                showChunkCard = false
                vm.saveChunkCard(prompt, answer, explanation)
            },
            onDismiss = { showChunkCard = false }
        )
    }

    if (showCloseChunk) {
        val retiring = activePagemark?.let { PagemarkSession.isReRead(it) } == true
        // Closing a chunk is a review, not a checkout: the rating decides when
        // the chunk comes back. Only the three the reading chair offers — see
        // FirstReview for why Easy is not on the table seconds after reading.
        AlertDialog(
            onDismissRequest = { showCloseChunk = false },
            title = { Text("Finish chunk") },
            text = {
                Text(
                    if (retiring) {
                        "How did reading this go? That decides when the passage comes back " +
                            "for re-reading, and the next chunk starts where you are now. " +
                            "If there is nothing left in this one worth keeping, retire it " +
                            "instead and it stops coming back."
                    } else {
                        "How did reading this go? That decides when the passage comes back " +
                            "for re-reading. The next chunk starts where you are now."
                    }
                )
            },
            confirmButton = {
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(onClick = { showCloseChunk = false; vm.finishChunkHere(1) }) {
                            Text("Again")
                        }
                        TextButton(onClick = { showCloseChunk = false; vm.finishChunkHere(2) }) {
                            Text("Hard")
                        }
                        TextButton(onClick = { showCloseChunk = false; vm.finishChunkHere(3) }) {
                            Text("Good")
                        }
                    }
                    // Only on a re-read: retiring a chunk on the first pass would
                    // be deciding there is nothing worth keeping in a passage the
                    // reader has just met. After one pass, they know.
                    if (retiring) {
                        TextButton(
                            onClick = {
                                showCloseChunk = false
                                vm.harvestChunkHere()
                            }
                        ) {
                            Text("Nothing more to keep \u2014 retire this chunk")
                        }
                    }
                }
            }
        )
    }

    if (showGoTo && book?.isReflowedText == true && textContent != null) {
        GoToSheet(
            progress = progress,
            onSeek = { fraction ->
                txtGoRequest = fraction to SystemClock.elapsedRealtime()
                showGoTo = false
            },
            onDismiss = { showGoTo = false }
        )
    }

    if (showBookSearch) {
        BookSearchSheet(
            state = bookSearch,
            chapterTitle = { index ->
                // Matched by href, not by position: the flattened table of
                // contents nests, so its Nth entry is not the Nth chapter of
                // the reading order, and labelling a result with the wrong
                // chapter is worse than labelling it with none.
                val href = publication?.readingOrder?.getOrNull(index)?.href?.toString()
                val fromToc = href?.let { target ->
                    tocEntries?.firstOrNull {
                        it.link.href.toString().substringBefore('#') == target.substringBefore('#')
                    }?.title
                }
                fromToc
                    ?: publication?.readingOrder?.getOrNull(index)?.title?.takeIf { it.isNotBlank() }
                    ?: book?.takeIf { !it.isReadiumBook }?.title
                    ?: "Chapter ${index + 1}"
            },
            onQueryChanged = vm::onSearchQueryChanged,
            onSearch = vm::searchBook,
            onIndex = vm::startIndexing,
            onStopIndexing = vm::stopIndexing,
            onDeleteIndex = vm::deleteIndex,
            onOpen = { hit ->
                // A hit's chapterIndex is an index into the reading order,
                // which is the same coordinate capture already uses to fetch
                // chapter text. Its offset becomes a fraction of the chapter,
                // because that is what both readers can be told to go to.
                if (book?.isReflowedText == true) {
                    txtGoRequest = hit.progression to SystemClock.elapsedRealtime()
                } else {
                    val link = publication?.readingOrder?.getOrNull(hit.chapterIndex)
                    val locator = link?.let { publication?.locatorFromLink(it) }
                    if (locator != null) {
                        navigator?.go(
                            locator.copy(
                                locations = locator.locations.copy(
                                    progression = hit.progression.toDouble()
                                )
                            )
                        )
                    }
                }
                showBookSearch = false
            },
            onDismiss = { showBookSearch = false },
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun TextReaderHost(
    content: String,
    /** Headings, bold and italic from pasted markdown, as whole-book offsets. */
    styleSpans: List<com.pagetime.app.data.library.MarkdownText.StyleSpan> = emptyList(),
    initialFraction: Float,
    initialOffset: Int,
    settings: ReaderSettings,
    palette: ReaderPalette,
    concepts: List<com.pagetime.app.data.local.ConceptEntity>,
    conceptLevel: String,
    activeConceptId: String?,
    goRequest: Pair<Float, Long>?,
    /** Jump to the page holding this character offset (offset, request time). */
    goOffsetRequest: Pair<Int, Long>? = null,
    highlights: List<TextHighlightEntity>,
    /** The sentence being grabbed, in whole-book offsets, or null. */
    sentenceGrab: SentenceGrab?,
    /** Called with a whole-book offset when a sentence is long-pressed. */
    onGrabSentence: (Int) -> Unit,
    onExtendGrabForward: () -> Unit,
    onExtendGrabBackward: () -> Unit,
    onClearGrab: () -> Unit,
    /** Where the chunk the reader is inside begins; null when there is none. */
    chunkStartFraction: Float?,
    /** Where it currently ends. 0 for a chunk that has never been finished. */
    chunkEndFraction: Float,
    onPageChanged: (page: Int, pageCount: Int, pageStartOffset: Int, pageEndOffset: Int, userInitiated: Boolean) -> Unit,
    onRestoreComplete: () -> Unit,
    onToggleChrome: () -> Unit
) {
    // Pages are laid out from the device's REAL screen size and the reader's
    // exact typography: a page is whatever measured text actually fits the
    // visible area on this phone. Nothing is counted or guessed, so changing
    // the font, the device, or the system text scale re-flows the full text
    // with nothing clipped and no missing pages.
    val density = LocalDensity.current
    // The size of the area the pages are actually drawn in, reported by the
    // layout itself. It used to be worked out from the screen's size minus a
    // fixed amount, which is only right if nothing else (a status bar, a
    // display cutout) takes any of that space — and every pixel it got wrong
    // was a pixel of text clipped off the bottom of every page.
    var area by remember { mutableStateOf<IntSize?>(null) }
    val textMeasurer = rememberTextMeasurer()
    val baseStyle = MaterialTheme.typography.bodyLarge
    // Where the text actually starts inside the page box, in pixels. The tap
    // handler is attached outside the padding, so this is what turns a tap
    // into a character offset in the words themselves.
    val pagePadding = with(density) {
        Offset(settings.marginDp.dp.toPx(), PageVerticalPadding.toPx())
    }

    var pagesState by remember { mutableStateOf<List<TextPage>?>(null) }
    var layoutProgress by remember { mutableStateOf(0f) }
    // True while a book already on screen is being laid out again (rotation, a
    // new font size). The old pages are still drawn, at a size they were not
    // made for, so they are covered until the new ones are ready.
    var relayout by remember { mutableStateOf(false) }

    LaunchedEffect(
        content,
        settings.fontSizeSp,
        settings.lineHeight,
        settings.fontFamily,
        settings.textWeight,
        settings.marginDp,
        settings.alignment,
        area,
        styleSpans,
        density
    ) {
        // Nothing to lay out until the layout has said how big the page is.
        val size = area ?: return@LaunchedEffect
        val widthPx = with(density) {
            (size.width - (settings.marginDp.dp * 2).roundToPx()).coerceAtLeast(48.dp.roundToPx())
        }
        // A few pixels short of the true height on purpose: the measurement and
        // the drawing are the same arithmetic, but rounding a fractional line
        // height either way must never be the difference between the last line
        // being shown and not.
        val heightPx = with(density) {
            (size.height - (PageVerticalPadding * 2).roundToPx() - PAGE_FIT_MARGIN.roundToPx())
                .coerceAtLeast(96.dp.roundToPx())
        }
        // The SAME style the page is drawn with. Measuring with anything else
        // decides page boundaries for a layout that never happens.
        val renderStyle = readerTextStyle(baseStyle, settings)
        // Cap the binary-search measurement window to a generous multiple of
        // what a page can hold. Without it the search measures the ENTIRE
        // remaining book per page — O(book²) layout work that froze the UI for
        // seconds on long transcripts. 3× a page's capacity keeps pages just
        // as full while making layout linear in book size.
        val windowChars = with(density) {
            val avgCharPx = textMeasurer.measure(
                text = "mmmmmmmmmm",
                style = renderStyle,
                constraints = Constraints(maxWidth = widthPx)
            ).size.width / 10f
            val charsPerLine = (widthPx / avgCharPx).toInt().coerceAtLeast(8)
            val linesPerPage = (heightPx / (settings.fontSizeSp * settings.lineHeight * density.fontScale).dp
                .roundToPx()).coerceAtLeast(1)
            (charsPerLine * linesPerPage * 3).coerceIn(2_000, 200_000)
        }
        layoutProgress = 0f
        relayout = pagesState != null
        pagesState = runCatching {
            TextPageLayout.paginateMeasuredAt(
                content = content,
                maxHeightPx = heightPx,
                // Measured with the formatting the page will be drawn with.
                // Bold and italic change how wide the words are, so measuring
                // the plain text and drawing the styled text gives pages that
                // do not fit the screen they were laid out for.
                measureHeightPx = { snippet, startOffset ->
                    val styled = if (styleSpans.isEmpty()) {
                        AnnotatedString(snippet)
                    } else {
                        AnnotatedString(
                            text = snippet,
                            spanStyles = formattingLayer(
                                snippet,
                                MarkdownText.pageSpans(styleSpans, startOffset, startOffset + snippet.length),
                                headingScaleFor(settings.lineHeight),
                            ),
                        )
                    }
                    textMeasurer.measure(
                        text = styled,
                        style = renderStyle,
                        constraints = Constraints(maxWidth = widthPx)
                    ).size.height
                },
                maxWindowChars = windowChars
            ) {
                layoutProgress = it
                // Stay responsive: hand control back to the UI between pages.
                yield()
            }
        }.getOrElse {
            // Measurement should never fail; fall back to the heuristic layout
            // so the reader always shows the full book rather than nothing.
            TextPageLayout.paginate(content, TextPageLayout.targetCharsFor(settings))
        }
        relayout = false
    }

    val pages = pagesState
    if (pages == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .onSizeChanged { if (it != area) area = it }
                .background(palette.background),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator(color = palette.text)
                if (layoutProgress > 0f && layoutProgress < 1f) {
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "Laying out pages… ${(layoutProgress * 100).toInt()}%",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.text
                    )
                }
            }
        }
        return
    }
    // Where in the text the reader is, as a character offset, kept across a
    // rotation. A page number means nothing once the pages are laid out again
    // at another width, and a fraction of the page count drifts a page or two
    // each way; the text offset is the same in every layout. Only the reader's
    // own turning (or a jump they asked for) moves it, so the re-layout itself
    // never pulls it back to the start of whatever page happens to hold it.
    var lastOffset by rememberSaveable { mutableIntStateOf(-1) }
    // Where the book was opened, until the reader has moved.
    val openedAt = if (initialOffset > 0) initialOffset else {
        (initialFraction.coerceIn(0f, 1f) * content.length).toInt()
    }
    val initialPage = remember(pages, openedAt) { TextPageLayout.pageForOffset(pages, openedAt) }
    val pagerState = rememberPagerState(
        initialPage = initialPage,
        pageCount = { pages.size }
    )
    // The last page told to the view model. See PageTurning: an instant turn
    // reports itself, and the pager's listener must not report it again.
    var reportedPage by remember { mutableIntStateOf(-1) }

    LaunchedEffect(pagerState, pages) {
        if (pages.isNotEmpty()) {
            val page = TextPageLayout.pageForOffset(pages, if (lastOffset >= 0) lastOffset else openedAt)
            if (pagerState.currentPage != page) pagerState.scrollToPage(page)
        }
        onPageChanged(
            pagerState.currentPage,
            pages.size,
            pages[pagerState.currentPage].startOffset,
            pages[pagerState.currentPage].endOffset,
            false
        )
        onRestoreComplete()
        reportedPage = pagerState.currentPage
        snapshotFlow { pagerState.currentPage to pagerState.isScrollInProgress }
            .collect { (page, scrolling) ->
                if (scrolling && PageTurning.shouldReport(page, reportedPage)) {
                    reportedPage = page
                    lastOffset = pages[page].startOffset
                    onPageChanged(page, pages.size, pages[page].startOffset, pages[page].endOffset, true)
                }
            }
    }

    // A step can push the grabbed sentence past the page it started on — on off
    // the bottom, back off the top — so the screen follows it. Without this the
    // arrow looks like it did nothing until the reader happens to turn a page.
    LaunchedEffect(sentenceGrab?.reveal, sentenceGrab?.start, sentenceGrab?.end) {
        val reveal = sentenceGrab?.reveal ?: return@LaunchedEffect
        val page = TextPageLayout.pageForOffset(pages, reveal)
        if (page != pagerState.currentPage) pagerState.animateScrollToPage(page)
    }

    // The volume keys, for as long as this reader is on screen.
    //
    // Registered here rather than in the screen above because only this
    // composable holds the pager; the EPUB half registers separately against
    // the Readium navigator. Unregistering on the way out is what makes the
    // Activity stop swallowing volume keys the moment the reader closes.
    val turnScope = rememberCoroutineScope()
    // An instant turn, as on e-ink: the next page replaces this one with no
    // slide. Used by taps at the page edges and by the volume keys.
    val turnInstantly: (Int) -> Unit = { target ->
        turnScope.launch {
            if (target in pages.indices && target != pagerState.currentPage) {
                pagerState.scrollToPage(target)
                if (PageTurning.shouldReport(target, reportedPage)) {
                    reportedPage = target
                    lastOffset = pages[target].startOffset
                    onPageChanged(target, pages.size, pages[target].startOffset, pages[target].endOffset, true)
                }
            }
        }
    }
    DisposableEffect(pagerState, settings.volumeKeysTurnPages, pages.size) {
        ReaderPageTurns.register(settings.volumeKeysTurnPages) { direction ->
            turnScope.launch {
                val target = when (direction) {
                    PageTurn.FORWARD -> pagerState.currentPage + 1
                    PageTurn.BACK -> pagerState.currentPage - 1
                }
                // Instant, like a tap at the edge and like an e-reader's button.
                turnInstantly(target)
            }
        }
        onDispose { ReaderPageTurns.unregister() }
    }

    // A jump to an exact place in the text, from the Chapters list. By offset,
    // not by fraction: a fraction picks a page by its number out of the page
    // count, which is only where the text is if every page holds the same
    // amount, and a heading must land on the page that actually contains it.
    LaunchedEffect(goOffsetRequest) {
        val (offset, _) = goOffsetRequest ?: return@LaunchedEffect
        if (pages.isNotEmpty()) {
            val page = TextPageLayout.pageForOffset(pages, offset)
            lastOffset = pages[page].startOffset
            pagerState.scrollToPage(page)
        }
    }

    // Kindle-style "Go to position": jump straight to the page matching a fraction.
    LaunchedEffect(goRequest) {
        val (fraction, _) = goRequest ?: return@LaunchedEffect
        if (pages.isNotEmpty()) {
            val page = TextPageLayout.pageForFraction(pages, fraction)
            lastOffset = pages[page].startOffset
            pagerState.scrollToPage(page)
        }
    }

    // The chunk the reader is inside, drawn as a bar down the page margin.
    //
    // The span is otherwise invisible: a reader could be three pages into a
    // chunk or three pages past the end of one and the screen said the same
    // thing. The bar covers exactly the pages the chunk covers — so it appears
    // where the chunk starts, and for a chunk being re-read it also stops
    // where the chunk ends. The open end of a chunk still being read is the
    // page the reader is on, because that is where they are.
    val chunkAccent = readerChunkAccent(palette)
    val readingFraction = TextPageLayout.fractionForPage(pagerState.currentPage, pages.size)
    // An unfinished chunk ends where the reader currently is: the span is only
    // closed when they say where it stops.
    val chunkSpanEnd = maxOf(chunkEndFraction, readingFraction)

    Box(Modifier.fillMaxSize()) {
    HorizontalPager(
        state = pagerState,
        modifier = Modifier
            .fillMaxSize()
            // Rotating the phone or changing the window changes the page size,
            // which re-lays-out the book from the new size.
            .onSizeChanged { if (it != area) area = it },
        userScrollEnabled = true
    ) { pageIndex ->
        val pageCount = pages.size.coerceAtLeast(1)
        val pageStartFraction = pageIndex.toFloat() / pageCount
        val pageEndFraction = (pageIndex + 1f) / pageCount
        val insideChunk = chunkStartFraction != null && PagemarkSession.coversSpan(
            startFraction = chunkStartFraction,
            endFraction = chunkSpanEnd,
            spanStartFraction = pageStartFraction,
            spanEndFraction = pageEndFraction
        )
        // The grab clipped to this page, in the page's own coordinates — the
        // same arithmetic a stored highlight uses, so a sentence that runs over
        // a page turn paints on both pages and each arrow appears on the page
        // holding its end.
        val localGrab = remember(sentenceGrab, pageIndex, pages) {
            sentenceGrab?.let {
                TextHighlightSpans.clipToPage(
                    start = it.start,
                    end = it.end,
                    pageStartOffset = pages[pageIndex].startOffset,
                    pageEndOffset = pages[pageIndex].endOffset
                )
            }
        }
        // Per page, so a long-press can be turned into a character offset.
        var textLayout by remember(pageIndex) { mutableStateOf<TextLayoutResult?>(null) }
        // The last line of defence. Pages are laid out so that every one fits;
        // if one ever does not (a font that measures differently from how it
        // draws, say) it becomes scrollable rather than losing its last lines.
        // Once set it stays set for that page: a scrolling page is given room
        // for all of its text, so it would report "fits" and flip straight back.
        var pageScrolls by remember(pageIndex, pages) { mutableStateOf(false) }
        val pageScroll = rememberScrollState()
        Box(
            modifier = Modifier
                .fillMaxSize()
                // One handler, not two. A second pointerInput on the Text would
                // take the down event before this one saw it, and the middle
                // tap that toggles the chrome would stop working everywhere the
                // words are — which is everywhere.
                //
                // Keyed on the pages as well as the grab: a gesture handler
                // keeps the values it was built with, so after a re-pagination
                // an unkeyed one keeps converting taps against the old page
                // list and selects the wrong words.
                .pointerInput(sentenceGrab != null, pageIndex, pages, pagePadding) {
                    detectTapGestures(
                        onTap = { offset ->
                            // A grab is a mode, and a tap anywhere gets out of
                            // it — including the middle of the page, where a
                            // reader's first instinct is to make it go away.
                            if (sentenceGrab != null) {
                                onClearGrab()
                            } else {
                                val zone = PageTurning.zoneFor(offset.x, size.width.toFloat())
                                if (zone == PageTurning.Zone.MENU) {
                                    onToggleChrome()
                                } else {
                                    PageTurning.target(zone, pagerState.currentPage, pages.size)?.let(turnInstantly)
                                }
                            }
                        },
                        onLongPress = { offset ->
                            val layout = textLayout ?: return@detectTapGestures
                            val inText = Offset(
                                offset.x - pagePadding.x,
                                offset.y - pagePadding.y
                            )
                            val index = layout.getOffsetForPosition(inText)
                            onGrabSentence(pages[pageIndex].startOffset + index)
                        }
                    )
                }
                // Drawn before the padding and the page background, which are
                // what puts it in the margin: an opaque page painted over it
                // afterwards would hide it, and drawing it inside the text
                // column would put it against the first letter of every line.
                // Nothing is laid out around it, so no line of text can be
                // pushed off the page by it.
                .drawBehind {
                    if (!insideChunk) return@drawBehind
                    drawRoundRect(
                        color = chunkAccent,
                        topLeft = Offset(
                            settings.marginDp.dp.toPx() - 10.dp.toPx(),
                            28.dp.toPx()
                        ),
                        size = Size(
                            3.dp.toPx(),
                            (size.height - 56.dp.toPx()).coerceAtLeast(24.dp.toPx())
                        ),
                        cornerRadius = CornerRadius(1.5.dp.toPx())
                    )
                }
                .padding(horizontal = settings.marginDp.dp, vertical = PageVerticalPadding)
                .background(palette.background)
        ) {
            val annotatedText = rememberAnnotatedPageWithHighlights(
                pageText = pages[pageIndex].text,
                pageStartOffset = pages[pageIndex].startOffset,
                pageEndOffset = pages[pageIndex].endOffset,
                highlights = highlights,
                concepts = concepts,
                level = conceptLevel,
                activeConceptId = activeConceptId,
                pendingSpan = sentenceGrab?.let { it.start to it.end },
                styleSpans = styleSpans,
                headingScale = headingScaleFor(settings.lineHeight),
            )
            Text(
                text = annotatedText,
                style = readerTextStyle(MaterialTheme.typography.bodyLarge, settings),
                color = palette.text,
                modifier = if (pageScrolls) Modifier.verticalScroll(pageScroll) else Modifier,
                onTextLayout = {
                    textLayout = it
                    if (it.didOverflowHeight) pageScrolls = true
                }
            )
            // Inside the padded content box, so the arrows sit against the words
            // in the same coordinates the text was laid out in.
            SentenceGrabHandles(
                span = localGrab,
                layout = textLayout,
                palette = palette,
                onExtendBackward = onExtendGrabBackward,
                onExtendForward = onExtendGrabForward
            )
        }
    }
    // The pages on screen were made for another size; say so rather than show
    // them clipped, and say how far the new ones are.
    if (relayout) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(palette.background.copy(alpha = 0.94f))
                .pointerInput(Unit) { detectTapGestures { } },
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                CircularProgressIndicator(color = palette.text)
                Spacer(Modifier.height(12.dp))
                Text(
                    "Laying out pages… ${(layoutProgress.coerceIn(0f, 1f) * 100).toInt()}%",
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.text
                )
            }
        }
    }
    }
}

/**
 * Hosts the Readium [EpubNavigatorFragment] — the battle-tested open-source EPUB
 * engine — inside the Compose tree. Readium handles pagination, position tracking
 * (exact locators persisted per book) and rendering; this composable only wires
 * the navigator into the activity's FragmentManager and forwards events.
 */
@OptIn(ExperimentalReadiumApi::class, InternalReadiumApi::class)
@Composable
private fun ReadiumNavigatorHost(
    publication: Publication,
    initialLocatorReady: Boolean,
    initialLocatorJson: String?,
    settings: ReaderSettings,
    onLocatorChanged: (Locator) -> Unit,
    onPageAnchor: (Locator, String?) -> Unit,
    onTapZone: (TapZone) -> Unit,
    onNavigatorChanged: (EpubNavigatorFragment?) -> Unit,
    /** Whether the volume keys should page this book. */
    volumeKeysTurnPages: Boolean = false,
    onRestoreComplete: () -> Unit,
    onExplainSelection: (term: String, before: String, after: String) -> Unit,
    onSimplifySelection: (passage: String) -> Unit,
    onSaveHighlight: (locatorJson: String?, text: String) -> Unit,
    onCaptureSelection: (locatorJson: String?, text: String) -> Unit
) {
    val context = LocalContext.current
    val fragmentManager = (context as? FragmentActivity)?.supportFragmentManager
    val scope = rememberCoroutineScope()
    val currentOnExplain by rememberUpdatedState(onExplainSelection)
    val currentOnSimplify by rememberUpdatedState(onSimplifySelection)
    val currentOnSaveHighlight by rememberUpdatedState(onSaveHighlight)
    val currentOnCapture by rememberUpdatedState(onCaptureSelection)

    val currentOnLocator by rememberUpdatedState(onLocatorChanged)
    val currentOnPageAnchor by rememberUpdatedState(onPageAnchor)
    val currentOnTapZone by rememberUpdatedState(onTapZone)

    var container by remember { mutableStateOf<FrameLayout?>(null) }

    // The sentence Readium currently has selected.
    //
    // Kept here rather than in the view model because a Readium selection does
    // not outlive its web view: it is not a saved highlight and nothing else
    // depends on it. Cleared when the selection is dismissed, so the arrows
    // never point at words that are no longer chosen.
    var epubGrab by remember { mutableStateOf<EpubGrab?>(null) }
    var epubGrabRect by remember { mutableStateOf<RectF?>(null) }
    // True while snapToSentence or stepSentence is writing a new selection into
    // the page. Readium rebuilds its ActionMode when the selection changes,
    // which fires onDestroyActionMode — and without this guard the grab would
    // be cleared before the chips could render.
    var epubSnapping by remember { mutableStateOf(false) }

    /**
     * Widens the word the reader just long-pressed into its whole sentence.
     *
     * Runs on every selection being made, and is idempotent by design: the
     * second time round the selection already *is* the sentence, so nothing is
     * written to the page. That matters, because writing a selection makes
     * Readium rebuild its own selection state, and a snap that could not notice
     * it had already been applied would keep answering itself.
     */
    suspend fun snapToSentence(nav: EpubNavigatorFragment) {
        epubSnapping = true
        try {
            val block = ReadiumSentenceGrab.read(nav) ?: return
            val decision = ReadiumSentenceGrab.decide(block) ?: return
            if (decision.needsApply &&
                !ReadiumSentenceGrab.apply(nav, block.key, block.head, decision.start, decision.end)
            ) {
                return
            }
            epubGrab = EpubGrab(
                key = block.key,
                head = block.head,
                text = block.text,
                start = decision.start,
                end = decision.end
            )
            epubGrabRect = nav.currentSelection()?.rect
        } catch (t: Throwable) {
            // Best effort: a book Readium cannot reach into keeps the ordinary
            // word selection and the ordinary menu.
            t.printStackTrace()
        } finally {
            epubSnapping = false
        }
    }

    /** Pulls one more sentence into a grab already held. */
    suspend fun stepSentence(nav: EpubNavigatorFragment, forward: Boolean) {
        val grab = epubGrab ?: return
        epubSnapping = true
        try {
            val decision = ReadiumSentenceGrab.decideStep(
                text = grab.text,
                start = grab.start,
                end = grab.end,
                forward = forward
            ) ?: return
            if (!ReadiumSentenceGrab.apply(nav, grab.key, grab.head, decision.start, decision.end)) {
                return
            }
            epubGrab = grab.copy(start = decision.start, end = decision.end)
            epubGrabRect = nav.currentSelection()?.rect
        } catch (t: Throwable) {
            t.printStackTrace()
        } finally {
            epubSnapping = false
        }
    }

    // The volume keys, for as long as this book is open.
    //
    // Readium owns EPUB pagination, so a page turn is a request to the
    // navigator rather than a scroll — goForward and goBackward respect the
    // reading direction, which a raw "next page" would not for a right-to-left
    // book. The plain-text reader registers its own handler against its pager;
    // only one of the two is ever on screen.
    val navigatorForKeys = fragmentManager?.findFragmentByTag(NAVIGATOR_TAG) as? EpubNavigatorFragment
    DisposableEffect(navigatorForKeys, volumeKeysTurnPages) {
        if (navigatorForKeys != null) {
            ReaderPageTurns.register(volumeKeysTurnPages) { direction ->
                scope.launch {
                    when (direction) {
                        PageTurn.FORWARD -> navigatorForKeys.goForward(animated = false)
                        PageTurn.BACK -> navigatorForKeys.goBackward(animated = false)
                    }
                }
            }
        }
        onDispose { ReaderPageTurns.unregister() }
    }

    /**
     * Steps the sentence grab, finding the navigator by tag.
     *
     * Looked up rather than remembered: the selection lives in the fragment,
     * and the ActionMode callback already finds it this way. A remembered
     * reference can outlive the fragment it points at, and a navigator that no
     * longer holds the selection is a step that silently does nothing.
     */
    fun stepGrab(forward: Boolean) {
        val nav = fragmentManager?.findFragmentByTag(NAVIGATOR_TAG) as? EpubNavigatorFragment
            ?: return
        scope.launch { stepSentence(nav, forward = forward) }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AndroidView(
            modifier = Modifier.fillMaxSize(),
            factory = { ctx ->
                FrameLayout(ctx).apply {
                    id = R.id.readium_container
                }.also { container = it }
            }
        )
        if (epubGrab != null) {
            EpubSentenceGrabChips(
                rect = epubGrabRect,
                onStepBack = { stepGrab(forward = false) },
                onStepForward = { stepGrab(forward = true) }
            )
        }
    }

    // initialLocatorJson is deliberately NOT a key: the ViewModel now refreshes it
    // on every position save, and re-keying would tear down and recreate the live
    // navigator each time. The effect restarts on re-entry anyway (container is a
    // fresh FrameLayout) and reads the then-current restore locator, so returning
    // to the reader resumes where the user actually was instead of a stale
    // session-open position.
    LaunchedEffect(fragmentManager, container, publication, initialLocatorReady) {
        val fm = fragmentManager ?: return@LaunchedEffect
        if (!initialLocatorReady) return@LaunchedEffect
        val frame = container ?: return@LaunchedEffect
        if (fm.findFragmentByTag(NAVIGATOR_TAG) != null) return@LaunchedEffect

        // The FragmentManager resolves the container view by ID at commit time, so
        // wait until the Compose-hosted FrameLayout is attached to the window.
        var waited = 0
        while (!frame.isAttachedToWindow && waited < 4_000) {
            delay(50)
            waited += 50
        }
        if (!frame.isAttachedToWindow) return@LaunchedEffect

        val initialLocator = initialLocatorJson?.let { json ->
            runCatching { Locator.fromJSON(JSONObject(json)) }.getOrNull()
        }

        // Taps work as on a Kobo: the left third goes back, the right third
        // forward, instantly, and the middle opens the menu. See PageTurning.
        val inputListener = object : InputListener {
            override fun onTap(event: TapEvent): Boolean {
                val zone = if (ReaderInteractionPolicy.turnsPageOnEdgeTap()) {
                    PageTurning.zoneFor(event.point.x, frame.width.toFloat())
                } else {
                    PageTurning.Zone.MENU
                }
                val live = fm.findFragmentByTag(NAVIGATOR_TAG) as? EpubNavigatorFragment
                when {
                    zone == PageTurning.Zone.FORWARD && live != null -> scope.launch { live.goForward(animated = false) }
                    zone == PageTurning.Zone.BACK && live != null -> scope.launch { live.goBackward(animated = false) }
                    ReaderInteractionPolicy.togglesChromeOnTap() -> currentOnTapZone(TapZone.CENTER)
                }
                return true
            }
        }

        // Selecting text is how a reader points at something. Until now the
        // navigator was built with no configuration at all, so a selection could
        // only be copied — which is why capture had to guess the passage from
        // the reading position, and why two pages in a row produced one card.
        val selectionActions = object : ActionMode.Callback {
            override fun onCreateActionMode(mode: ActionMode, menu: Menu): Boolean {
                menu.add(Menu.NONE, MENU_EXPLAIN, 0, "Explain here")
                menu.add(Menu.NONE, MENU_SIMPLER, 1, "Say it simpler")
                menu.add(Menu.NONE, MENU_SAVE_HIGHLIGHT, 2, "Save highlight")
                menu.add(Menu.NONE, MENU_CAPTURE, 3, "Capture this")
                // The long press selected a word. The reader meant the sentence,
                // so it is widened to one before the menu can be used: "Save
                // highlight" then keeps the sentence, and Explain answers about
                // the sentence rather than about a word.
                val live = fm.findFragmentByTag(NAVIGATOR_TAG) as? EpubNavigatorFragment
                if (live != null) {
                    epubSnapping = true
                    scope.launch { snapToSentence(live) }
                }
                return true
            }

            override fun onPrepareActionMode(mode: ActionMode, menu: Menu): Boolean = false

            override fun onActionItemClicked(mode: ActionMode, item: MenuItem): Boolean {
                val navigator = fm.findFragmentByTag(NAVIGATOR_TAG) as? EpubNavigatorFragment
                    ?: return false
                when (item.itemId) {
                    MENU_EXPLAIN, MENU_SIMPLER, MENU_SAVE_HIGHLIGHT, MENU_CAPTURE -> {
                        // currentSelection() suspends, and the action mode has to
                        // be told now, so the work is launched and the menu closed
                        // rather than held open on an unfinished answer.
                        scope.launch {
                            val selection = runCatching { navigator.currentSelection() }.getOrNull()
                            val text = selection?.locator?.text
                            val term = text?.highlight?.trim().orEmpty()
                            if (selection != null && term.isNotBlank()) {
                                when (item.itemId) {
                                    MENU_EXPLAIN -> currentOnExplain(
                                        term,
                                        text?.before.orEmpty(),
                                        text?.after.orEmpty()
                                    )

                                    MENU_SIMPLER -> currentOnSimplify(term)

                                    MENU_SAVE_HIGHLIGHT -> currentOnSaveHighlight(
                                        selection.locator.toJSON().toString(),
                                        term
                                    )

                                    else -> currentOnCapture(
                                        selection.locator.toJSON().toString(),
                                        term
                                    )
                                }
                            }
                            runCatching { navigator.clearSelection() }
                        }
                        mode.finish()
                        return true
                    }
                    else -> return false
                }
            }

            override fun onDestroyActionMode(mode: ActionMode) {
                // The selection is gone, so the arrows have nothing to point at,
                // unless we are the ones who just changed it (snapToSentence /
                // stepSentence). Readium rebuilds its ActionMode when a new
                // selection is written, which fires this callback immediately.
                if (!epubSnapping) {
                    epubGrab = null
                    epubGrabRect = null
                }
            }
        }

        try {
            val navigatorFactory = EpubNavigatorFactory(publication)
            fm.fragmentFactory = navigatorFactory.createFragmentFactory(
                initialLocator = initialLocator,
                initialPreferences = readiumPreferences(settings),
                listener = null,
                configuration = EpubNavigatorFragment.Configuration(
                    selectionActionModeCallback = selectionActions,
                    // The page keeps its shape when the controls and the
                    // system bars appear. Left on, Readium pads the page by
                    // the bars' height and every line on it moves; the page
                    // is already kept clear of the camera cut-out by the
                    // reading surface around it.
                    shouldApplyInsetsPadding = false,
                )
            )
            fm.commitNow {
                add(R.id.readium_container, EpubNavigatorFragment::class.java, Bundle(), NAVIGATOR_TAG)
            }
        } catch (t: Throwable) {
            t.printStackTrace()
            return@LaunchedEffect
        }

        val nav = fm.findFragmentByTag(NAVIGATOR_TAG) as? EpubNavigatorFragment
            ?: return@LaunchedEffect
        nav.addInputListener(inputListener)
        onNavigatorChanged(nav)

        try {
            // SETTLED, NOT FIRST
            //
            // The first position reported is where the book was ASKED to open,
            // before the chapter has been laid out; more follow as it loads and
            // finds the page. Restoring used to be called finished at the
            // first one, so the ones after it were saved as if the reader had
            // turned to them. It is finished when the position has stopped
            // changing for a moment.
            var settled = false
            var settling: kotlinx.coroutines.Job? = null
            nav.currentLocator.collect {
                currentOnLocator(it)
                if (!settled) {
                    settling?.cancel()
                    settling = launch {
                        delay(900)
                        settled = true
                        onRestoreComplete()
                    }
                }
                // What the page opens with, for cutting a card span exactly.
                // Asked of the page itself; if it cannot say, the span falls
                // back to the position estimate it always used.
                val opening = runCatching { nav.firstVisibleElementLocator()?.text?.highlight }.getOrNull()
                currentOnPageAnchor(it, opening)
            }
        } finally {
            runCatching {
                nav.removeInputListener(inputListener)
                fm.beginTransaction().remove(nav).commitNowAllowingStateLoss()
            }
            onNavigatorChanged(null)
        }
    }

    // Apply reading preferences initially and whenever they change.
    LaunchedEffect(settings) {
        (fragmentManager?.findFragmentByTag(NAVIGATOR_TAG) as? EpubNavigatorFragment)
            ?.submitPreferences(readiumPreferences(settings))
    }
}

/** Maps the app's reader settings onto Readium EPUB preferences. */
@OptIn(ExperimentalReadiumApi::class)
private fun readiumPreferences(s: ReaderSettings): EpubPreferences = EpubPreferences(
    // The page takes the app's own colours rather than Readium's themes, so
    // the header and footer strips are the same colour as the page between
    // them instead of two bands around it.
    backgroundColor = ReadiumColor(android.graphics.Color.parseColor(paletteFor(s.theme).bgHex)),
    textColor = ReadiumColor(android.graphics.Color.parseColor(paletteFor(s.theme).textHex)),
        // Readium's font size is a multiplier where 1.0 = 100%, not a percentage.
        fontSize = s.fontSizeSp / 16.0,
        // Readium's weight is a multiplier of the book's own, 1.0 = as published.
        fontWeight = s.textWeight / 400.0,
        lineHeight = s.lineHeight.toDouble(),
        pageMargins = s.marginDp / 16.0,
    fontFamily = when (s.fontFamily) {
        "sans" -> ReadiumFontFamily.SANS_SERIF
        "mono" -> ReadiumFontFamily.MONOSPACE
        // Readium can only use fonts available to the EPUB WebView. Literata is
        // bundled for plain-text books, so EPUBs use the matching serif family.
        else -> ReadiumFontFamily.SERIF
    },
    theme = when (s.theme) {
        "dark", "night" -> Theme.DARK
        // Readium offers three themes; Paper is closest to sepia, which is
        // also a warm low-contrast page rather than a white one.
        "sepia", "paper" -> Theme.SEPIA
        else -> Theme.LIGHT
    },
    // publisherStyles must be disabled for user alignment, line spacing, and
    // margins to take effect in Readium.
    publisherStyles = false,
    textAlign = when (s.alignment) {
        "justify" -> ReadiumTextAlign.JUSTIFY
        else -> ReadiumTextAlign.START
    },
    // Readium has supported this all along and it was never switched on, so
    // every justified EPUB has been stretching its word spacing instead of
    // breaking words. It only takes effect with publisherStyles off, which is
    // already the case above.
    hyphens = s.alignment == "justify",
    // Paragraphs set apart by a gap and not by an indent, as a reading app
    // sets them: on a narrow column the gap is the clearer signal and the
    // indent only costs width.
    paragraphSpacing = 0.7,
    paragraphIndent = 0.0,
    scroll = false
)

private data class TocEntry(val title: String, val depth: Int, val link: Link)

private fun flattenToc(links: List<Link>, depth: Int = 0, out: MutableList<TocEntry> = mutableListOf()): List<TocEntry> {
    for (link in links) {
        out.add(TocEntry(title = link.title ?: link.href.toString(), depth = depth, link = link))
        if (link.children.isNotEmpty()) flattenToc(link.children, depth + 1, out)
    }
    return out
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReaderTopBar(
    title: String,
    hasChapters: Boolean,
    hasGoTo: Boolean,
    balanceSeconds: Long,
    bookmarkPresent: Boolean,
    checkpointPresent: Boolean,
    sleepRemainingSeconds: Int?,
    palette: ReaderPalette,
    onBack: () -> Unit,
    onToc: () -> Unit,
    onGoTo: () -> Unit,
    onSearchBook: () -> Unit,
    onSeePrompts: () -> Unit,
    promptsPending: Int,
    onStats: () -> Unit,
    onSleepTimer: () -> Unit,
    onBookmark: () -> Unit,
    onSettings: () -> Unit,
    onCopyTranscript: (() -> Unit)? = null,
    onShareTranscript: (() -> Unit)? = null,
    onSetCheckpoint: () -> Unit = {},
    onMakeCards: () -> Unit = {},
    onTalkItThrough: () -> Unit = {},
    onExplainBack: () -> Unit,
    isTextBook: Boolean = false,
    onEnhance: () -> Unit = {},
    lumenCapturing: Boolean = false,
    onCaptureLumen: () -> Unit = {},
    onOpenLumen: () -> Unit = {},
    activePagemark: PagemarkEntity? = null,
    onStartPagemark: () -> Unit = {},
    onClosePagemark: () -> Unit = {},
    onSuspendPagemark: () -> Unit = {},
    onOpenPagemarks: () -> Unit = {},
    pendingHighlightStart: Boolean = false,
    onStartHighlight: () -> Unit = {},
    onEndHighlight: () -> Unit = {},
    onClearHighlight: () -> Unit = {},
    onOpenHighlights: () -> Unit = {},
    // Owned by the caller so the chrome's idle auto-hide can stand down while
    // this menu is open. Handing down the state object rather than a boolean and
    // a callback keeps the thirty-odd `optionsExpanded = false` rows below
    // untouched.
    optionsMenuOpen: MutableState<Boolean>
) {
    var optionsExpanded by optionsMenuOpen
    // Which of the menu's two lists is showing. Back to the short one every
    // time the menu closes, so it never reopens on the long list.
    var showMore by remember { mutableStateOf(false) }
    LaunchedEffect(optionsExpanded) { if (!optionsExpanded) showMore = false }

    TopAppBar(
        title = {
            Text(
                title,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.titleMedium
            )
        },
        navigationIcon = {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
            }
        },
        actions = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(end = 4.dp)
            ) {
                Icon(Icons.Outlined.Timer, contentDescription = null, tint = palette.text)
                Spacer(Modifier.width(4.dp))
                Text(
                    formatMinutes(balanceSeconds),
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.text
                )
            }
            if (sleepRemainingSeconds != null) {
                TextButton(onClick = onSleepTimer) {
                    Text(
                        "Sleep ${formatTimerSeconds(sleepRemainingSeconds)}",
                        color = palette.text,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
            Box {
                TextButton(onClick = { optionsExpanded = true }) {
                    Text("Options")
                }
                DropdownMenu(
                    expanded = optionsExpanded,
                    onDismissRequest = { optionsExpanded = false }
                ) {
                    // The few things done many times a sitting come first; everything else
                    // is one tap further, behind "More…". It used to be one list of about
                    // twenty items, where finding "Make cards" meant scrolling past chunks,
                    // highlights and a sleep timer every time.
                    if (!showMore) {
                        if (hasChapters) {
                            DropdownMenuItem(
                                text = { Text("Chapters") },
                                leadingIcon = { Icon(Icons.Filled.List, contentDescription = null) },
                                onClick = {
                                    optionsExpanded = false
                                    onToc()
                                }
                            )
                        }
                        DropdownMenuItem(
                            text = { Text("Search this book") },
                            leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null) },
                            onClick = {
                                optionsExpanded = false
                                onSearchBook()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Make cards from this stretch") },
                            leadingIcon = { Icon(Icons.Outlined.NoteAdd, contentDescription = null) },
                            onClick = {
                                optionsExpanded = false
                                onMakeCards()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Talk it through with your AI") },
                            leadingIcon = { Icon(Icons.Outlined.School, contentDescription = null) },
                            onClick = {
                                optionsExpanded = false
                                onTalkItThrough()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Explain what you learned") },
                            leadingIcon = { Icon(Icons.Outlined.School, contentDescription = null) },
                            onClick = {
                                optionsExpanded = false
                                onExplainBack()
                            }
                        )
                        DropdownMenuItem(
                            text = {
                                if (lumenCapturing) {
                                    Text("Capturing…")
                                } else {
                                    Text("New note")
                                }
                            },
                            leadingIcon = {
                                if (lumenCapturing) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.dp
                                    )
                                } else {
                                    Icon(Icons.Outlined.NoteAdd, contentDescription = null)
                                }
                            },
                            onClick = {
                                optionsExpanded = false
                                onCaptureLumen()
                            },
                            enabled = !lumenCapturing
                        )
                        DropdownMenuItem(
                            text = { Text(if (bookmarkPresent) "Remove bookmark" else "Bookmark this position") },
                            leadingIcon = {
                                Icon(
                                    if (bookmarkPresent) Icons.Outlined.Bookmark else Icons.Outlined.BookmarkBorder,
                                    contentDescription = null
                                )
                            },
                            onClick = {
                                optionsExpanded = false
                                onBookmark()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Appearance (Aa)") },
                            leadingIcon = { Icon(Icons.Filled.FormatSize, contentDescription = null) },
                            onClick = {
                                optionsExpanded = false
                                onSettings()
                            }
                        )
                        HorizontalDivider(Modifier.padding(vertical = 4.dp))
                        DropdownMenuItem(
                            text = { Text("More…") },
                            // Stays open: this swaps the list, it does not leave the menu.
                            onClick = { showMore = true }
                        )
                    } else {
                        DropdownMenuItem(
                            text = { Text("‹ Back") },
                            onClick = { showMore = false }
                        )
                        if (hasGoTo) MenuSectionLabel("Navigate")
                        if (hasGoTo) {
                            DropdownMenuItem(
                                text = { Text("Go to position") },
                                leadingIcon = { Icon(Icons.Outlined.FindInPage, contentDescription = null) },
                                onClick = {
                                    optionsExpanded = false
                                    onGoTo()
                                }
                            )
                        }
                        MenuSectionLabel("Study")
                        if (promptsPending > 0) {
                            DropdownMenuItem(
                                text = { Text("See this chapter's questions ($promptsPending)") },
                                leadingIcon = { Icon(Icons.Outlined.Quiz, contentDescription = null) },
                                onClick = {
                                    optionsExpanded = false
                                    onSeePrompts()
                                }
                            )
                        }
                        DropdownMenuItem(
                            text = { Text(if (checkpointPresent) "Update learning checkpoint" else "Set learning checkpoint") },
                            leadingIcon = { Icon(Icons.Outlined.School, contentDescription = null) },
                            onClick = {
                                optionsExpanded = false
                                onSetCheckpoint()
                            }
                        )
                        MenuSectionLabel("Notes")
                        DropdownMenuItem(
                            text = { Text("Slip box") },
                            leadingIcon = { Icon(Icons.Outlined.Style, contentDescription = null) },
                            onClick = {
                                optionsExpanded = false
                                onOpenLumen()
                            }
                        )
                        MenuSectionLabel(if (activePagemark != null) "This chunk" else "Chunks")
                        if (activePagemark != null) {
                            DropdownMenuItem(
                                text = {
                                    ChunkMenuText(
                                        label = "Finish chunk",
                                        hint = "Marks the end where you are. The next chunk " +
                                            "starts here; this one comes back in a few days."
                                    )
                                },
                                leadingIcon = { Icon(Icons.Outlined.StopCircle, contentDescription = null) },
                                onClick = {
                                    optionsExpanded = false
                                    onClosePagemark()
                                }
                            )
                            DropdownMenuItem(
                                text = {
                                    ChunkMenuText(
                                        label = "Suspend chunk",
                                        hint = "Pause it without rating it or scheduling anything."
                                    )
                                },
                                leadingIcon = { Icon(Icons.Outlined.PauseCircle, contentDescription = null) },
                                onClick = {
                                    optionsExpanded = false
                                    onSuspendPagemark()
                                }
                            )
                        } else {
                            DropdownMenuItem(
                                text = {
                                    ChunkMenuText(
                                        label = "Start a chunk here",
                                        hint = "Read part of the book now and re-read it in a few " +
                                            "days. You start once \u2014 after that you only finish."
                                    )
                                },
                                leadingIcon = { Icon(Icons.Outlined.PlayCircle, contentDescription = null) },
                                onClick = {
                                    optionsExpanded = false
                                    onStartPagemark()
                                }
                            )
                        }
                        DropdownMenuItem(
                            text = { Text("Reading queue") },
                            leadingIcon = { Icon(Icons.Outlined.PlaylistPlay, contentDescription = null) },
                            onClick = {
                                optionsExpanded = false
                                onOpenPagemarks()
                            }
                        )
                        // Shown for both formats, unlike the mark-making items
                        // below: an EPUB reader marks by drag-selection, and this
                        // list is the only way to see what they marked. Those
                        // highlights were stored with nothing able to read them.
                        MenuSectionLabel("Highlights")
                        DropdownMenuItem(
                            text = { Text("View highlights") },
                            leadingIcon = { Icon(Icons.Outlined.Highlight, contentDescription = null) },
                            onClick = {
                                optionsExpanded = false
                                onOpenHighlights()
                            }
                        )
                        if (isTextBook) {
                            if (pendingHighlightStart) {
                                DropdownMenuItem(
                                    text = { Text("End highlight here") },
                                    leadingIcon = {
                                        Icon(Icons.Outlined.Highlight, contentDescription = null)
                                    },
                                    onClick = {
                                        optionsExpanded = false
                                        onEndHighlight()
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Cancel highlight") },
                                    onClick = {
                                        optionsExpanded = false
                                        onClearHighlight()
                                    }
                                )
                            } else {
                                DropdownMenuItem(
                                    text = { Text("Start highlight here") },
                                    leadingIcon = {
                                        Icon(Icons.Outlined.Highlight, contentDescription = null)
                                    },
                                    onClick = {
                                        optionsExpanded = false
                                        onStartHighlight()
                                    }
                                )
                            }
                        }
                        MenuSectionLabel("Display")
                        DropdownMenuItem(
                            text = { Text("Reading statistics") },
                            leadingIcon = { Icon(Icons.Outlined.BarChart, contentDescription = null) },
                            onClick = {
                                optionsExpanded = false
                                onStats()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text("Sleep timer") },
                            leadingIcon = { Icon(Icons.Outlined.NightsStay, contentDescription = null) },
                            onClick = {
                                optionsExpanded = false
                                onSleepTimer()
                            }
                        )
                        if (onCopyTranscript != null || onShareTranscript != null || isTextBook) {
                            MenuSectionLabel("Transcript")
                        }
                        if (onCopyTranscript != null) {
                            DropdownMenuItem(
                                text = { Text("Copy transcript") },
                                onClick = { optionsExpanded = false; onCopyTranscript() }
                            )
                        }
                        if (onShareTranscript != null) {
                            DropdownMenuItem(
                                text = { Text("Share transcript") },
                                onClick = { optionsExpanded = false; onShareTranscript() }
                            )
                        }
                        if (isTextBook) {
                            DropdownMenuItem(
                                text = { Text("Tidy the text with your AI") },
                                leadingIcon = {
                                    Icon(Icons.Outlined.AutoAwesome, contentDescription = null)
                                },
                                onClick = {
                                    optionsExpanded = false
                                    onEnhance()
                                },
                            )
                        }
                    }
                }
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = palette.background,
            titleContentColor = palette.text,
            navigationIconContentColor = palette.text,
            actionIconContentColor = palette.text
        )
    )
}

@Composable
private fun ReaderBottomBar(
    palette: ReaderPalette,
    progress: Float,
    guardState: ReadingGuard.State,
    /** "1 hr 37 mins left in book", when the book's length is known. */
    timeLeft: String?,
    /** "Chapter 14 of 26" or "Page 3 of 90". */
    placeLabel: String?,
    /** The reader tapped the line to see the place instead of the time left. */
    showPlace: Boolean,
    horizontalPadding: androidx.compose.ui.unit.Dp,
    onToggle: () -> Unit,
) {
    val percent = (progress.coerceIn(0f, 1f) * 100).toInt()
    // Said only when counting has stopped; while it runs there is nothing to report.
    val paused = when {
        guardState.tooFast -> "Paused · too fast"
        guardState.showIdleGate -> "Paused · idle"
        else -> null
    }
    val left = paused ?: (if (showPlace) placeLabel else timeLeft) ?: placeLabel ?: ""
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(palette.background)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onToggle,
            )
            .height(ReaderFooterHeight)
            .padding(horizontal = horizontalPadding),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            left,
            color = if (guardState.tooFast) MaterialTheme.colorScheme.error else palette.secondary,
            style = MaterialTheme.typography.bodySmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        Text("$percent%", color = palette.secondary, style = MaterialTheme.typography.bodySmall)
    }
}

/** The time of day at the head of the page, since the status bar is hidden while reading. */
@Composable
private fun ReaderClock(color: Color, today: String, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val time by produceState(initialValue = "", context) {
        val format = android.text.format.DateFormat.getTimeFormat(context)
        while (true) {
            val now = System.currentTimeMillis()
            value = format.format(java.util.Date(now))
            delay(60_000L - now % 60_000L + 50L)
        }
    }
    Box(modifier, contentAlignment = Alignment.CenterStart) {
        // The time, then how today's reading stands, on one line.
        Text(
            if (time.isEmpty()) today else "$time  ·  $today",
            color = color,
            style = MaterialTheme.typography.bodySmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun ResumeNotice(text: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 72.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Surface(
            color = MaterialTheme.colorScheme.inverseSurface,
            contentColor = MaterialTheme.colorScheme.inverseOnSurface,
            shape = RoundedCornerShape(20.dp),
            tonalElevation = 4.dp
        ) {
            Text(
                text = text,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                style = MaterialTheme.typography.labelLarge
            )
        }
    }
}


/**
 * Shown while a card is being drafted.
 *
 * It counts elapsed seconds rather than showing a percentage because there is
 * no percentage to show: the runtime is asked for a reply and returns a
 * finished one, so nothing between the two is knowable. A number that moves is
 * the honest version of "still working" — a fake progress bar would be
 * guessing, and a bare spinner is what the reader already had.
 */
@Composable
private fun CapturingNotice() {
    var elapsedMs by remember { mutableLongStateOf(0L) }
    LaunchedEffect(Unit) {
        val startedAt = System.currentTimeMillis()
        while (true) {
            elapsedMs = System.currentTimeMillis() - startedAt
            delay(100)
        }
    }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 72.dp),
        contentAlignment = Alignment.TopCenter
    ) {
        Surface(
            color = MaterialTheme.colorScheme.inverseSurface,
            contentColor = MaterialTheme.colorScheme.inverseOnSurface,
            shape = RoundedCornerShape(20.dp),
            tonalElevation = 4.dp
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(14.dp),
                    strokeWidth = 2.dp,
                    color = MaterialTheme.colorScheme.inverseOnSurface
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = "Writing a card… ${"%.1f".format(elapsedMs / 1000.0)}s",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

/**
 * The answer to a question about something the reader selected.
 *
 * One sheet for both questions — what does this word mean, and what is this
 * sentence saying — because they differ only in their labels. The parts arrive
 * already ordered and already filtered, so a part the model did not manage
 * takes no room rather than leaving a heading with nothing under it.
 *
 * The text being asked about stays on screen above the answer in both cases.
 * For a word that is the sentence it was read in; for a rewrite it is the
 * original. It is not decoration: the reader who most needs either answer is
 * the one least able to judge it, and having both in view is the only check
 * they can actually make.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AnswerSheet(
    heading: String,
    answer: com.pagetime.app.data.ReaderAnswer?,
    error: String?,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(start = 24.dp, end = 24.dp, bottom = 40.dp)
        ) {
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    heading,
                    style = MaterialTheme.typography.headlineSmall,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                answer?.badge?.let { badge ->
                    Spacer(Modifier.width(10.dp))
                    Text(
                        badge,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(bottom = 3.dp)
                    )
                }
            }
            // The text being asked about, kept on screen with the answer. For a
            // word this is the sentence it was read in; for a rewrite it is the
            // original, which is the only check a reader can make on it.
            if (answer != null && answer.quoted.isNotBlank()) {
                Spacer(Modifier.height(10.dp))
                Text(
                    answer.quoted,
                    style = MaterialTheme.typography.bodyMedium.copy(lineHeight = 22.sp),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.height(24.dp))
            when {
                error != null -> Text(
                    error,
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.error
                )

                answer == null -> Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp
                    )
                    Spacer(Modifier.width(12.dp))
                    Text("Working on it\u2026", style = MaterialTheme.typography.bodyMedium)
                }

                else -> {
                    answer.parts.forEach { part -> AnswerPart(part.label, part.text) }
                    Spacer(Modifier.height(20.dp))
                    Text(
                        answer.footnote,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

/** One labelled part of an answer. */
@Composable
private fun AnswerPart(label: String, text: String) {
    if (text.isBlank()) return
    Text(
        label,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.primary,
        letterSpacing = 1.sp
    )
    Spacer(Modifier.height(6.dp))
    Text(text, style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 28.sp))
    Spacer(Modifier.height(20.dp))
}

@Composable
private fun CenteredMessage(
    icon: @Composable () -> Unit,
    title: String,
    subtitle: String,
    color: Color
) {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            icon()
            Spacer(Modifier.height(8.dp))
            Text(title, style = MaterialTheme.typography.titleMedium, color = color)
            Text(subtitle, color = color, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun IdleGate(onContinue: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xCC000000))
            .clickable(onClick = {}),
        contentAlignment = Alignment.Center
    ) {
        Card(modifier = Modifier.padding(32.dp)) {
            Column(
                Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("Still reading?", style = MaterialTheme.typography.titleLarge)
                Spacer(Modifier.height(8.dp))
                Text(
                    "Reading time paused because the page hasn't moved. Scroll to keep earning.",
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium
                )
                Spacer(Modifier.height(16.dp))
                Button(onClick = onContinue) { Text("Continue reading") }
            }
        }
    }
}



/** On the last page: two books readers of this genre rate highly, and the way to more. */
@Composable
private fun NextBooksCard(
    next: ReaderViewModel.NextBooks,
    onAbout: (com.pagetime.app.data.recommend.ReaderPicks.Pick) -> Unit,
    onSeeMore: () -> Unit,
    onDismiss: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = ReaderFooterHeight)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        shape = RoundedCornerShape(16.dp),
        tonalElevation = 6.dp,
        shadowElevation = 6.dp,
    ) {
        Column(
            Modifier.padding(start = 16.dp, end = 8.dp, top = 14.dp, bottom = 4.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text("Finished. What next?", style = MaterialTheme.typography.titleMedium)
            Text(
                "Readers of ${next.genre.label.lowercase()} rate these highly",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            next.picks.forEach { pick ->
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clickable { onAbout(pick) }
                        .padding(top = 4.dp, end = 8.dp)
                ) {
                    Text(pick.title, style = MaterialTheme.typography.bodyLarge, maxLines = 2, overflow = TextOverflow.Ellipsis)
                    Text(
                        listOf(pick.byLine, pick.ratingLine).filter { it.isNotBlank() }.joinToString(" · "),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onDismiss) { Text("Close") }
                TextButton(onClick = onSeeMore) { Text("See more") }
            }
        }
    }
}

/** A finished chapter, offered for a conversation with the reader's AI. */
@Composable
private fun TalkOfferCard(
    offer: com.pagetime.app.data.talk.TalkQueue.Waiting,
    onStart: () -> Unit,
    onNotNow: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = ReaderFooterHeight)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        shape = RoundedCornerShape(16.dp),
        tonalElevation = 6.dp,
        shadowElevation = 6.dp,
    ) {
        Column(Modifier.padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 4.dp)) {
            Text("${offer.label} done", style = MaterialTheme.typography.bodyMedium, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                "Talk it through with your AI? About " +
                    "${com.pagetime.app.data.talk.TalkItThrough.estimateMinutes(com.pagetime.app.data.talk.TalkItThrough.questionsFor(offer.words))} " +
                    "minutes, and it earns reading time. Not now keeps it in your Talks list.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onNotNow) { Text("Not now") }
                TextButton(onClick = onStart) { Text("Start") }
            }
        }
    }
}

/** The suggestion to make cards, at the foot of the page. It never blocks the text above it. */
@Composable
private fun CardOfferBar(
    offer: CardNudge.Offer,
    onMakeCards: () -> Unit,
    onLater: () -> Unit,
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            // Above the footer line, which stays readable under it.
            .padding(bottom = ReaderFooterHeight)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        shape = RoundedCornerShape(16.dp),
        tonalElevation = 6.dp,
        shadowElevation = 6.dp,
    ) {
        Column(Modifier.padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 4.dp)) {
            Text(offer.headline, style = MaterialTheme.typography.bodyMedium)
            offer.detail?.let {
                Text(
                    it,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onLater) { Text("Later") }
                TextButton(onClick = onMakeCards) { Text("Make cards") }
            }
        }
    }
}

/**
 * A text book's headings as a chapter list; choosing one jumps to its page.
 * Each is (title, offset, level): deeper headings are indented under the ones above.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TextHeadingsSheet(
    headings: List<Triple<String, Int, Int>>,
    onSelect: (offset: Int) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 480.dp)
                .padding(bottom = 24.dp)
        ) {
            val shallowest = headings.minOfOrNull { it.third } ?: 1
            itemsIndexed(headings, key = { i, _ -> i }) { _, (title, offset, level) ->
                val depth = (level - shallowest).coerceIn(0, 4)
                Text(
                    title,
                    style = if (depth == 0) MaterialTheme.typography.titleMedium else MaterialTheme.typography.bodyLarge,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelect(offset) }
                        .padding(start = 20.dp + 16.dp * depth, end = 20.dp, top = 14.dp, bottom = 14.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TocSheet(
    entries: List<TocEntry>,
    currentHref: String?,
    onSelect: (TocEntry) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 480.dp)
                .padding(bottom = 24.dp)
        ) {
            itemsIndexed(entries, key = { i, _ -> i }) { _, entry ->
                val isCurrent = currentHref != null && entry.link.href.toString() == currentHref
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelect(entry) }
                        .padding(
                            start = (20 + entry.depth * 20).dp,
                            end = 20.dp,
                            top = 14.dp,
                            bottom = 14.dp
                        ),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        entry.title,
                        style = MaterialTheme.typography.bodyLarge,
                        color = if (isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                        fontWeight = if (isCurrent) FontWeight.SemiBold else FontWeight.Normal,
                        maxLines = 2,
                        modifier = Modifier.weight(1f)
                    )
                    if (isCurrent) {
                        Text(
                            "You are here",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }
    }
}

private enum class ProgressIndicatorMode { PERCENT, TIME_LEFT }

private fun formatTimerSeconds(totalSeconds: Int): String {
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return when {
        minutes >= 60 -> "${minutes / 60}h ${minutes % 60}m"
        minutes > 0 -> "${minutes}m ${seconds}s"
        else -> "${seconds}s"
    }
}

/** Kindle-style "time left in book" derived from the user's own reading pace. */
/**
 * Kobo-style left-edge gesture: a vertical drag on the edge of the book dims or
 * brightens the screen immediately, and the choice is saved on release. Only the
 * thin strip participates, so page swipes anywhere else are untouched. Lives below
 * the chrome so the top bar and back button always stay responsive.
 */
@Composable
private fun BrightnessSwipeOverlay(
    currentBrightness: Float?,
    onDrag: (Float) -> Unit,
    onDragEnd: (Float) -> Unit,
    onToggleChrome: () -> Unit,
    modifier: Modifier = Modifier
) {
    var active by remember { mutableStateOf(false) }
    var dragBrightness by remember { mutableStateOf(1f) }

    Box(
        modifier = modifier
            .pointerInput(Unit) {
                detectTapGestures { onToggleChrome() }
            }
            .pointerInput(Unit) {
                detectVerticalDragGestures(
                    onDragStart = {
                        active = true
                        dragBrightness = currentBrightness ?: 1f
                    },
                    onDragEnd = {
                        if (active) {
                            active = false
                            onDragEnd(dragBrightness)
                        }
                    },
                    onDragCancel = { active = false },
                    onVerticalDrag = { change, dragAmount ->
                        change.consume()
                        if (!active) {
                            active = true
                            dragBrightness = currentBrightness ?: 1f
                        }
                        val heightPx = size.height.toFloat().coerceAtLeast(1f)
                        dragBrightness = (dragBrightness - dragAmount / heightPx)
                            .coerceIn(0.15f, 1f)
                        onDrag(dragBrightness)
                    }
                )
            }
    ) {
        if (active) {
            Box(Modifier.align(Alignment.CenterStart).padding(start = 64.dp)) {
                Surface(
                    color = MaterialTheme.colorScheme.inverseSurface,
                    contentColor = MaterialTheme.colorScheme.inverseOnSurface,
                    shape = RoundedCornerShape(20.dp),
                    tonalElevation = 4.dp
                ) {
                    Row(
                        Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Outlined.Brightness5,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text("${(dragBrightness * 100).toInt()}%", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SleepTimerSheet(
    currentRemainingSeconds: Int?,
    onPick: (Int?) -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text("Sleep timer", style = MaterialTheme.typography.titleLarge)
            Text(
                "The book closes gently when the timer ends.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (currentRemainingSeconds != null) {
                TextButton(onClick = { onPick(null) }) {
                    Text("Cancel timer · ${formatTimerSeconds(currentRemainingSeconds)} left")
                }
            }
            listOf(5, 10, 15, 30, 45, 60).forEach { minutes ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onPick(minutes) }
                        .padding(vertical = 12.dp, horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Outlined.NightsStay,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        if (minutes == 5) "5 minutes" else "$minutes minutes",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun GoToSheet(
    progress: Float,
    onSeek: (Float) -> Unit,
    onDismiss: () -> Unit
) {
    var fraction by remember { mutableStateOf(progress.coerceIn(0f, 1f)) }
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Go to position", style = MaterialTheme.typography.titleLarge)
            Text("${(fraction * 100).toInt()}%", style = MaterialTheme.typography.titleMedium)
            Slider(
                value = fraction,
                onValueChange = { fraction = it },
                valueRange = 0f..1f
            )
            Button(onClick = { onSeek(fraction) }, modifier = Modifier.fillMaxWidth()) {
                Text("Go")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReadingStatsSheet(
    bookTitle: String,
    sessionSeconds: Long,
    creditedSeconds: Long,
    progress: Float,
    balanceSeconds: Long,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 32.dp)
        ) {
            Text("Reading statistics", style = MaterialTheme.typography.titleLarge)
            Text(
                bookTitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(12.dp))
            StatRow("This session", formatClock(sessionSeconds))
            StatRow("Time counted", formatClock(creditedSeconds))
            StatRow("Book progress", "${(progress.coerceIn(0f, 1f) * 100).toInt()}%")
            estimatedTimeLeft(progress, creditedSeconds)?.let {
                StatRow("Estimated time left", it)
            }
            StatRow("Balance", formatMinutes(balanceSeconds))
        }
    }
}

@Composable
private fun StatRow(label: String, value: String) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(vertical = 9.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
    }
}

/** Small section label inside the File-behind menu. */
@Composable
private fun MenuHeader(title: String) {
    Text(
        title,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
    )
}

@Composable
@OptIn(ExperimentalMaterial3Api::class)
private fun LumenDraftDialog(
    draft: LumenDraft,
    suggestions: List<LumenCardEntity>,
    boxCards: List<LumenCardEntity>,
    onAskYourAi: () -> Unit,
    onSave: (front: String, back: String, afterIndex: String?) -> Unit,
    onDismiss: () -> Unit,
) {
    var front by remember(draft) { mutableStateOf(draft.front) }
    var back by remember(draft) { mutableStateOf(draft.back) }
    var fileBehind by remember(draft) { mutableStateOf<LumenCardEntity?>(null) }
    var filingMenu by remember(draft) { mutableStateOf(false) }
    var filingSearch by remember(draft) { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Outlined.NoteAdd,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.width(8.dp))
                Text("New Lumen card")
            }
        },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                // Two things worth saying out loud: a card that is only the
                // passage, and a card from the reader's AI that restates one
                // they already have.
                Text(
                    when {
                        draft.aiShortfall != null ->
                            "Check this one — ${draft.aiShortfall}. Edit it, or ask again."
                        draft.usedAi -> "From your AI app. Edit freely."
                        else -> "Straight from the passage. Edit it, or ask your AI for a better one."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                // Offered on every card, including one the AI already wrote:
                // a well-formed summary of the passage is still not the idea
                // behind it, and asking again is how the reader gets that.
                TextButton(
                    onClick = onAskYourAi,
                    contentPadding = PaddingValues(0.dp),
                ) {
                    Text(if (draft.usedAi) "Ask your AI again" else "Draft with your AI")
                }
                Spacer(Modifier.height(4.dp))
                OutlinedTextField(
                    value = front,
                    onValueChange = { front = it },
                    label = { Text("Title / question") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(10.dp))
                OutlinedTextField(
                    value = back,
                    onValueChange = { back = it },
                    label = { Text("Your note (optional)") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(12.dp))
                Surface(
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    shape = MaterialTheme.shapes.small,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        draft.quote,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 5,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(10.dp)
                    )
                }
                if (suggestions.isNotEmpty()) {
                    Spacer(Modifier.height(12.dp))
                    Text(
                        "FILE BEHIND",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Spacer(Modifier.height(2.dp))
                    Box {
                        TextButton(
                            onClick = { filingMenu = true },
                            contentPadding = PaddingValues(0.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            if (fileBehind == null) {
                                Text(
                                    "End of box",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.primary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                            } else {
                                FilingSelectionLabel(
                                    modifier = Modifier.weight(1f),
                                    card = fileBehind!!,
                                    boxCards = boxCards
                                )
                            }
                            Icon(
                                Icons.Outlined.ExpandMore,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        DropdownMenu(
                            expanded = filingMenu,
                            onDismissRequest = { filingMenu = false },
                            modifier = Modifier.heightIn(max = 520.dp)
                        ) {
                            // Every row shows its branch, and working that out
                            // walks the whole box. Built eagerly inside a
                            // scrolling Column, opening this menu measured one
                            // row per card in the box and walked the box once
                            // per row — quadratic work in a single frame, redone
                            // on every keystroke in the search field. A lazy
                            // list builds only the rows on screen, and the shelf
                            // order and the filtered list are computed once per
                            // change instead of once per composition.
                            val inBox = remember(boxCards) { boxCards.filter { it.box == 1 } }
                            val shelf = remember(inBox) { LumenAddress.shelfOrder(inBox) }
                            val browse =
                                remember(shelf, filingSearch) {
                                    val query = filingSearch.trim().lowercase()
                                    shelf.filter { card ->
                                        query.isEmpty() ||
                                            card.indexNumber.lowercase().contains(query) ||
                                            card.front.lowercase().contains(query)
                                    }
                                }
                            LazyColumn(modifier = Modifier.heightIn(max = 480.dp)) {
                                item {
                                    DropdownMenuItem(
                                        text = { Text("End of box") },
                                        onClick = {
                                            fileBehind = null
                                            filingMenu = false
                                        }
                                    )
                                }
                                if (suggestions.isNotEmpty()) {
                                    item {
                                        HorizontalDivider()
                                        MenuHeader("SUGGESTED FOR THIS IDEA")
                                    }
                                    items(suggestions, key = { "suggested-${it.id}" }) { card ->
                                        DropdownMenuItem(
                                            text = { FilingItem(card = card, boxCards = boxCards) },
                                            onClick = {
                                                fileBehind = card
                                                filingMenu = false
                                            }
                                        )
                                    }
                                }
                                if (shelf.isNotEmpty()) {
                                    item {
                                        HorizontalDivider()
                                        MenuHeader("BROWSE ALL LINES")
                                        OutlinedTextField(
                                            value = filingSearch,
                                            onValueChange = { filingSearch = it },
                                            placeholder = { Text("Search address or title…") },
                                            singleLine = true,
                                            textStyle = MaterialTheme.typography.bodyMedium,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 12.dp, vertical = 4.dp)
                                        )
                                    }
                                    items(browse, key = { "browse-${it.id}" }) { card ->
                                        DropdownMenuItem(
                                            text = { FilingItem(card = card, boxCards = boxCards) },
                                            onClick = {
                                                fileBehind = card
                                                filingMenu = false
                                            }
                                        )
                                    }
                                    if (browse.isEmpty()) {
                                        item {
                                            Text(
                                                "No note in the box matches that search.",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.padding(16.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onSave(front, back, fileBehind?.indexNumber) },
                enabled = front.isNotBlank()
            ) {
                Text("Save card")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Discard") }
        }
    )
}

/**
 * The selected filing target inside the picker: the card's address threaded
 * through its branch (21 → 21a → 21a1) and its front. Reads like branching a
 * Luhmann line, not choosing a bare address.
 */
@Composable
private fun FilingSelectionLabel(
    modifier: Modifier = Modifier,
    card: LumenCardEntity,
    boxCards: List<LumenCardEntity>
) {
    Column(modifier) {
        FilingTargetText(card = card, boxCards = boxCards)
    }
}

/**
 * One candidate in the File-behind menu: the front line, with the address
 * branch it belongs to shown underneath so the user sees which line they'd
 * continue.
 */
@Composable
private fun FilingItem(card: LumenCardEntity, boxCards: List<LumenCardEntity>) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                card.front,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            Spacer(Modifier.width(8.dp))
            Text(
                card.indexNumber,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
        Spacer(Modifier.height(2.dp))
        ThreadPathText(address = card.indexNumber, boxCards = boxCards)
    }
}

/**
 * Renders the target label inside the picker button: the address line and the
 * front, both clipped to a single line.
 */
@Composable
private fun FilingTargetText(card: LumenCardEntity, boxCards: List<LumenCardEntity>) {
    val path =
        remember(card.indexNumber, boxCards) {
            LumenAddress.threadPath(card.indexNumber, boxCards)
        }
    Column {
        Text(
            path.map { it.first }.joinToString(" → "),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.primary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            card.front,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.primary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

/** Muted "in {branch}" breadcrumb under a candidate's front in the menu. */
@Composable
private fun ThreadPathText(address: String, boxCards: List<LumenCardEntity>) {
    // Walking the branch indexes the whole box, so it is done once per row
    // rather than on every recomposition of that row.
    val ancestors =
        remember(address, boxCards) { LumenAddress.threadPath(address, boxCards).dropLast(1) }
    Text(
        text = if (ancestors.isEmpty()) {
            "new main line — ${LumenAddress.relativePart(address)}"
        } else {
            buildString {
                append("continues ")
                append(ancestors.joinToString(" → ") { "${it.first}: ${it.second}" })
            }
        },
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis
    )
}

/**
 * Asks, once, whether the app may say something when cards fall due.
 *
 * WHY HERE AND NOT AT FIRST LAUNCH
 *
 * At a cold first launch the request is a system dialog about a feature the
 * reader has no cards for, and the honest answer to it is "no idea". Asked
 * immediately after they have answered their first question, it is obviously
 * about the thing they just did — and there is now a real card with a real
 * date on it, which is the only argument the dialog has.
 *
 * Quantum Country makes you register at the first review area for the same
 * reason, and it is not incidental to how well it works: without a way to
 * reach you, the second review simply never happens.
 *
 * RENDERS NOTHING
 *
 * It exists for its launcher and its effect. Below API 33 there is no
 * permission to ask for, so the grant is reported straight back.
 */
@Composable
private fun ReviewPermissionRequest(
    ask: Boolean,
    onAnswered: (Boolean) -> Unit,
) {
    val context = LocalContext.current
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { granted -> onAnswered(granted) }

    LaunchedEffect(ask) {
        if (!ask) return@LaunchedEffect
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            onAnswered(true)
            return@LaunchedEffect
        }
        val already = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS,
        ) == PackageManager.PERMISSION_GRANTED
        if (already) onAnswered(true) else launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
    }
}

/** This sitting's pace carried to the end of the book, for Reading stats. */
private fun estimatedTimeLeft(progress: Float, creditedSeconds: Long): String? {
    if (creditedSeconds < 60L || progress <= 0.01f || progress >= 0.995f) return null
    val speed = progress / creditedSeconds.toFloat().coerceAtLeast(1f)
    val remainingSeconds = ((1f - progress) / speed).toLong()
    return when {
        remainingSeconds < 60L -> "~${remainingSeconds}s left"
        remainingSeconds < 3600L -> "~${remainingSeconds / 60}m left"
        else -> "~${remainingSeconds / 3600}h ${(remainingSeconds % 3600) / 60}m left"
    }
}
