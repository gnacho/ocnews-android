package app.ocnews.data.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

enum class ThemeMode { SYSTEM, LIGHT, DARK }

enum class SwipeAction { STAR, READ, NOTHING }

enum class SortOrder { NEWEST_FIRST, OLDEST_FIRST }

enum class SearchScope { TITLE, CONTENT, BOTH }

// Which articles the list shows. This replaced a boolean "only unread", which
// could not express "the ones I have read" - and that archive is the whole
// reason anybody looks for a filter (#172).
enum class ReadState {
    UNREAD,
    READ,
    ALL,
    ;

    // The wire value of the readState query parameter.
    val wire: String get() = name.lowercase()
}

enum class FeedListStyle { THUMBNAILS, TITLES_ONLY }

enum class TextSize { SMALL, DEFAULT, LARGE }

// When the offline image download is allowed to run.
enum class ImageCacheMode { NEVER, WIFI_ONLY, WIFI_AND_MOBILE, ASK }

// How an article is opened from the list: the in-app detailed reader, browser
// tabs inside Chrome, or the default external browser.
enum class OpenWith { DETAILED, CHROME_TABS, EXTERNAL_BROWSER }

// Per-feed notifications. The API has no per-feed flag, so it lives locally
// like fullTextFeedIds: NONE by default, ALL only for this feed.
enum class FeedNotifications { NONE, THIS_FEED }

data class AppSettings(
    val theme: ThemeMode = ThemeMode.SYSTEM,
    val syncIntervalMinutes: Int = 15,
    val syncOnStart: Boolean = true,
    val readState: ReadState = ReadState.ALL,
    val swipeRight: SwipeAction = SwipeAction.STAR,
    val swipeLeft: SwipeAction = SwipeAction.READ,
    val sortOrder: SortOrder = SortOrder.NEWEST_FIRST,
    val searchIn: SearchScope = SearchScope.TITLE,
    val feedListStyle: FeedListStyle = FeedListStyle.THUMBNAILS,
    val textSize: TextSize = TextSize.DEFAULT,
    // Pure black background when the dark theme is active (OLED screens).
    val oledBackground: Boolean = false,
    // Volume keys move between articles while the reader is open.
    val navigateWithVolumeButtons: Boolean = false,
    // Offline image download policy and Coil disk cache size.
    val imageCacheMode: ImageCacheMode = ImageCacheMode.WIFI_AND_MOBILE,
    val maxCacheSizeMb: Int = 500,
    // Drops the "you may also like" blocks some sites append to the article.
    val hideRelatedSections: Boolean = true,
    // Fetch the full article from the server when any article opens. Feeds
    // that already send the full text are left alone (feedFullContent).
    val fetchFullText: Boolean = false,
    // Feeds whose articles are fetched with the server-side full text on open.
    // The API has no per-feed flag, so this lives locally.
    val fullTextFeedIds: Set<Long> = emptySet(),
    // How an article opens from the list. Detailed reader by default.
    val openWith: OpenWith = OpenWith.DETAILED,
    // Feeds that fire notifications for their new articles.
    val notifyFeedIds: Set<Long> = emptySet(),
    // Per-feed override of how an article opens; absent means the global setting.
    val openWithByFeed: Map<Long, OpenWith> = emptyMap(),
) {
    fun openWithFor(feedId: Long): OpenWith = openWithByFeed[feedId] ?: openWith
}

interface SettingsStore {
    val settings: Flow<AppSettings>
    suspend fun setTheme(mode: ThemeMode)
    suspend fun setSyncInterval(minutes: Int)
    suspend fun setSyncOnStart(value: Boolean)
    suspend fun setReadState(state: ReadState)
    suspend fun setSwipeRight(action: SwipeAction)
    suspend fun setSwipeLeft(action: SwipeAction)
    suspend fun setSortOrder(order: SortOrder)
    suspend fun setSearchIn(scope: SearchScope)
    suspend fun setFeedListStyle(style: FeedListStyle)
    suspend fun setTextSize(size: TextSize)
    suspend fun setOledBackground(value: Boolean)
    suspend fun setNavigateWithVolumeButtons(value: Boolean)
    suspend fun setImageCacheMode(mode: ImageCacheMode)
    suspend fun setMaxCacheSizeMb(mb: Int)
    suspend fun setHideRelatedSections(value: Boolean)
    suspend fun setFetchFullText(value: Boolean)
    suspend fun setFullTextFeed(feedId: Long, enabled: Boolean)
    suspend fun setOpenWith(value: OpenWith)
    suspend fun setNotifyFeed(feedId: Long, enabled: Boolean)
    suspend fun setOpenWithFeed(feedId: Long, mode: OpenWith?)
}

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

private inline fun <reified T : Enum<T>> decode(name: String?, default: T): T =
    name?.let { runCatching { enumValueOf<T>(it) }.getOrNull() } ?: default

// Migration: once read_state exists it wins. Before that the old boolean
// decides - true meant "only unread", false meant the list showed everything -
// so an upgrade keeps whatever filter was in effect instead of snapping back to
// the default. Top-level and pure so the migration is testable without a
// DataStore, which is the part that would be embarrassing to get wrong.
internal fun migrateReadState(stored: String?, legacyOnlyUnread: Boolean?): ReadState {
    stored?.let { return decode(it, ReadState.ALL) }
    return if (legacyOnlyUnread == true) ReadState.UNREAD else ReadState.ALL
}

class DataStoreSettingsStore(private val context: Context) : SettingsStore {
    private val kTheme = stringPreferencesKey("theme")
    private val kInterval = intPreferencesKey("sync_interval_minutes")
    private val kSyncOnStart = booleanPreferencesKey("sync_on_start")
    private val kReadState = stringPreferencesKey("read_state")
    // Read-only now: the boolean this replaced, kept so an upgrade does not
    // silently reset the filter somebody had switched on.
    private val kOnlyUnread = booleanPreferencesKey("only_unread")
    private val kSwipeRight = stringPreferencesKey("swipe_right")
    private val kSwipeLeft = stringPreferencesKey("swipe_left")
    private val kSortOrder = stringPreferencesKey("sort_order")
    private val kSearchIn = stringPreferencesKey("search_in")
    private val kFeedList = stringPreferencesKey("feed_list_style")
    private val kTextSize = stringPreferencesKey("text_size")
    private val kOled = booleanPreferencesKey("oled_background")
    private val kVolumeNav = booleanPreferencesKey("navigate_with_volume_buttons")
    private val kImageCacheMode = stringPreferencesKey("image_cache_mode")
    private val kMaxCacheSize = intPreferencesKey("max_cache_size_mb")
    private val kHideRelated = booleanPreferencesKey("hide_related_sections")
    private val kFetchFullText = booleanPreferencesKey("fetch_full_text")
    private val kFullTextFeeds = stringSetPreferencesKey("full_text_feeds")
    private val kOpenWith = stringPreferencesKey("open_with")
    private val kNotifyFeeds = stringSetPreferencesKey("notify_feeds")
    private val kOpenWithByFeed = stringSetPreferencesKey("open_with_by_feed")

    override val settings: Flow<AppSettings> = context.dataStore.data.map { p ->
        AppSettings(
            theme = decode(p[kTheme], ThemeMode.SYSTEM),
            syncIntervalMinutes = p[kInterval] ?: 15,
            syncOnStart = p[kSyncOnStart] ?: true,
            readState = migrateReadState(p[kReadState], p[kOnlyUnread]),
            swipeRight = decode(p[kSwipeRight], SwipeAction.STAR),
            swipeLeft = decode(p[kSwipeLeft], SwipeAction.READ),
            sortOrder = decode(p[kSortOrder], SortOrder.NEWEST_FIRST),
            searchIn = decode(p[kSearchIn], SearchScope.TITLE),
            feedListStyle = decode(p[kFeedList], FeedListStyle.THUMBNAILS),
            textSize = decode(p[kTextSize], TextSize.DEFAULT),
            oledBackground = p[kOled] ?: false,
            navigateWithVolumeButtons = p[kVolumeNav] ?: false,
            imageCacheMode = decode(p[kImageCacheMode], ImageCacheMode.WIFI_AND_MOBILE),
            maxCacheSizeMb = p[kMaxCacheSize] ?: 500,
            hideRelatedSections = p[kHideRelated] ?: true,
            fetchFullText = p[kFetchFullText] ?: false,
            fullTextFeedIds = p[kFullTextFeeds].orEmpty().mapNotNull { it.toLongOrNull() }.toSet(),
            openWith = decode(p[kOpenWith], OpenWith.DETAILED),
            notifyFeedIds = p[kNotifyFeeds].orEmpty().mapNotNull { it.toLongOrNull() }.toSet(),
            openWithByFeed = p[kOpenWithByFeed].orEmpty()
                .mapNotNull { entry ->
                    val parts = entry.split(':')
                    val id = parts.getOrNull(0)?.toLongOrNull() ?: return@mapNotNull null
                    val mode = parts.getOrNull(1)?.let { runCatching { enumValueOf<OpenWith>(it) }.getOrNull() }
                        ?: return@mapNotNull null
                    id to mode
                }
                .toMap(),
        )
    }

    override suspend fun setTheme(mode: ThemeMode) {
        context.dataStore.edit { it[kTheme] = mode.name }
    }

    override suspend fun setSyncInterval(minutes: Int) {
        context.dataStore.edit { it[kInterval] = minutes }
    }

    override suspend fun setSyncOnStart(value: Boolean) {
        context.dataStore.edit { it[kSyncOnStart] = value }
    }

    override suspend fun setReadState(state: ReadState) {
        context.dataStore.edit { it[kReadState] = state.name }
    }

    override suspend fun setSwipeRight(action: SwipeAction) {
        context.dataStore.edit { it[kSwipeRight] = action.name }
    }

    override suspend fun setSwipeLeft(action: SwipeAction) {
        context.dataStore.edit { it[kSwipeLeft] = action.name }
    }

    override suspend fun setSortOrder(order: SortOrder) {
        context.dataStore.edit { it[kSortOrder] = order.name }
    }

    override suspend fun setSearchIn(scope: SearchScope) {
        context.dataStore.edit { it[kSearchIn] = scope.name }
    }

    override suspend fun setFeedListStyle(style: FeedListStyle) {
        context.dataStore.edit { it[kFeedList] = style.name }
    }

    override suspend fun setTextSize(size: TextSize) {
        context.dataStore.edit { it[kTextSize] = size.name }
    }

    override suspend fun setOledBackground(value: Boolean) {
        context.dataStore.edit { it[kOled] = value }
    }

    override suspend fun setNavigateWithVolumeButtons(value: Boolean) {
        context.dataStore.edit { it[kVolumeNav] = value }
    }

    override suspend fun setImageCacheMode(mode: ImageCacheMode) {
        context.dataStore.edit { it[kImageCacheMode] = mode.name }
    }

    override suspend fun setMaxCacheSizeMb(mb: Int) {
        context.dataStore.edit { it[kMaxCacheSize] = mb }
    }

    override suspend fun setHideRelatedSections(value: Boolean) {
        context.dataStore.edit { it[kHideRelated] = value }
    }

    override suspend fun setFetchFullText(value: Boolean) {
        context.dataStore.edit { it[kFetchFullText] = value }
    }

    override suspend fun setFullTextFeed(feedId: Long, enabled: Boolean) {
        context.dataStore.edit { prefs ->
            val current = prefs[kFullTextFeeds].orEmpty()
            prefs[kFullTextFeeds] = if (enabled) current + feedId.toString() else current - feedId.toString()
        }
    }

    override suspend fun setOpenWith(value: OpenWith) {
        context.dataStore.edit { it[kOpenWith] = value.name }
    }

    override suspend fun setNotifyFeed(feedId: Long, enabled: Boolean) {
        context.dataStore.edit { prefs ->
            val current = prefs[kNotifyFeeds].orEmpty()
            prefs[kNotifyFeeds] = if (enabled) current + feedId.toString() else current - feedId.toString()
        }
    }

    override suspend fun setOpenWithFeed(feedId: Long, mode: OpenWith?) {
        context.dataStore.edit { prefs ->
            val current = prefs[kOpenWithByFeed].orEmpty()
                .filterNot { it.startsWith("$feedId:") }
                .toSet()
            prefs[kOpenWithByFeed] = if (mode == null) current else current + "$feedId:${mode.name}"
        }
    }
}
