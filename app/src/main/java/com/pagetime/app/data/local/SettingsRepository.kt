package com.pagetime.app.data.local

import android.content.Context
import android.content.res.Configuration
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import com.pagetime.app.data.LumenCapture
import com.pagetime.app.data.learning.CardDensity
import com.pagetime.app.data.learning.CardNudge
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.pagetime.app.data.review.CardTextSize
import com.pagetime.app.data.review.SchedulingPolicy
import com.pagetime.app.data.review.Steps
import com.pagetime.app.blocker.BlockEnforcementPolicy
import com.pagetime.app.blocker.AppAllowlist
import com.pagetime.app.blocker.AppMode
import com.pagetime.app.blocker.SiteMode
import com.pagetime.app.data.learning.SpanMarker
import com.pagetime.app.data.learning.SpanPoint
import com.pagetime.app.domain.EmergencyUnlock
import com.pagetime.app.domain.GateState
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "settings")

data class Settings(
    val browseBalanceSeconds: Long = 0,
    /** Browse seconds earned per 1 second of reading. */
    val ratio: Double = 1.0,
    /**
     * Which direction site rules work in — see [SiteMode]. Defaults to the
     * original blocklist behaviour, so nothing changes for a reader who
     * never visits the toggle.
     */
    val siteMode: SiteMode = SiteMode.BLOCKLIST,
    /**
     * When the current allowlist's one-time free-setup window closes (0 =
     * none active) — see [SiteMode.ALLOWLIST_SETUP_GRACE_MILLIS]. Set by
     * [SettingsRepository.setSiteMode] on the transition into allowlist
     * mode, nowhere else, so re-reading it never mistakes "still in
     * blocklist mode" for a window that should be running.
     */
    val allowlistSetupGraceUntil: Long = 0,
    /**
     * Whether time spent in a reader-chosen trusted app (e.g. Kindle, picked
     * on [com.pagetime.app.ui.screens.settings.ExternalReadingAppsScreen]) is
     * credited as reading — off by default, since unlike every other reward
     * here it grants credit on trust rather than on something PageTime can
     * itself verify. See [com.pagetime.app.data.usage.ExternalReadingTracker]
     * and [com.pagetime.app.domain.ExternalReadingCredit].
     */
    val externalReadingEnabled: Boolean = false,
    /**
     * The most external-reading credit (already discounted by
     * [com.pagetime.app.domain.ExternalReadingCredit]) that can be banked per
     * day — see [com.pagetime.app.domain.BalanceManager.earnFromExternalReading].
     * Bounds what a phone merely left open on a trusted app can cost.
     */
    val externalReadingDailyCapSeconds: Long = DEFAULT_EXTERNAL_READING_CAP_SECONDS,
    val totalReadingSeconds: Long = 0,
    /** Wall-clock time (epoch millis) until the temporary "block paused" grace ends (0 = none). */
    val quickDisableUntil: Long = 0,
    /** Wall-clock time (epoch millis) until the non-cancellable hard lock ends (0 = none). */
    val hardLockUntil: Long = 0,
    /** The one app an emergency unlock is currently covering, if any. */
    val emergencyPackage: String? = null,
    /** When that unlock expires (epoch millis); 0 = none. */
    val emergencyUntil: Long = 0,
    /** When the recent emergency unlocks were spent, newest first. */
    val emergencyUses: List<Long> = emptyList(),
    /**
     * Whether blocked apps are governed by the daily reading lock rather than
     * the browse balance.
     *
     * Off by default, including for readers upgrading into it: switching
     * someone into a lock without their say-so would shut them out of their
     * phone on the strength of an app update.
     */
    val gateEnabled: Boolean = false,
    /** When the cooling-off finishes and the lock switches off; 0 = not winding down. */
    val gateDisableAt: Long = 0,
    /** Reading needed each lock day before blocked apps open. */
    val dailyTargetSeconds: Long = GateState.DEFAULT_DAILY_TARGET_SECONDS,
    /**
     * Reading counted on [readTodayLockDay]. Only meaningful for that day —
     * read it through [com.pagetime.app.domain.LockDay.readToday], which
     * treats any other day's tally as zero.
     */
    val readTodaySeconds: Long = 0,
    /** The lock day ([com.pagetime.app.domain.LockDay.of]) [readTodaySeconds] belongs to. */
    val readTodayLockDay: Long = 0,
    /** Use of blocked apps allowed after the day's reading, in seconds; 0 = until the day resets. */
    val appAllowanceSeconds: Long = 0,
    /** Seconds of that allowance used on [usedTodayLockDay]. */
    val usedTodaySeconds: Long = 0,
    val usedTodayLockDay: Long = 0,
    /** The hour (0-23) the lock's day starts at. */
    val lockResetHour: Int = com.pagetime.app.domain.LockDay.RESET_HOUR,
    /** Seconds of reading each answered flashcard counts as toward the day's target; 0 = none. */
    val cardCreditSeconds: Long = DEFAULT_CARD_CREDIT_SECONDS,
    /** Which direction app rules work in — see [AppMode]. */
    val appMode: AppMode = AppMode.BLOCKLIST,
    /** Apps allowed in [AppMode.ALLOWLIST], at most [AppAllowlist.MAX_APPS]. */
    val allowedApps: Set<String> = emptySet(),
    /** When the app allowlist's one-time free-setup window closes (0 = none). */
    val appAllowlistSetupGraceUntil: Long = 0,
    /** Whether the slip box shows newcomer help / confirmations before card actions. */
    val helpEnabled: Boolean = true,
)

/** User-tunable reading comfort settings, applied to both plain-text and EPUB books. */
/**
 * The most credit reading in other apps (Kindle and the like) can earn in a
 * day, unless the reader sets another figure: twenty minutes, so it can cover
 * part of a day's target but never all of it. Those apps cannot be watched for
 * page turns, so what they can pay is bounded rather than verified. It was an
 * hour. A figure the reader has already saved is left as it is.
 */
const val DEFAULT_EXTERNAL_READING_CAP_SECONDS = 1_200L

/**
 * What answering one flashcard counts as, toward the day's reading, unless the
 * reader sets another figure. About the time a card takes to answer with
 * thought, so reviewing is credited as the time it is and not as a bonus.
 */
const val DEFAULT_CARD_CREDIT_SECONDS = 15L

/** A minute a card: past this, answering cards would outpace reading. */
const val MAX_CARD_CREDIT_SECONDS = 60L

/** Line spacing of a printed book: close enough to read as a block, open enough not to crowd. */
const val DEFAULT_LINE_HEIGHT = 1.35f

data class ReaderSettings(
    val fontSizeSp: Float = 18f,
    val lineHeight: Float = DEFAULT_LINE_HEIGHT,
    /** "serif", "sans", "literata", or "mono" */
    val fontFamily: String = "serif",
    /**
     * "paper", "light", "sepia", "dark", or "night".
     *
     * The stored value is the reader's own choice; when they have never made
     * one, the repository resolves it from the system's light/dark setting
     * rather than defaulting to a white page — see
     * [SettingsRepository.readerSettings]. The default here is only what a
     * value that never went through the repository looks like.
     */
    val theme: String = "paper",
    val marginDp: Float = 20f,
    /** "justify" or "left" — how both plain-text and EPUB pages align body copy. */
    val alignment: String = "justify",
    /** "off", "subtle", or "active" EPUB concept markers. */
    val conceptHints: String = "subtle",
    /** 0.15..1.0 overrides the window brightness; null means use the system setting. */
    val brightness: Float? = null,
    /**
     * How much amber sits over the page, 0..1.
     *
     * Paper indoors is lit by something warm; screens ship at about 6500K,
     * which is daylight. A little amber is most of what separates "a page
     * under a lamp" from "a monitor".
     */
    val warmth: Float = 0f,
    /**
     * Extra dimming beyond the system minimum, 0..1.
     *
     * Android's lowest backlight is still too bright to read against in a dark
     * room, and no app can lower the backlight past it. What an app CAN do is
     * lay a black veil over its own window, which is what this is. It is the
     * single most effective thing available for making a screen stop reading
     * as a light source at night.
     */
    val nightDim: Float = 0f,
    /**
     * Volume down turns forward, volume up turns back.
     *
     * Off by default: the volume keys belong to the system until the reader is
     * told otherwise, and someone who never opens the appearance sheet should
     * never discover their volume buttons doing something else.
     */
    val volumeKeysTurnPages: Boolean = false,
    /**
     * The page follows the room: the light sensor sets brightness, warmth and
     * dimming together, as paper takes whatever light falls on it. While on,
     * [brightness], [warmth] and [nightDim] are kept but not used. See RoomLight.
     */
    val roomLight: Boolean = false,
    /** With [roomLight]: -1 darker to +1 brighter than the room suggests. */
    val roomNudge: Float = 0f,
    /** Faint paper grain over the page, 0 (off) to 1. See PaperGrain. */
    val paperTexture: Float = 0f,
    /** Book page look: the title as a running head and a shadow at the spine. */
    val bookLayout: Boolean = false,
    /**
     * How heavy the body text is: 400 regular, 500 medium, 600 semibold.
     * Thin serif type on a dimmed phone screen reads grey; a step heavier
     * reads printed, as Kobo's font weight setting does. See readerTextStyle.
     */
    val textWeight: Int = 400,
) {
    companion object {
        /**
         * The densest the night veil may ever be.
         *
         * It is drawn OVER the page, so a value near 1 renders a black
         * rectangle with the text invisible beneath it — and the slider that
         * would undo it is behind that same rectangle. One constant, used by
         * both the clamp and the slider's range, so the two cannot drift.
         */
        const val MAX_NIGHT_DIM = 0.8f
    }
}

internal fun ReaderSettings.normalized(): ReaderSettings = copy(
    fontSizeSp = fontSizeSp.coerceIn(12f, 32f),
    lineHeight = lineHeight.coerceIn(1.0f, 2.2f),
    fontFamily = fontFamily.takeIf { it in setOf("serif", "sans", "literata", "mono") } ?: "serif",
    theme = theme.takeIf { it in setOf("paper", "light", "sepia", "dark", "night") } ?: "paper",
    marginDp = marginDp.coerceIn(8f, 48f),
    warmth = warmth.coerceIn(0f, 1f),
    // Capped well short of 1: a veil dense enough to hide the text would look
    // exactly like a broken screen, and there would be no way to find the
    // control to undo it.
    nightDim = nightDim.coerceIn(0f, ReaderSettings.MAX_NIGHT_DIM),
    alignment = if (alignment == "justify") "justify" else "left",
    conceptHints = conceptHints.takeIf { it in setOf("off", "subtle", "active") } ?: "subtle",
    brightness = brightness?.coerceIn(0.15f, 1f),
    roomNudge = roomNudge.coerceIn(-1f, 1f),
    paperTexture = paperTexture.coerceIn(0f, 1f),
    textWeight = textWeight.takeIf { it in setOf(400, 500, 600) } ?: 400,
)

data class PendingReaderSource(val locatorJson: String?, val fraction: Float?)

data class LearningCheckpoint(val locatorJson: String?, val textOffset: Int?, val fraction: Float?)

data class MapMoment(
    val bookId: String,
    val chapterIndex: Int,
    val conceptCount: Int,
    val relationshipCount: Int,
    val featuredConcept: String?,
    val featuredRelationship: String?,
    val createdAt: Long
)

/**
 * The Library screen's one daily, dismissible book suggestion — see
 * [com.pagetime.app.data.LibrarianSuggester]. [shownEpochDay] is what makes
 * it daily rather than permanent: a new day with a different
 * [shownEpochDay] means [com.pagetime.app.data.LibrarianPicks.needsRefresh]
 * is true again, and [dismissed] resets the moment a fresh one is saved.
 */
data class LibrarianSuggestion(
    val bookId: String,
    val message: String,
    val shownEpochDay: Long,
    val dismissed: Boolean
)

class SettingsRepository(private val context: Context) {

    private val securePreferences by lazy {
        runCatching { createSecurePreferences() }
            .getOrElse {
                // Android can invalidate the keystore after restore or a security
                // update. Recover only the encrypted AI-preferences file; never
                // touch Room, books, progress, or learning history.
                context.deleteSharedPreferences(SECURE_PREFERENCES_NAME)
                createSecurePreferences()
            }
    }

    private fun createSecurePreferences(): android.content.SharedPreferences {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        return EncryptedSharedPreferences.create(
            context,
            SECURE_PREFERENCES_NAME,
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }

    private object Keys {
        val BALANCE = longPreferencesKey("browse_balance_seconds")
        val RATIO = doublePreferencesKey("ratio")
        val SITE_MODE = stringPreferencesKey("site_mode")
        val ALLOWLIST_SETUP_GRACE_UNTIL = longPreferencesKey("allowlist_setup_grace_until")
        val EXTERNAL_READING_ENABLED = booleanPreferencesKey("external_reading_enabled")
        val EXTERNAL_READING_DAILY_CAP = longPreferencesKey("external_reading_daily_cap_seconds")
        val EXTERNAL_READING_EARNED_TODAY = longPreferencesKey("external_reading_earned_today_seconds")
        val EXTERNAL_READING_EARNED_EPOCH_DAY = longPreferencesKey("external_reading_earned_epoch_day")
        val LAST_EXTERNAL_READING_CHECK_AT = longPreferencesKey("last_external_reading_check_at")
        val TOTAL_READING = longPreferencesKey("total_reading_seconds")
        val AI_ANALYSIS_LEVEL = stringPreferencesKey("ai_analysis_level")
        val QUICK_DISABLE_UNTIL = longPreferencesKey("quick_disable_until")
        val HARD_LOCK_UNTIL = longPreferencesKey("hard_lock_until")
        val EMERGENCY_PACKAGE = stringPreferencesKey("emergency_unlock_package")
        val EMERGENCY_UNTIL = longPreferencesKey("emergency_unlock_until")
        val EMERGENCY_USES = stringPreferencesKey("emergency_unlock_uses")
        val GATE_ENABLED = booleanPreferencesKey("access_gate_enabled")
        val GATE_DISABLE_AT = longPreferencesKey("access_gate_disable_at")
        // The session gate's keys (reading credit, session time, session cost
        // and length) are no longer read; stale values on upgraded installs
        // are inert and are removed when a wind-down settles.
        val LEGACY_SESSION_KEYS = listOf(
            longPreferencesKey("access_gate_reading_credit_seconds"),
            longPreferencesKey("access_gate_session_seconds_remaining"),
            longPreferencesKey("access_gate_session_cost_seconds"),
            longPreferencesKey("access_gate_session_length_seconds"),
        )
        val DAILY_TARGET = longPreferencesKey("reading_lock_daily_target_seconds")
        val READ_TODAY = longPreferencesKey("reading_lock_read_today_seconds")
        val READ_TODAY_DAY = longPreferencesKey("reading_lock_read_today_day")
        val APP_ALLOWANCE = longPreferencesKey("reading_lock_app_allowance_seconds")
        val USED_TODAY = longPreferencesKey("reading_lock_used_today_seconds")
        val USED_TODAY_DAY = longPreferencesKey("reading_lock_used_today_day")
        val LOCK_RESET_HOUR = intPreferencesKey("reading_lock_reset_hour")
        val CARD_CREDIT = longPreferencesKey("card_review_credit_seconds")
        val APP_MODE = stringPreferencesKey("app_mode")
        val ALLOWED_APPS = stringSetPreferencesKey("allowed_apps")
        val APP_ALLOWLIST_SETUP_GRACE_UNTIL = longPreferencesKey("app_allowlist_setup_grace_until")
        val METHOD_HELP_ENABLED = booleanPreferencesKey("method_help_enabled")
        val LUMEN_PROMPT = stringPreferencesKey("lumen_prompt_template")
        val CHAPTER_PROMPT = stringPreferencesKey("chapter_prompt_template")
        val LUMEN_CAPTURE_CHARS = intPreferencesKey("lumen_capture_chars")
        val CARD_DENSITY = stringPreferencesKey("card_density")
        val CARD_NUDGE_ENABLED = booleanPreferencesKey("card_nudge_enabled")
        val READER_SHOW_COUNTDOWN = booleanPreferencesKey("reader_show_countdown")
        val OPEN_ON_BOOK = booleanPreferencesKey("open_on_current_book")
        val CHAPTER_RECALL = booleanPreferencesKey("chapter_recall_enabled")
        val AI_APP_PACKAGE = stringPreferencesKey("ai_app_package")
        val AI_APP_CLASS = stringPreferencesKey("ai_app_class")
        val CARD_NUDGE_EVERY = intPreferencesKey("card_nudge_every_words")

        val REVIEW_REMINDERS = booleanPreferencesKey("review_reminders_enabled")
        val REVIEW_REMINDERS_SNOOZED_UNTIL = longPreferencesKey("review_reminders_snoozed_until")
        val REVIEW_REMINDERS_ASKED = booleanPreferencesKey("review_reminders_permission_asked")
        val REVIEW_REMINDER_LAST_SENT = longPreferencesKey("review_reminder_last_sent")
        val REVIEW_REMINDER_STREAK = intPreferencesKey("review_reminder_streak")


        val PDF_DARK = booleanPreferencesKey("pdf_reader_dark")

        /** Small/medium/large review card text; see [CardTextSize]. */
        val CARD_TEXT_SIZE = stringPreferencesKey("review_card_text_size")

        // Anki's deck options, in the subset FSRS leaves standing; see
        // [SchedulingPolicy]. Steps are stored in Anki's own syntax ("10m",
        // "1m 10m 1d") and the empty string is a real value meaning no steps.
        val LEARNING_STEPS = stringPreferencesKey("scheduler_learning_steps")
        val RELEARNING_STEPS = stringPreferencesKey("scheduler_relearning_steps")
        val MINIMUM_INTERVAL_DAYS = intPreferencesKey("scheduler_minimum_interval_days")
        val MAXIMUM_INTERVAL_DAYS = intPreferencesKey("scheduler_maximum_interval_days")
        val DESIRED_RETENTION = floatPreferencesKey("scheduler_desired_retention")
        val FUZZING_ENABLED = booleanPreferencesKey("scheduler_fuzzing_enabled")

        val READER_WARMTH = floatPreferencesKey("reader_warmth")
        val READER_NIGHT_DIM = floatPreferencesKey("reader_night_dim")
        val READER_VOLUME_KEYS = booleanPreferencesKey("reader_volume_keys_turn_pages")
        val READER_ROOM_LIGHT = booleanPreferencesKey("reader_room_light")
        val READER_ROOM_NUDGE = floatPreferencesKey("reader_room_nudge")
        val READER_PAPER_TEXTURE = floatPreferencesKey("reader_paper_texture")
        val READER_BOOK_LAYOUT = booleanPreferencesKey("reader_book_layout")
        val READER_TEXT_WEIGHT = intPreferencesKey("reader_text_weight")

        val FONT_SIZE = floatPreferencesKey("reader_font_size")
        val LINE_HEIGHT = floatPreferencesKey("reader_line_height")
        val BOOK_SPACING_APPLIED = booleanPreferencesKey("reader_book_spacing_applied")
        val FONT_FAMILY = stringPreferencesKey("reader_font_family")
        val THEME = stringPreferencesKey("reader_theme")
        val MARGIN = floatPreferencesKey("reader_margin")
        val ALIGNMENT = stringPreferencesKey("reader_alignment")
        val CONCEPT_HINTS = stringPreferencesKey("reader_concept_hints")
        val BRIGHTNESS = floatPreferencesKey("reader_brightness")

        /** Id of the book whose position was saved most recently — drives "continue reading". */
        val LAST_READ_BOOK = stringPreferencesKey("last_read_book_id")
        val CHECKPOINT_LOCATOR = stringPreferencesKey("learning_checkpoint_locator")
        val CHECKPOINT_OFFSET = intPreferencesKey("learning_checkpoint_offset")
        val CHECKPOINT_FRACTION = floatPreferencesKey("learning_checkpoint_fraction")

        /** Wall-clock time of the last UsageStats reconciliation sweep (0 = never). */
        val LAST_USAGE_RECONCILE = longPreferencesKey("last_usage_reconcile_at")

        val MAP_MOMENT_BOOK = stringPreferencesKey("map_moment_book")
        val MAP_MOMENT_CHAPTER = intPreferencesKey("map_moment_chapter")
        val MAP_MOMENT_CONCEPTS = intPreferencesKey("map_moment_concepts")
        val MAP_MOMENT_RELATIONSHIPS = intPreferencesKey("map_moment_relationships")
        val MAP_MOMENT_FEATURED_CONCEPT = stringPreferencesKey("map_moment_featured_concept")
        val MAP_MOMENT_FEATURED_RELATIONSHIP = stringPreferencesKey("map_moment_featured_relationship")
        val MAP_MOMENT_CREATED_AT = longPreferencesKey("map_moment_created_at")

        val LIBRARIAN_BOOK_ID = stringPreferencesKey("librarian_book_id")
        val LIBRARIAN_MESSAGE = stringPreferencesKey("librarian_message")
        val LIBRARIAN_SHOWN_EPOCH_DAY = longPreferencesKey("librarian_shown_epoch_day")
        val LIBRARIAN_DISMISSED = booleanPreferencesKey("librarian_dismissed")
    }

    private companion object {
        const val SECURE_PREFERENCES_NAME = "secure_settings"
    }

    private object SecureKeys {
        const val GEMINI_API_KEY = "gemini_api_key"
        const val GEMINI_MODEL = "gemini_model"
    }

    /**
     * Erases what the removed AI features left behind: the Gemini API key the
     * reader typed in, and the model they picked.
     *
     * The key is a secret that opens an account the reader pays for, so it is
     * not left sitting in encrypted storage for a feature that no longer
     * exists. Safe to call every launch; once gone there is nothing to remove.
     */
    fun forgetRetiredAiSettings() {
        runCatching {
            securePreferences.edit()
                .remove(SecureKeys.GEMINI_API_KEY)
                .remove(SecureKeys.GEMINI_MODEL)
                .apply()
        }
    }

    /**
     * Moves the reader to book line spacing, once.
     *
     * The page was redrawn to read like a printed book, and the looser spacings
     * this app used to default to are most of what made it look unlike one.
     * Done a single time so that a reader who then picks a looser spacing in
     * Appearance keeps it.
     */
    suspend fun applyBookSpacingOnce() {
        context.dataStore.edit { p ->
            if (p[Keys.BOOK_SPACING_APPLIED] == true) return@edit
            p[Keys.BOOK_SPACING_APPLIED] = true
            val current = p[Keys.LINE_HEIGHT]
            if (current == null || current > DEFAULT_LINE_HEIGHT) p[Keys.LINE_HEIGHT] = DEFAULT_LINE_HEIGHT
        }
    }

    /** The book to resume on re-entry; null until the user has read something. */
    suspend fun lastReadBookId(): String? {
        val id = context.dataStore.data.first()[Keys.LAST_READ_BOOK]
        return id?.takeIf { it.isNotBlank() }
    }

    /** Reactive form of [lastReadBookId], for UI that should update the moment a new book is opened. */
    val observeLastReadBookId: Flow<String?> =
        context.dataStore.data.map { it[Keys.LAST_READ_BOOK]?.takeIf { id -> id.isNotBlank() } }

    suspend fun setLastReadBookId(id: String) {
        context.dataStore.edit { it[Keys.LAST_READ_BOOK] = id }
    }

    val lastMapMoment: Flow<MapMoment?> = context.dataStore.data.map { p ->
        val bookId = p[Keys.MAP_MOMENT_BOOK] ?: return@map null
        MapMoment(
            bookId = bookId,
            chapterIndex = p[Keys.MAP_MOMENT_CHAPTER] ?: 0,
            conceptCount = p[Keys.MAP_MOMENT_CONCEPTS] ?: 0,
            relationshipCount = p[Keys.MAP_MOMENT_RELATIONSHIPS] ?: 0,
            featuredConcept = p[Keys.MAP_MOMENT_FEATURED_CONCEPT],
            featuredRelationship = p[Keys.MAP_MOMENT_FEATURED_RELATIONSHIP],
            createdAt = p[Keys.MAP_MOMENT_CREATED_AT] ?: 0L
        )
    }

    suspend fun saveMapMoment(moment: MapMoment) {
        context.dataStore.edit {
            it[Keys.MAP_MOMENT_BOOK] = moment.bookId
            it[Keys.MAP_MOMENT_CHAPTER] = moment.chapterIndex
            it[Keys.MAP_MOMENT_CONCEPTS] = moment.conceptCount
            it[Keys.MAP_MOMENT_RELATIONSHIPS] = moment.relationshipCount
            it.remove(Keys.MAP_MOMENT_FEATURED_CONCEPT)
            it.remove(Keys.MAP_MOMENT_FEATURED_RELATIONSHIP)
            moment.featuredConcept?.let { value -> it[Keys.MAP_MOMENT_FEATURED_CONCEPT] = value }
            moment.featuredRelationship?.let { value -> it[Keys.MAP_MOMENT_FEATURED_RELATIONSHIP] = value }
            it[Keys.MAP_MOMENT_CREATED_AT] = moment.createdAt
        }
    }

    val librarianSuggestion: Flow<LibrarianSuggestion?> = context.dataStore.data.map { p ->
        val bookId = p[Keys.LIBRARIAN_BOOK_ID] ?: return@map null
        LibrarianSuggestion(
            bookId = bookId,
            message = p[Keys.LIBRARIAN_MESSAGE] ?: return@map null,
            shownEpochDay = p[Keys.LIBRARIAN_SHOWN_EPOCH_DAY] ?: 0L,
            dismissed = p[Keys.LIBRARIAN_DISMISSED] ?: false
        )
    }

    suspend fun currentLibrarianSuggestion(): LibrarianSuggestion? = librarianSuggestion.first()

    /** Replaces the day's suggestion outright — always undismissed, since it's new. */
    suspend fun saveLibrarianSuggestion(bookId: String, message: String, epochDay: Long) {
        context.dataStore.edit {
            it[Keys.LIBRARIAN_BOOK_ID] = bookId
            it[Keys.LIBRARIAN_MESSAGE] = message
            it[Keys.LIBRARIAN_SHOWN_EPOCH_DAY] = epochDay
            it[Keys.LIBRARIAN_DISMISSED] = false
        }
    }

    suspend fun dismissLibrarianSuggestion() {
        context.dataStore.edit { it[Keys.LIBRARIAN_DISMISSED] = true }
    }

    /** Nothing was worth suggesting today (empty library, or nothing near-done or unopened). */
    suspend fun clearLibrarianSuggestion() {
        context.dataStore.edit {
            it.remove(Keys.LIBRARIAN_BOOK_ID)
            it.remove(Keys.LIBRARIAN_MESSAGE)
            it.remove(Keys.LIBRARIAN_SHOWN_EPOCH_DAY)
            it.remove(Keys.LIBRARIAN_DISMISSED)
        }
    }

    /** Exact reading position of a book as a Readium Locator JSON string. */
    suspend fun savedLocator(bookId: String): String? {
        val json = context.dataStore.data.first()[locatorKey(bookId)]
        return json?.takeIf { it.isNotBlank() }
    }

    suspend fun saveLocator(bookId: String, json: String) {
        context.dataStore.edit { it[locatorKey(bookId)] = json }
    }

    suspend fun savedTextOffset(bookId: String): Int? =
        context.dataStore.data.first()[textOffsetKey(bookId)]

    suspend fun saveTextOffset(bookId: String, offset: Int) {
        context.dataStore.edit { it[textOffsetKey(bookId)] = offset.coerceAtLeast(0) }
    }

    private fun textOffsetKey(bookId: String) =
        intPreferencesKey("text_offset_$bookId")

    private fun pdfPageKey(bookId: String) = intPreferencesKey("pdf_page_$bookId")

    suspend fun savePdfPage(bookId: String, page: Int) {
        context.dataStore.edit { it[pdfPageKey(bookId)] = page }
    }

    suspend fun getPdfPage(bookId: String): Int =
        context.dataStore.data.first()[pdfPageKey(bookId)] ?: 0

    /**
     * The page theme the PDF reader was last left in, or null if never chosen.
     *
     * Null is a real answer and not the same as false: it means "follow the
     * system", which is what lets the reader open dark at night without
     * overriding someone who deliberately chose a white page in the daytime.
     */
    suspend fun pdfDarkMode(): Boolean? = context.dataStore.data.first()[Keys.PDF_DARK]

    suspend fun setPdfDarkMode(dark: Boolean) {
        context.dataStore.edit { it[Keys.PDF_DARK] = dark }
    }

    private fun locatorKey(bookId: String) =
        stringPreferencesKey("locator_$bookId")

    private fun bookmarkLocatorKey(bookId: String) =
        stringPreferencesKey("bookmark_locator_$bookId")

    private fun bookmarkScrollKey(bookId: String) =
        floatPreferencesKey("bookmark_scroll_$bookId")

    private fun spanMarkerKey(bookId: String) =
        stringPreferencesKey("card_span_marker_$bookId")

    private val ankiSendSinceKey = androidx.datastore.preferences.core.longPreferencesKey("anki_send_since")
    private val ankiSentKey = stringPreferencesKey("anki_sent_card_ids")

    /** When sending new cards to Anki was switched on (epoch ms); 0 when it is off. */
    val ankiSendSince: Flow<Long> = context.dataStore.data.map { it[ankiSendSinceKey] ?: 0L }

    suspend fun setAnkiSendSince(millis: Long) {
        context.dataStore.edit { it[ankiSendSinceKey] = millis }
    }

    /** The ids of cards already sent to Anki, comma-separated. */
    val ankiSentIds: Flow<String?> = context.dataStore.data.map { it[ankiSentKey] }

    suspend fun setAnkiSentIds(raw: String) {
        context.dataStore.edit { it[ankiSentKey] = raw }
    }

    private val talkWaitingKey = stringPreferencesKey("talk_waiting")
    private val talkModeKey = stringPreferencesKey("talk_offer_mode")
    private val talkDeclinesKey = androidx.datastore.preferences.core.intPreferencesKey("talk_declined_in_row")
    private val talkPausedDayKey = androidx.datastore.preferences.core.longPreferencesKey("talk_paused_day")

    /** Finished chapters waiting to be talked through, as [com.pagetime.app.data.talk.TalkQueue.encode] writes them. */
    val talkWaiting: Flow<String?> = context.dataStore.data.map { it[talkWaitingKey] }

    suspend fun setTalkWaiting(json: String) {
        context.dataStore.edit { it[talkWaitingKey] = json }
    }

    /** How pushy the "talk it through" offers are. */
    val talkOfferMode: Flow<com.pagetime.app.data.talk.TalkQueue.Mode> = context.dataStore.data.map { p ->
        runCatching { com.pagetime.app.data.talk.TalkQueue.Mode.valueOf(p[talkModeKey].orEmpty()) }
            .getOrDefault(com.pagetime.app.data.talk.TalkQueue.Mode.AT_CHAPTER_ENDS)
    }

    suspend fun setTalkOfferMode(mode: com.pagetime.app.data.talk.TalkQueue.Mode) {
        context.dataStore.edit { it[talkModeKey] = mode.name }
    }

    /** Offers declined in a row, and the day the cards are paused on (0 for none). */
    suspend fun talkDeclines(): Pair<Int, Long> {
        val p = context.dataStore.data.first()
        return (p[talkDeclinesKey] ?: 0) to (p[talkPausedDayKey] ?: 0L)
    }

    suspend fun setTalkDeclines(count: Int, pausedDay: Long) {
        context.dataStore.edit {
            it[talkDeclinesKey] = count
            it[talkPausedDayKey] = pausedDay
        }
    }

    private fun talkPendingKey(bookId: String) = stringPreferencesKey("talk_pending_$bookId")

    /** A "talk it through" conversation that was sent and not yet answered, as [com.pagetime.app.data.talk.TalkItThrough.encode] writes it. */
    suspend fun talkPending(bookId: String): String? =
        context.dataStore.data.first()[talkPendingKey(bookId)]

    suspend fun setTalkPending(bookId: String, json: String?) {
        context.dataStore.edit { p ->
            if (json == null) p.remove(talkPendingKey(bookId)) else p[talkPendingKey(bookId)] = json
        }
    }

    private fun keepReadingOfferedKey(bookId: String) =
        booleanPreferencesKey("keep_reading_offered_$bookId")

    /** Whether the "where next?" offer has already been shown for this book. */
    suspend fun keepReadingOffered(bookId: String): Boolean =
        context.dataStore.data.first()[keepReadingOfferedKey(bookId)] == true

    suspend fun setKeepReadingOffered(bookId: String) {
        context.dataStore.edit { it[keepReadingOfferedKey(bookId)] = true }
    }

    private val keepReadingListKey = stringPreferencesKey("keep_reading_list")

    /** The saved things to read next, as the JSON [com.pagetime.app.data.keepreading.KeepReading] writes. */
    val keepReadingList: Flow<String?> = context.dataStore.data.map { it[keepReadingListKey] }

    suspend fun setKeepReadingList(json: String) {
        context.dataStore.edit { it[keepReadingListKey] = json }
    }

    private fun nextBookOfferedKey(bookId: String) =
        booleanPreferencesKey("next_book_offered_$bookId")

    /** Whether the reader has already been shown what to read next for this book. */
    suspend fun nextBookOffered(bookId: String): Boolean =
        context.dataStore.data.first()[nextBookOfferedKey(bookId)] == true

    suspend fun setNextBookOffered(bookId: String) {
        context.dataStore.edit { it[nextBookOfferedKey(bookId)] = true }
    }

    private fun cardNudgeLaterKey(bookId: String) =
        intPreferencesKey("card_nudge_later_$bookId")

    private fun pendingLocatorKey(bookId: String) =
        stringPreferencesKey("pending_reader_locator_$bookId")

    private fun pendingFractionKey(bookId: String) =
        floatPreferencesKey("pending_reader_fraction_$bookId")

    suspend fun setPendingReaderSource(bookId: String, source: PendingReaderSource) {
        context.dataStore.edit {
            it.remove(pendingLocatorKey(bookId))
            it.remove(pendingFractionKey(bookId))
            source.locatorJson?.let { value -> it[pendingLocatorKey(bookId)] = value }
            source.fraction?.let { value -> it[pendingFractionKey(bookId)] = value.coerceIn(0f, 1f) }
        }
    }

    suspend fun consumePendingReaderSource(bookId: String): PendingReaderSource? {
        var source: PendingReaderSource? = null
        context.dataStore.edit { preferences ->
            val locator = preferences[pendingLocatorKey(bookId)]
            val fraction = preferences[pendingFractionKey(bookId)]
            if (locator != null || fraction != null) {
                source = PendingReaderSource(locator, fraction)
            }
            preferences.remove(pendingLocatorKey(bookId))
            preferences.remove(pendingFractionKey(bookId))
        }
        return source
    }

    suspend fun learningCheckpoint(): LearningCheckpoint? {
        val values = context.dataStore.data.first()
        val locator = values[Keys.CHECKPOINT_LOCATOR]
        val offset = values[Keys.CHECKPOINT_OFFSET]
        val fraction = values[Keys.CHECKPOINT_FRACTION]
        return if (locator != null || offset != null || fraction != null) {
            LearningCheckpoint(locator, offset, fraction)
        } else null
    }

    suspend fun saveLearningCheckpoint(checkpoint: LearningCheckpoint) {
        context.dataStore.edit {
            it.remove(Keys.CHECKPOINT_LOCATOR)
            it.remove(Keys.CHECKPOINT_OFFSET)
            it.remove(Keys.CHECKPOINT_FRACTION)
            checkpoint.locatorJson?.let { value -> it[Keys.CHECKPOINT_LOCATOR] = value }
            checkpoint.textOffset?.let { value -> it[Keys.CHECKPOINT_OFFSET] = value.coerceAtLeast(0) }
            checkpoint.fraction?.let { value -> it[Keys.CHECKPOINT_FRACTION] = value.coerceIn(0f, 1f) }
        }
    }

    suspend fun clearLearningCheckpoint() {
        context.dataStore.edit {
            it.remove(Keys.CHECKPOINT_LOCATOR)
            it.remove(Keys.CHECKPOINT_OFFSET)
            it.remove(Keys.CHECKPOINT_FRACTION)
        }
    }

    suspend fun savedBookmarkLocator(bookId: String): String? =
        context.dataStore.data.first()[bookmarkLocatorKey(bookId)]?.takeIf { it.isNotBlank() }

    suspend fun saveBookmarkLocator(bookId: String, json: String) {
        context.dataStore.edit { it[bookmarkLocatorKey(bookId)] = json }
    }

    suspend fun savedBookmarkScroll(bookId: String): Float? =
        context.dataStore.data.first()[bookmarkScrollKey(bookId)]

    suspend fun saveBookmarkScroll(bookId: String, fraction: Float) {
        context.dataStore.edit { it[bookmarkScrollKey(bookId)] = fraction.coerceIn(0f, 1f) }
    }

    /**
     * The explanation waiting for the reader's AI app to mark it, as stored
     * text, or null. One per book: a reader marks one explanation at a time.
     */
    suspend fun pendingExplanation(bookId: String): String? =
        context.dataStore.data.first()[pendingExplanationKey(bookId)]

    /** Stores the pending explanation, or forgets it when [encoded] is null. */
    suspend fun savePendingExplanation(bookId: String, encoded: String?) {
        context.dataStore.edit {
            if (encoded == null) it.remove(pendingExplanationKey(bookId))
            else it[pendingExplanationKey(bookId)] = encoded
        }
    }

    private fun pendingExplanationKey(bookId: String) =
        stringPreferencesKey("pending_explanation_$bookId")

    /** Where this book's next batch of cards starts; null until the book has been opened once. */
    suspend fun spanMarker(bookId: String): SpanMarker? =
        SpanMarker.decode(context.dataStore.data.first()[spanMarkerKey(bookId)])

    suspend fun saveSpanMarker(bookId: String, marker: SpanMarker) {
        context.dataStore.edit { it[spanMarkerKey(bookId)] = marker.encode() }
    }

    /**
     * Sets the start marker only if the book has none, and returns whichever
     * marker is now in force.
     *
     * Opening a book calls this every time, so it must never move a marker
     * that exists: the start persists until cards are made from it, and
     * resetting it on open would silently drop yesterday's reading.
     * Read-and-write in one edit so two quick opens cannot both see "none".
     */
    suspend fun ensureSpanMarker(bookId: String, start: SpanPoint, now: Long): SpanMarker {
        var result: SpanMarker? = null
        context.dataStore.edit { p ->
            val existing = SpanMarker.decode(p[spanMarkerKey(bookId)])
            result = existing ?: SpanMarker(start, now).also { p[spanMarkerKey(bookId)] = it.encode() }
        }
        return checkNotNull(result)
    }

    suspend fun clearBookmark(bookId: String) {
        context.dataStore.edit {
            it.remove(bookmarkLocatorKey(bookId))
            it.remove(bookmarkScrollKey(bookId))
        }
    }

    val settings: Flow<Settings> = context.dataStore.data.map { p ->
        Settings(
            browseBalanceSeconds = p[Keys.BALANCE] ?: 0L,
            ratio = p[Keys.RATIO] ?: 1.0,
            siteMode = SiteMode.fromKey(p[Keys.SITE_MODE]),
            allowlistSetupGraceUntil = p[Keys.ALLOWLIST_SETUP_GRACE_UNTIL] ?: 0L,
            externalReadingEnabled = p[Keys.EXTERNAL_READING_ENABLED] ?: false,
            externalReadingDailyCapSeconds = p[Keys.EXTERNAL_READING_DAILY_CAP] ?: DEFAULT_EXTERNAL_READING_CAP_SECONDS,
            totalReadingSeconds = p[Keys.TOTAL_READING] ?: 0L,
            quickDisableUntil = p[Keys.QUICK_DISABLE_UNTIL] ?: 0L,
            hardLockUntil = p[Keys.HARD_LOCK_UNTIL] ?: 0L,
            emergencyPackage = p[Keys.EMERGENCY_PACKAGE],
            emergencyUntil = p[Keys.EMERGENCY_UNTIL] ?: 0L,
            emergencyUses = EmergencyUnlock.decode(p[Keys.EMERGENCY_USES]),
            gateEnabled = p[Keys.GATE_ENABLED] ?: false,
            gateDisableAt = p[Keys.GATE_DISABLE_AT] ?: 0L,
            dailyTargetSeconds = p[Keys.DAILY_TARGET] ?: GateState.DEFAULT_DAILY_TARGET_SECONDS,
            readTodaySeconds = p[Keys.READ_TODAY] ?: 0L,
            readTodayLockDay = p[Keys.READ_TODAY_DAY] ?: 0L,
            appAllowanceSeconds = (p[Keys.APP_ALLOWANCE] ?: 0L).coerceIn(0L, GateState.MAX_ALLOWANCE_SECONDS),
            usedTodaySeconds = p[Keys.USED_TODAY] ?: 0L,
            usedTodayLockDay = p[Keys.USED_TODAY_DAY] ?: 0L,
            lockResetHour = (p[Keys.LOCK_RESET_HOUR] ?: com.pagetime.app.domain.LockDay.RESET_HOUR).coerceIn(0, 23),
            cardCreditSeconds = (p[Keys.CARD_CREDIT] ?: DEFAULT_CARD_CREDIT_SECONDS).coerceIn(0L, MAX_CARD_CREDIT_SECONDS),
            appMode = AppMode.fromKey(p[Keys.APP_MODE]),
            allowedApps = p[Keys.ALLOWED_APPS] ?: emptySet(),
            appAllowlistSetupGraceUntil = p[Keys.APP_ALLOWLIST_SETUP_GRACE_UNTIL] ?: 0L,
            helpEnabled = p[Keys.METHOD_HELP_ENABLED] ?: true,
        )
    }

    /**
     * The reader's own capture prompt, or null while the built-in one is in
     * use. Stored only when it differs from the default, so an app update that
     * improves the built-in prompt reaches everyone who never tailored theirs.
     */
    suspend fun lumenPromptTemplate(): String? =
        context.dataStore.data.first()[Keys.LUMEN_PROMPT]?.takeIf { it.isNotBlank() }

    /**
     * The reader's own instructions for chapter and PDF flashcards, or null
     * while the built-in ones are in use.
     *
     * Stored only when it differs from the default, for the same reason as the
     * capture prompt: an app update that improves the shipped text should
     * reach everyone who never tailored theirs.
     */
    suspend fun chapterPromptTemplate(): String? =
        context.dataStore.data.first()[Keys.CHAPTER_PROMPT]?.takeIf { it.isNotBlank() }

    suspend fun setChapterPromptTemplate(value: String?) {
        context.dataStore.edit { prefs ->
            if (value.isNullOrBlank()) prefs.remove(Keys.CHAPTER_PROMPT)
            else prefs[Keys.CHAPTER_PROMPT] = value
        }
    }

    /**
     * Whether the app may tell the reader when a sitting is worth having.
     *
     * Defaults to ON, which it did not used to.
     *
     * Off was the cautious choice and it was the wrong one. Spaced repetition
     * that the reader has to remember to open is not spaced repetition; it is
     * a pile of cards ripening in a database that nobody is told about. Every
     * system that actually works — Quantum Country above all — reaches out.
     * Quantum Country makes you register at the first review area precisely so
     * it can email you five days later, because it knows that without that
     * message the second review never happens.
     *
     * The old comment worried about interrupting someone who never asked. That
     * worry is answered by WHEN the permission is requested, not by leaving
     * the feature switched off: nothing is ever posted before the reader has
     * answered their first question, because Android will not let it be, and
     * [remindersPermissionAsked] makes sure the request itself arrives at that
     * moment rather than at a cold first launch. A reader who declines is
     * switched back off and told so plainly in Settings.
     */
    suspend fun reviewReminders(): Boolean =
        context.dataStore.data.first()[Keys.REVIEW_REMINDERS] ?: true

    suspend fun setReviewReminders(value: Boolean) {
        context.dataStore.edit { it[Keys.REVIEW_REMINDERS] = value }
    }

    /**
     * Whether the reader has been asked to allow notifications yet.
     *
     * Separate from the preference above because the two answer different
     * questions: the preference is whether reminders are wanted, this is
     * whether the awkward system dialog has already been spent. Asking twice
     * is not possible on Android anyway — the second request returns denied
     * without showing anything — so an app that does not remember having asked
     * will conclude the reader refused when they never saw the dialog.
     */
    suspend fun remindersPermissionAsked(): Boolean =
        context.dataStore.data.first()[Keys.REVIEW_REMINDERS_ASKED] ?: false

    suspend fun setRemindersPermissionAsked(value: Boolean) {
        context.dataStore.edit { it[Keys.REVIEW_REMINDERS_ASKED] = value }
    }

    /**
     * How large the review card's own text is drawn.
     *
     * A separate Flow rather than a field on [Settings] because it is a reading
     * comfort setting, like [readerSettings], and it is read by a screen that
     * has no other use for the settings bundle.
     */
    val cardTextSize: Flow<CardTextSize> = context.dataStore.data.map { p ->
        CardTextSize.fromKey(p[Keys.CARD_TEXT_SIZE])
    }

    private val writeOwnAnswerKey = booleanPreferencesKey("review_write_own_answer")

    /** Whether the review card asks for the reader's own answer before showing the real one. */
    val reviewWriteOwnAnswer: Flow<Boolean> = context.dataStore.data.map { it[writeOwnAnswerKey] == true }

    suspend fun setReviewWriteOwnAnswer(on: Boolean) {
        context.dataStore.edit { it[writeOwnAnswerKey] = on }
    }

    suspend fun setCardTextSize(size: CardTextSize) {
        context.dataStore.edit { it[Keys.CARD_TEXT_SIZE] = size.key }
    }

    /**
     * How the reader has asked to be scheduled; see [SchedulingPolicy].
     *
     * Read per review rather than captured once at startup, so a change in
     * Settings applies to the next card answered instead of the next launch.
     * The scheduler used to be built once when the app started, which meant a
     * setting could sit on screen looking saved while nothing acted on it.
     */
    val schedulingPolicy: Flow<SchedulingPolicy> = context.dataStore.data.map { p ->
        val defaults = SchedulingPolicy()
        SchedulingPolicy(
            // A stored key that will not parse falls back to the default rather
            // than to an empty list: a corrupt value must not silently switch
            // the reader onto "no steps", which is a real and quite different
            // schedule. Blank is only ever "no steps" when it was stored as
            // blank, by the reader saying so.
            learningSteps = p[Keys.LEARNING_STEPS]?.let(Steps::parse) ?: defaults.learningSteps,
            relearningSteps = p[Keys.RELEARNING_STEPS]?.let(Steps::parse) ?: defaults.relearningSteps,
            minimumIntervalDays = p[Keys.MINIMUM_INTERVAL_DAYS] ?: defaults.minimumIntervalDays,
            maximumIntervalDays = p[Keys.MAXIMUM_INTERVAL_DAYS] ?: defaults.maximumIntervalDays,
            desiredRetention = (p[Keys.DESIRED_RETENTION] ?: defaults.desiredRetention.toFloat())
                .toDouble(),
            fuzzingEnabled = p[Keys.FUZZING_ENABLED] ?: defaults.fuzzingEnabled,
        ).normalised()
    }

    /** The policy as it stands right now, for a caller that is about to schedule something. */
    suspend fun currentSchedulingPolicy(): SchedulingPolicy = schedulingPolicy.first()

    suspend fun setSchedulingPolicy(policy: SchedulingPolicy) {
        val normalised = policy.normalised()
        context.dataStore.edit {
            it[Keys.LEARNING_STEPS] = Steps.format(normalised.learningSteps)
            it[Keys.RELEARNING_STEPS] = Steps.format(normalised.relearningSteps)
            it[Keys.MINIMUM_INTERVAL_DAYS] = normalised.minimumIntervalDays
            it[Keys.MAXIMUM_INTERVAL_DAYS] = normalised.maximumIntervalDays
            it[Keys.DESIRED_RETENTION] = normalised.desiredRetention.toFloat()
            it[Keys.FUZZING_ENABLED] = normalised.fuzzingEnabled
        }
    }

    /** Reminders stay quiet until this instant. Orbit offers the same escape. */
    suspend fun remindersSnoozedUntil(): Long =
        context.dataStore.data.first()[Keys.REVIEW_REMINDERS_SNOOZED_UNTIL] ?: 0L

    suspend fun snoozeReminders(untilMillis: Long) {
        context.dataStore.edit { it[Keys.REVIEW_REMINDERS_SNOOZED_UNTIL] = untilMillis }
    }

    suspend fun lastReminderAt(): Long =
        context.dataStore.data.first()[Keys.REVIEW_REMINDER_LAST_SENT] ?: 0L

    /**
     * How many reminders have gone unanswered in a row.
     *
     * Drives the backoff ladder, and reset to zero the moment the reader
     * actually reviews — the ladder is about being ignored, not about elapsed
     * time.
     */
    suspend fun unansweredReminders(): Int =
        context.dataStore.data.first()[Keys.REVIEW_REMINDER_STREAK] ?: 0

    suspend fun recordReminderSent(atMillis: Long) {
        context.dataStore.edit {
            it[Keys.REVIEW_REMINDER_LAST_SENT] = atMillis
            it[Keys.REVIEW_REMINDER_STREAK] = (it[Keys.REVIEW_REMINDER_STREAK] ?: 0) + 1
        }
    }

    suspend fun clearReminderStreak() {
        context.dataStore.edit { it[Keys.REVIEW_REMINDER_STREAK] = 0 }
    }

    /**
     * How much text a capture hands the model, in characters.
     *
     * A setting rather than a constant because it is the one lever on card
     * quality that has never been measured. The failure the reader keeps
     * seeing is not bad writing — it is bad CHOOSING: a page holds four or
     * five ideas, the prompt asks for "the one that matters most", and a 1B
     * model reliably takes the most obvious event rather than the argument.
     *
     * Shrink the passage to one paragraph and there is nothing left to choose
     * between. The model only has to say the idea in front of it, which is the
     * half it can already do.
     *
     * Whether that actually works is unknown, so the number is exposed instead
     * of guessed. Three prompt rewrites were spent on this problem; none of
     * them tried giving the model less to read.
     */
    suspend fun lumenCaptureChars(): Int =
        context.dataStore.data.first()[Keys.LUMEN_CAPTURE_CHARS]
            ?: LumenCapture.PASSAGE_TARGET_CHARS

    /** How many cards to ask an AI for from a stretch of reading. See [CardDensity]. */
    suspend fun cardDensity(): CardDensity =
        CardDensity.fromKey(context.dataStore.data.first()[Keys.CARD_DENSITY])

    suspend fun setCardDensity(value: CardDensity) {
        context.dataStore.edit { it[Keys.CARD_DENSITY] = value.key }
    }

    /** The app the reader last sent a prompt to (package, activity class); null until they have. */
    suspend fun aiApp(): Pair<String, String>? {
        val p = context.dataStore.data.first()
        val pkg = p[Keys.AI_APP_PACKAGE]?.takeIf { it.isNotBlank() } ?: return null
        val cls = p[Keys.AI_APP_CLASS]?.takeIf { it.isNotBlank() } ?: return null
        return pkg to cls
    }

    suspend fun setAiApp(packageName: String, className: String) {
        context.dataStore.edit {
            it[Keys.AI_APP_PACKAGE] = packageName
            it[Keys.AI_APP_CLASS] = className
        }
    }

    suspend fun forgetAiApp() {
        context.dataStore.edit {
            it.remove(Keys.AI_APP_PACKAGE)
            it.remove(Keys.AI_APP_CLASS)
        }
    }

    /** Whether the reader shows what is left to the day's target beside the clock. On unless turned off. */
    val readerShowCountdown: Flow<Boolean> =
        context.dataStore.data.map { it[Keys.READER_SHOW_COUNTDOWN] ?: true }

    suspend fun setReaderShowCountdown(value: Boolean) {
        context.dataStore.edit { it[Keys.READER_SHOW_COUNTDOWN] = value }
    }

    /** Whether the reader is asked, at the end of a chapter, what it was about. On unless turned off. */
    val chapterRecallEnabled: Flow<Boolean> =
        context.dataStore.data.map { it[Keys.CHAPTER_RECALL] ?: true }

    suspend fun setChapterRecallEnabled(value: Boolean) {
        context.dataStore.edit { it[Keys.CHAPTER_RECALL] = value }
    }

    private fun chapterRecallAskedKey(bookId: String) = stringSetPreferencesKey("chapter_recall_asked_$bookId")

    /** The chapters of this book the reader has already been asked about. */
    suspend fun chapterRecallAsked(bookId: String): Set<Int> =
        (context.dataStore.data.first()[chapterRecallAskedKey(bookId)] ?: emptySet())
            .mapNotNull { it.toIntOrNull() }.toSet()

    suspend fun markChapterRecallAsked(bookId: String, chapter: Int) {
        context.dataStore.edit { p ->
            val key = chapterRecallAskedKey(bookId)
            p[key] = (p[key] ?: emptySet()) + chapter.toString()
        }
    }

    /** Whether opening the app goes straight to the book being read. On unless turned off. */
    val openOnBook: Flow<Boolean> =
        context.dataStore.data.map { it[Keys.OPEN_ON_BOOK] ?: true }

    suspend fun setOpenOnBook(value: Boolean) {
        context.dataStore.edit { it[Keys.OPEN_ON_BOOK] = value }
    }

    /** Whether the reader is offered cards after reading a while. On unless turned off. See [CardNudge]. */
    suspend fun cardNudgeEnabled(): Boolean =
        context.dataStore.data.first()[Keys.CARD_NUDGE_ENABLED] ?: true

    suspend fun setCardNudgeEnabled(value: Boolean) {
        context.dataStore.edit { it[Keys.CARD_NUDGE_ENABLED] = value }
    }

    /** Words read between offers of cards. */
    suspend fun cardNudgeEvery(): Int =
        CardNudge.everyOrDefault(context.dataStore.data.first()[Keys.CARD_NUDGE_EVERY])

    suspend fun setCardNudgeEvery(words: Int) {
        context.dataStore.edit { it[Keys.CARD_NUDGE_EVERY] = CardNudge.everyOrDefault(words) }
    }

    /** The word count at which the reader last put off making cards for this book; zero if never. */
    suspend fun cardNudgeLater(bookId: String): Int =
        context.dataStore.data.first()[cardNudgeLaterKey(bookId)] ?: 0

    suspend fun setCardNudgeLater(bookId: String, words: Int) {
        context.dataStore.edit { it[cardNudgeLaterKey(bookId)] = words }
    }

    suspend fun setLumenCaptureChars(value: Int) {
        context.dataStore.edit { it[Keys.LUMEN_CAPTURE_CHARS] = value }
    }

    suspend fun setLumenPromptTemplate(value: String?) {
        context.dataStore.edit { prefs ->
            if (value.isNullOrBlank()) prefs.remove(Keys.LUMEN_PROMPT) else prefs[Keys.LUMEN_PROMPT] = value
        }
    }

    /** Whether the slip box should explain actions before running them. */
    suspend fun setHelpEnabled(value: Boolean) {
        context.dataStore.edit { it[Keys.METHOD_HELP_ENABLED] = value }
    }

    val aiSettings: Flow<AiSettings> = context.dataStore.data.map { p ->
        AiSettings(analysisLevel = AiAnalysisLevel.fromKey(p[Keys.AI_ANALYSIS_LEVEL]))
    }

    /**
     * The page colour a reader who has never chosen one starts on.
     *
     * This used to be Light unconditionally — a pure white page, on a phone
     * that may well be in dark mode, opened at night. The system's own answer
     * is the right starting point; the appearance sheet is where anyone who
     * disagrees changes it, and that choice is stored and wins from then on.
     */
    private fun defaultReaderTheme(): String = if (isSystemDark()) "dark" else "paper"

    private fun isSystemDark(): Boolean =
        (context.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) ==
            Configuration.UI_MODE_NIGHT_YES

    val readerSettings: Flow<ReaderSettings> = context.dataStore.data.map { p ->
        ReaderSettings(
            fontSizeSp = p[Keys.FONT_SIZE] ?: 18f,
            lineHeight = p[Keys.LINE_HEIGHT] ?: DEFAULT_LINE_HEIGHT,
            fontFamily = p[Keys.FONT_FAMILY] ?: "serif",
            theme = p[Keys.THEME] ?: defaultReaderTheme(),
            marginDp = p[Keys.MARGIN] ?: 20f,
            alignment = p[Keys.ALIGNMENT] ?: "justify",
            conceptHints = p[Keys.CONCEPT_HINTS] ?: "subtle",
            brightness = p[Keys.BRIGHTNESS],
            warmth = p[Keys.READER_WARMTH] ?: 0f,
            nightDim = p[Keys.READER_NIGHT_DIM] ?: 0f,
            volumeKeysTurnPages = p[Keys.READER_VOLUME_KEYS] ?: false,
            roomLight = p[Keys.READER_ROOM_LIGHT] ?: false,
            roomNudge = p[Keys.READER_ROOM_NUDGE] ?: 0f,
            paperTexture = p[Keys.READER_PAPER_TEXTURE] ?: 0f,
            bookLayout = p[Keys.READER_BOOK_LAYOUT] ?: false,
            textWeight = p[Keys.READER_TEXT_WEIGHT] ?: 400,
        ).normalized()
    }

    suspend fun browseBalanceSeconds(): Long =
        context.dataStore.data.first()[Keys.BALANCE] ?: 0L

    suspend fun ratio(): Double =
        context.dataStore.data.first()[Keys.RATIO] ?: 1.0

    suspend fun setBrowseBalanceSeconds(value: Long) {
        context.dataStore.edit { it[Keys.BALANCE] = value.coerceAtLeast(0L) }
    }

    suspend fun addBrowseBalanceSeconds(delta: Long) {
        context.dataStore.edit { p ->
            p[Keys.BALANCE] = ((p[Keys.BALANCE] ?: 0L) + delta).coerceAtLeast(0L)
        }
    }

    /** Wall-clock time (epoch millis) until the temporary quick-disable grace ends (0 = none). */
    suspend fun quickDisableUntil(): Long =
        context.dataStore.data.first()[Keys.QUICK_DISABLE_UNTIL] ?: 0L

    /** Wall-clock time (epoch millis) until the non-cancellable hard lock ends (0 = none). */
    suspend fun hardLockUntil(): Long =
        context.dataStore.data.first()[Keys.HARD_LOCK_UNTIL] ?: 0L

    /**
     * Clears any legacy quick-disable grace.
     *
     * The buttons that set one were deleted; this remains because an install
     * upgrading mid-grace still carries a stored expiry. There is deliberately
     * no setter any more — a method that grants a bypass is a loaded gun left
     * on the table for whoever writes the next screen.
     */
    suspend fun clearQuickDisableUntil() {
        context.dataStore.edit { it.remove(Keys.QUICK_DISABLE_UNTIL) }
    }

    /**
     * Starts or extends a hard lock.
     *
     * NEVER SHORTENS ONE. Setting a thirty-minute lock while a three-hour lock
     * runs used to cut it to thirty minutes — the screen disables the buttons
     * so it could not be reached from there, but "a rule the UI enforces" is
     * how the settings sliders came to be a way out, and this is the same
     * shape. A lock that can be shortened is not a lock.
     *
     * There is no clearHardLockUntil. It existed, nothing called it, and a
     * public method that cancels a lock advertised as uncancellable is worse
     * than dead code: it is a hole waiting for a caller.
     */
    suspend fun setHardLockUntil(epochMillis: Long, nowMillis: Long = System.currentTimeMillis()) {
        context.dataStore.edit { p ->
            val current = p[Keys.HARD_LOCK_UNTIL] ?: 0L
            p[Keys.HARD_LOCK_UNTIL] =
                BlockEnforcementPolicy.hardLockAfterSetting(current, epochMillis, nowMillis)
        }
    }

    /**
     * Spends one emergency unlock on [packageName]. Returns whether it opened.
     *
     * The whole decision happens inside a single DataStore edit: two taps on
     * the block screen must not both read two uses left and both spend one.
     *
     * Scoped to one package by construction — there is no call here that opens
     * everything, because the value of the hatch is entirely in how small it
     * is.
     */
    suspend fun startEmergencyUnlock(
        packageName: String,
        nowMillis: Long = System.currentTimeMillis(),
    ): EmergencyUnlock.Outcome {
        if (packageName.isBlank()) return EmergencyUnlock.Outcome.REFUSED
        var outcome = EmergencyUnlock.Outcome.REFUSED
        context.dataStore.edit { p ->
            val uses = EmergencyUnlock.decode(p[Keys.EMERGENCY_USES])
            outcome = EmergencyUnlock.attempt(
                stamps = uses,
                nowMillis = nowMillis,
                hardLockUntil = p[Keys.HARD_LOCK_UNTIL] ?: 0L,
                unlockedPackage = p[Keys.EMERGENCY_PACKAGE],
                untilMillis = p[Keys.EMERGENCY_UNTIL] ?: 0L,
                packageName = packageName,
            )
            if (outcome != EmergencyUnlock.Outcome.OPENED) return@edit
            p[Keys.EMERGENCY_PACKAGE] = packageName
            p[Keys.EMERGENCY_UNTIL] = nowMillis + EmergencyUnlock.DURATION_SECONDS * 1000
            p[Keys.EMERGENCY_USES] = EmergencyUnlock.encode(
                EmergencyUnlock.recordUse(uses, nowMillis)
            )
        }
        return outcome
    }

    suspend fun gateEnabled(): Boolean =
        context.dataStore.data.first()[Keys.GATE_ENABLED] ?: false

    /**
     * Switches the gate on immediately, or starts it winding down.
     *
     * Asymmetric on purpose. Turning it ON takes effect at once and clears any
     * pending wind-down, because more restriction never needs protecting from
     * the reader. Turning it OFF only sets the date: a boundary that can be
     * removed at the moment you want to cross it was never a boundary, and the
     * moment you want to cross it is exactly when you would reach for this
     * switch.
     */
    suspend fun setGateSwitchedOn(on: Boolean, nowMillis: Long = System.currentTimeMillis()) {
        context.dataStore.edit { p ->
            if (on) {
                p[Keys.GATE_ENABLED] = true
                p.remove(Keys.GATE_DISABLE_AT)
            } else if (p[Keys.GATE_ENABLED] == true) {
                // Already winding down: leave the original date alone, so
                // tapping the switch again cannot restart the clock at a
                // shorter distance than it already was.
                if ((p[Keys.GATE_DISABLE_AT] ?: 0L) <= 0L) {
                    p[Keys.GATE_DISABLE_AT] = nowMillis + GateState.COOLING_OFF_MILLIS
                }
            } else {
                p[Keys.GATE_ENABLED] = false
                p.remove(Keys.GATE_DISABLE_AT)
            }
        }
    }

    /**
     * Clears a finished wind-down, once the gate has actually switched off.
     *
     * The rule itself needs no help — [GateState.enabled] is a function of the
     * clock — but leaving the stored flag on forever would mean the settings
     * screen had to explain a switch that says on and behaves as off.
     */
    suspend fun settleGateWindDown() {
        context.dataStore.edit { p ->
            p[Keys.GATE_ENABLED] = false
            p.remove(Keys.GATE_DISABLE_AT)
            Keys.LEGACY_SESSION_KEYS.forEach { p.remove(it) }
        }
    }

    /**
     * Counts [delta] seconds of reading toward [lockDay]'s target.
     *
     * A tally stored against an earlier day is replaced rather than added to —
     * that is the 04:00 reset, done at the first write of the new day with no
     * job having to run at 04:00. Uncapped: reading past the target still
     * counts, and there is nothing it could be hoarded toward, because the
     * tally is only ever read for its own day.
     */
    suspend fun addReadToday(delta: Long, lockDay: Long) {
        if (delta <= 0) return
        context.dataStore.edit { p ->
            val storedDay = p[Keys.READ_TODAY_DAY] ?: Long.MIN_VALUE
            val current = if (storedDay == lockDay) (p[Keys.READ_TODAY] ?: 0L).coerceAtLeast(0L) else 0L
            p[Keys.READ_TODAY_DAY] = lockDay
            p[Keys.READ_TODAY] = current + delta
        }
    }

    /**
     * Counts [delta] seconds of app use against today's allowance and returns
     * the day's total. Same shape as [addReadToday]: another day's tally is
     * replaced, which is the reset.
     */
    suspend fun addUsedToday(delta: Long, lockDay: Long): Long {
        var total = 0L
        context.dataStore.edit { p ->
            val storedDay = p[Keys.USED_TODAY_DAY] ?: Long.MIN_VALUE
            val current = if (storedDay == lockDay) (p[Keys.USED_TODAY] ?: 0L).coerceAtLeast(0L) else 0L
            total = current + delta.coerceAtLeast(0L)
            p[Keys.USED_TODAY_DAY] = lockDay
            p[Keys.USED_TODAY] = total
        }
        return total
    }

    /**
     * Takes back [delta] seconds of today's reading, never below zero. Used
     * when the reader is found to have been flicking through pages: the
     * seconds credited while it happened are removed from the day's tally.
     */
    suspend fun takeBackReadToday(delta: Long, lockDay: Long) {
        if (delta <= 0) return
        context.dataStore.edit { p ->
            if ((p[Keys.READ_TODAY_DAY] ?: Long.MIN_VALUE) != lockDay) return@edit
            p[Keys.READ_TODAY] = ((p[Keys.READ_TODAY] ?: 0L) - delta).coerceAtLeast(0L)
        }
    }

    /** Unfenced, like the target; the fence is in the balance manager. */
    suspend fun setAppAllowanceSeconds(seconds: Long) {
        context.dataStore.edit { it[Keys.APP_ALLOWANCE] = seconds.coerceIn(0L, GateState.MAX_ALLOWANCE_SECONDS) }
    }

    suspend fun setLockResetHour(hour: Int) {
        context.dataStore.edit { it[Keys.LOCK_RESET_HOUR] = hour.coerceIn(0, 23) }
    }

    suspend fun setCardCreditSeconds(seconds: Long) {
        context.dataStore.edit { it[Keys.CARD_CREDIT] = seconds.coerceIn(0L, MAX_CARD_CREDIT_SECONDS) }
    }

    /**
     * Sets the daily reading target, clamped to its range. Unfenced here; the
     * fence (a lower target is loosening) lives in
     * [com.pagetime.app.domain.BalanceManager.setDailyTargetSeconds], which
     * serializes it with the reading that decides whether loosening is allowed.
     */
    suspend fun setDailyTargetSeconds(seconds: Long) {
        val clamped = seconds.coerceIn(
            GateState.MIN_DAILY_TARGET_SECONDS,
            GateState.MAX_DAILY_TARGET_SECONDS,
        )
        context.dataStore.edit { it[Keys.DAILY_TARGET] = clamped }
    }

    /**
     * Switches which app-rule list is active and, only on a genuine transition
     * INTO [AppMode.ALLOWLIST], opens its one-time free-setup window — the
     * same read-modify-write as [setSiteMode], for the same reason: re-tapping
     * an already-selected option must never mint a fresh window.
     */
    suspend fun setAppMode(mode: AppMode, nowMillis: Long = System.currentTimeMillis()) {
        context.dataStore.edit { p ->
            val current = AppMode.fromKey(p[Keys.APP_MODE])
            if (AppMode.entersAllowlist(current, mode)) {
                p[Keys.APP_ALLOWLIST_SETUP_GRACE_UNTIL] = nowMillis + AppAllowlist.SETUP_GRACE_MILLIS
            }
            p[Keys.APP_MODE] = mode.key
        }
    }

    /**
     * Adds an allowed app if there is room. Returns whether it is now allowed.
     *
     * The limit is checked inside the edit so two quick taps cannot both see
     * four apps and both add a fifth. Whether adding is permitted at all
     * (setup window, today's reading) is the caller's check.
     */
    suspend fun addAllowedApp(packageName: String): Boolean {
        var ok = false
        context.dataStore.edit { p ->
            val current = p[Keys.ALLOWED_APPS] ?: emptySet()
            ok = when {
                packageName in current -> true
                current.size >= AppAllowlist.MAX_APPS -> false
                else -> {
                    p[Keys.ALLOWED_APPS] = current + packageName
                    true
                }
            }
        }
        return ok
    }

    /** Removing is the strict direction, so it is always allowed. */
    suspend fun removeAllowedApp(packageName: String) {
        context.dataStore.edit { p ->
            p[Keys.ALLOWED_APPS] = (p[Keys.ALLOWED_APPS] ?: emptySet()) - packageName
        }
    }

    suspend fun addTotalReadingSeconds(delta: Long) {
        context.dataStore.edit { p ->
            p[Keys.TOTAL_READING] = (p[Keys.TOTAL_READING] ?: 0L) + delta
        }
    }

    suspend fun setRatio(value: Double) {
        context.dataStore.edit { it[Keys.RATIO] = value.coerceIn(0.1, 10.0) }
    }

    /**
     * Switches which site-rule list is active, and — only on a genuine
     * transition INTO [SiteMode.ALLOWLIST] — opens its one-time free-setup
     * window. Read-modify-write in one [edit] so a reader who is already in
     * allowlist mode and merely re-confirms it (tapping an already-selected
     * option) can never mint a fresh window for free; the comparison has to
     * see the value this same transaction is about to write.
     */
    suspend fun setSiteMode(mode: SiteMode) {
        context.dataStore.edit { prefs ->
            val current = SiteMode.fromKey(prefs[Keys.SITE_MODE])
            if (SiteMode.entersAllowlist(current, mode)) {
                prefs[Keys.ALLOWLIST_SETUP_GRACE_UNTIL] =
                    System.currentTimeMillis() + SiteMode.ALLOWLIST_SETUP_GRACE_MILLIS
            }
            prefs[Keys.SITE_MODE] = mode.key
        }
    }

    suspend fun externalReadingEnabled(): Boolean =
        context.dataStore.data.first()[Keys.EXTERNAL_READING_ENABLED] ?: false

    suspend fun setExternalReadingEnabled(value: Boolean) {
        context.dataStore.edit { it[Keys.EXTERNAL_READING_ENABLED] = value }
    }

    suspend fun externalReadingDailyCapSeconds(): Long =
        context.dataStore.data.first()[Keys.EXTERNAL_READING_DAILY_CAP] ?: DEFAULT_EXTERNAL_READING_CAP_SECONDS

    suspend fun setExternalReadingDailyCapSeconds(value: Long) {
        context.dataStore.edit { it[Keys.EXTERNAL_READING_DAILY_CAP] = value.coerceIn(0L, 4L * 3_600L) }
    }

    /** What's been credited from external reading (Kindle) so far today — 0 if nothing logged yet. */
    suspend fun externalReadingEarnedToday(): Long =
        context.dataStore.data.first()[Keys.EXTERNAL_READING_EARNED_TODAY] ?: 0L

    /** The epoch day [externalReadingEarnedToday] was last logged against. */
    suspend fun externalReadingEarnedEpochDay(): Long =
        context.dataStore.data.first()[Keys.EXTERNAL_READING_EARNED_EPOCH_DAY] ?: 0L

    suspend fun setExternalReadingEarnedToday(epochDay: Long, seconds: Long) {
        context.dataStore.edit {
            it[Keys.EXTERNAL_READING_EARNED_EPOCH_DAY] = epochDay
            it[Keys.EXTERNAL_READING_EARNED_TODAY] = seconds
        }
    }

    /** Wall-clock time of the last external-reading sweep, or null before the first one. */
    suspend fun lastExternalReadingCheckAt(): Long? =
        context.dataStore.data.first()[Keys.LAST_EXTERNAL_READING_CHECK_AT]

    suspend fun setLastExternalReadingCheckAt(value: Long) {
        context.dataStore.edit { it[Keys.LAST_EXTERNAL_READING_CHECK_AT] = value }
    }

    suspend fun setAiAnalysisLevel(level: AiAnalysisLevel) {
        context.dataStore.edit { it[Keys.AI_ANALYSIS_LEVEL] = level.key }
    }

    /** Wall-clock time of the last UsageStats reconciliation sweep, or null on first run. */
    suspend fun lastUsageReconcileAt(): Long? =
        context.dataStore.data.first()[Keys.LAST_USAGE_RECONCILE]

    val lastUsageReconcileAt: Flow<Long?> = context.dataStore.data.map { p ->
        p[Keys.LAST_USAGE_RECONCILE]
    }

    suspend fun setLastUsageReconcileAt(value: Long) {
        context.dataStore.edit { it[Keys.LAST_USAGE_RECONCILE] = value }
    }

    suspend fun setReaderSettings(value: ReaderSettings) {
        val normalized = value.normalized()
        context.dataStore.edit {
            it[Keys.FONT_SIZE] = normalized.fontSizeSp
            it[Keys.LINE_HEIGHT] = normalized.lineHeight
            it[Keys.FONT_FAMILY] = normalized.fontFamily
            it[Keys.THEME] = normalized.theme
            it[Keys.MARGIN] = normalized.marginDp
            it[Keys.ALIGNMENT] = normalized.alignment
            it[Keys.CONCEPT_HINTS] = normalized.conceptHints
            it[Keys.READER_WARMTH] = normalized.warmth
            it[Keys.READER_NIGHT_DIM] = normalized.nightDim
            it[Keys.READER_VOLUME_KEYS] = normalized.volumeKeysTurnPages
            it[Keys.READER_ROOM_LIGHT] = normalized.roomLight
            it[Keys.READER_ROOM_NUDGE] = normalized.roomNudge
            it[Keys.READER_PAPER_TEXTURE] = normalized.paperTexture
            it[Keys.READER_BOOK_LAYOUT] = normalized.bookLayout
            it[Keys.READER_TEXT_WEIGHT] = normalized.textWeight
            if (normalized.brightness == null) {
                it.remove(Keys.BRIGHTNESS)
            } else {
                it[Keys.BRIGHTNESS] = normalized.brightness!!
            }
        }
    }

    suspend fun setFontSize(value: Float) {
        setReaderSettings(readerSettings.first().copy(fontSizeSp = value))
    }

    suspend fun setLineHeight(value: Float) {
        setReaderSettings(readerSettings.first().copy(lineHeight = value))
    }

    suspend fun setFontFamily(value: String) {
        setReaderSettings(readerSettings.first().copy(fontFamily = value))
    }

    suspend fun setTheme(value: String) {
        setReaderSettings(readerSettings.first().copy(theme = value))
    }

    suspend fun setMargin(value: Float) {
        setReaderSettings(readerSettings.first().copy(marginDp = value))
    }

    /** Saves a reader brightness override (null restores the system setting). */
    suspend fun setReaderBrightness(value: Float?) {
        context.dataStore.edit { p ->
            if (value == null) {
                p.remove(Keys.BRIGHTNESS)
            } else {
                p[Keys.BRIGHTNESS] = value.coerceIn(0.15f, 1f)
            }
        }
    }
}
