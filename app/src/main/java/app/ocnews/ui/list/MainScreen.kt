package app.ocnews.ui.list

import android.content.Intent
import android.net.Uri
import android.view.MotionEvent
import android.webkit.WebResourceRequest
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.animateScrollBy
import androidx.compose.foundation.gestures.scrollBy
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.tween
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Newspaper
import androidx.compose.material.icons.outlined.OpenInNew
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material.icons.outlined.WatchLater
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.RadioButton
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.foundation.focusable
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.abs
import app.ocnews.R
import app.ocnews.ui.common.AppMenu
import app.ocnews.data.local.FeedEntity
import app.ocnews.data.local.FolderEntity
import app.ocnews.data.local.ItemEntity
import app.ocnews.data.local.ItemSummary
import app.ocnews.data.settings.AppSettings
import app.ocnews.data.settings.OpenWith
import app.ocnews.data.settings.FeedNotifications
import app.ocnews.data.settings.FeedListStyle
import app.ocnews.data.settings.ReadState
import app.ocnews.data.settings.SwipeAction
import app.ocnews.ui.addfeed.AddFeedDialog
import app.ocnews.ui.addfeed.AddFeedViewModel
import app.ocnews.util.firstImageUrl
import app.ocnews.util.openExternal
import app.ocnews.util.isRelatedHeading
import app.ocnews.util.isCardBlock
import app.ocnews.util.stripCardLinkRuns
import app.ocnews.util.isRelatedLink
import app.ocnews.util.format
import app.ocnews.util.relativeTime
import app.ocnews.util.unpackImageUrl
import androidx.media3.common.AudioAttributes
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import coil3.compose.AsyncImage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.abs

private val StarGold = Color(0xFFFFB300)

// Menu order is narrowest first, matching the web extension's selector, so the
// two clients do not disagree about what the filter looks like.
private val READ_STATE_LABELS = listOf(
    ReadState.UNREAD to R.string.read_state_unread,
    ReadState.READ to R.string.read_state_read,
    ReadState.ALL to R.string.read_state_all,
)

private val OPEN_WITH_OPTIONS = listOf(
    R.string.open_with_detailed to OpenWith.DETAILED,
    R.string.open_with_chrome_tabs to OpenWith.CHROME_TABS,
    R.string.open_with_external_browser to OpenWith.EXTERNAL_BROWSER,
)

// Index the list has to show when the reader closes: only when the reader ended
// on an article other than the one opened from the list, and that article is
// still there. Otherwise the list stays at the point it was left.
internal fun readerScrollTarget(
    items: List<ItemSummary>,
    anchorId: Long?,
    currentId: Long?,
): Int? {
    if (anchorId == null || currentId == null || currentId == anchorId) return null
    return items.indexOfFirst { it.id == currentId }.takeIf { it >= 0 }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen(
    folders: List<FolderEntity>,
    feeds: List<FeedEntity>,
    items: List<ItemSummary>,
    scope: Scope,
    readState: ReadState,
    syncing: Boolean,
    unreadCount: Int,
    starredCount: Int,
    serverUrl: String,
    settings: AppSettings,
    isDark: Boolean,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    fullContent: Map<Long, String>,
    itemDetails: Map<Long, ItemEntity>,
    download: DownloadProgress?,
    finished: DownloadFinished?,
    pendingImageDownload: Boolean,
    onConfirmImageDownload: () -> Unit,
    onCancelImageDownload: () -> Unit,
    navigateWithVolume: Boolean,
    hideRelated: Boolean,
    onDownloadArticles: () -> Unit,
    onDownloadImages: () -> Unit,
    onFinishedShown: () -> Unit,
    onAutoRead: (Long) -> Unit,
    onReaderClosed: () -> Unit,
    fullTextFailed: Boolean,
    onFullTextFailedShown: () -> Unit,
    fullTextFeedIds: Set<Long>,
    notifyFeedIds: Set<Long>,
    openWith: OpenWith,
    onSaveFeedSettings: (Long, Long?, Boolean, Boolean) -> Unit,
    onRenameFeed: (Long, String) -> Unit,
    onDeleteFeed: (Long) -> Unit,
    onMoveFeed: (Long, Long?) -> Unit,
    onSetNotifyFeed: (Long, Boolean) -> Unit,
    onSetFullTextFeed: (Long, Boolean) -> Unit,
    onSetOpenWith: (OpenWith) -> Unit,
    onSetOpenWithFeed: (Long, OpenWith?) -> Unit,
    onFetchFull: (Long) -> Unit,
    onLoadDetail: (Long) -> Unit,
    addFeedViewModel: AddFeedViewModel,
    onSelectScope: (Scope) -> Unit,
    onSetReadState: (ReadState) -> Unit,
    onToggleRead: (Long, Boolean) -> Unit,
    onToggleStarred: (Long, Boolean) -> Unit,
    onSync: () -> Unit,
    onLogout: () -> Unit,
    onMarkAllRead: () -> Unit,
    onOpenSettings: () -> Unit,
    keepListScroll: Boolean = true,
) {
    val listState = rememberLazyListState()
    // A fresh open (or a restart after the process was killed) starts at the
    // top. A rotation is not an open, so it keeps the list where it was.
    LaunchedEffect(Unit) {
        if (!keepListScroll) listState.scrollToItem(0)
    }
    // Switching feed, folder, filter or search is a new list view: it resets
    // to the top. The remembered key makes rotation leave it alone (the key
    // does not change, only the composition is new).
    var listKey by remember { mutableStateOf(Triple(scope, readState, searchQuery)) }
    LaunchedEffect(scope, readState, searchQuery) {
        val key = Triple(scope, readState, searchQuery)
        if (key != listKey) {
            listKey = key
            listState.scrollToItem(0)
        }
    }
    var selectedIndex by remember { mutableStateOf<Int?>(null) }
    // Snapshot of the list taken when the reader opens: toggling read/starred
    // changes the filtered list behind, and the reader must not jump or close.
    var readerItems by remember { mutableStateOf<List<ItemSummary>?>(null) }
    var readerOpen by remember { mutableStateOf(false) }
    // Article opened from the list and article the reader ended on (it can be
    // another one after swiping). On close, the list makes the latter visible.
    var readerAnchorId by remember { mutableStateOf<Long?>(null) }
    var readerCurrentId by remember { mutableStateOf<Long?>(null) }
    var feedSettingsFor by remember { mutableStateOf<FeedEntity?>(null) }
    // Long-press menu for a feed, plus the dialogs it can open.
    var feedMenuFor by remember { mutableStateOf<FeedEntity?>(null) }
    var renameFeedFor by remember { mutableStateOf<FeedEntity?>(null) }
    var deleteFeedFor by remember { mutableStateOf<FeedEntity?>(null) }
    var moveFeedFor by remember { mutableStateOf<FeedEntity?>(null) }
    var notificationsFeedFor by remember { mutableStateOf<FeedEntity?>(null) }
    var openWithFeedFor by remember { mutableStateOf<FeedEntity?>(null) }
    var showAddFeed by remember { mutableStateOf(false) }
    var showLogout by remember { mutableStateOf(false) }
    // Folders start collapsed; tapping the chevron expands them.
    var expandedFolders by remember { mutableStateOf<Set<Long>>(emptySet()) }
    var searchActive by remember { mutableStateOf(false) }
    var profileMenuOpen by remember { mutableStateOf(false) }
    var readStateMenuOpen by remember { mutableStateOf(false) }
    var openWithMenuOpen by remember { mutableStateOf(false) }
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current
    LaunchedEffect(finished) {
        val result = finished ?: return@LaunchedEffect
        val text = when {
            result.blocked == DownloadBlocked.DISABLED -> context.getString(R.string.download_disabled)
            result.blocked == DownloadBlocked.WIFI_ONLY -> context.getString(R.string.download_wifi_blocked)
            result.count == 0 -> context.getString(R.string.nothing_to_download)
            result.kind == DownloadKind.ARTICLES ->
                context.resources.getQuantityString(R.plurals.downloaded_articles, result.count, result.count)
            else ->
                context.resources.getQuantityString(R.plurals.downloaded_images, result.count, result.count)
        }
        Toast.makeText(context, text, Toast.LENGTH_SHORT).show()
        onFinishedShown()
    }

    if (showAddFeed) {
        AddFeedDialog(
            viewModel = addFeedViewModel,
            onDismiss = { showAddFeed = false },
        )
    }

    if (showLogout) {
        AlertDialog(
            onDismissRequest = { showLogout = false },
            title = { Text(stringResource(R.string.logout_confirm_title)) },
            text = { Text(stringResource(R.string.logout_confirm_message)) },
            confirmButton = {
                TextButton(onClick = {
                    showLogout = false
                    onLogout()
                }) { Text(stringResource(R.string.log_out)) }
            },
            dismissButton = {
                TextButton(onClick = { showLogout = false }) {
                    Text(stringResource(R.string.cancel))
                }
            },
        )
    }

    feedSettingsFor?.let { feed ->
        FeedSettingsDialog(
            feed = feed,
            folders = folders,
            fullText = fullTextFeedIds.contains(feed.id),
            notify = notifyFeedIds.contains(feed.id),
            onSave = { folderId, fullText, notify ->
                onSaveFeedSettings(feed.id, folderId, fullText, notify)
                feedSettingsFor = null
            },
            onDismiss = { feedSettingsFor = null },
        )
    }

    // Long-press menu: the feed actions live here now, one place per feed.
    feedMenuFor?.let { feed ->
        FeedActionsDialog(
            feed = feed,
            onDismiss = { feedMenuFor = null },
            onRename = { feedMenuFor = null; renameFeedFor = feed },
            onDelete = { feedMenuFor = null; deleteFeedFor = feed },
            onMove = { feedMenuFor = null; moveFeedFor = feed },
            onNotifications = { feedMenuFor = null; notificationsFeedFor = feed },
            onOpenWith = { feedMenuFor = null; openWithFeedFor = feed },
        )
    }

    renameFeedFor?.let { feed ->
        FeedRenameDialog(
            feed = feed,
            onConfirm = { title ->
                onRenameFeed(feed.id, title)
                renameFeedFor = null
            },
            onDismiss = { renameFeedFor = null },
        )
    }

    deleteFeedFor?.let { feed ->
        AlertDialog(
            onDismissRequest = { deleteFeedFor = null },
            title = { Text(stringResource(R.string.delete_feed_confirm_title)) },
            text = { Text(stringResource(R.string.delete_feed_confirm_message, feed.title)) },
            confirmButton = {
                TextButton(onClick = {
                    onDeleteFeed(feed.id)
                    deleteFeedFor = null
                }) { Text(stringResource(R.string.delete)) }
            },
            dismissButton = {
                TextButton(onClick = { deleteFeedFor = null }) {
                    Text(stringResource(R.string.cancel))
                }
            },
        )
    }

    moveFeedFor?.let { feed ->
        FeedMoveDialog(
            feed = feed,
            folders = folders,
            onConfirm = { folderId ->
                onMoveFeed(feed.id, folderId)
                moveFeedFor = null
            },
            onDismiss = { moveFeedFor = null },
        )
    }

    notificationsFeedFor?.let { feed ->
        FeedNotificationsDialog(
            feed = feed,
            notify = notifyFeedIds.contains(feed.id),
            onConfirm = { enabled ->
                onSetNotifyFeed(feed.id, enabled)
                notificationsFeedFor = null
            },
            onDismiss = { notificationsFeedFor = null },
        )
    }

    openWithFeedFor?.let { feed ->
        FeedOpenWithDialog(
            feed = feed,
            openWith = openWith,
            onConfirm = { mode ->
                onSetOpenWithFeed(feed.id, mode)
                openWithFeedFor = null
            },
            onDismiss = { openWithFeedFor = null },
        )
    }

    if (pendingImageDownload) {
        AlertDialog(
            onDismissRequest = onCancelImageDownload,
            title = { Text(stringResource(R.string.ask_images_title)) },
            text = { Text(stringResource(R.string.ask_images_message)) },
            confirmButton = {
                TextButton(onClick = onConfirmImageDownload) {
                    Text(stringResource(R.string.download))
                }
            },
            dismissButton = {
                TextButton(onClick = onCancelImageDownload) {
                    Text(stringResource(R.string.cancel))
                }
            },
        )
    }

    LaunchedEffect(fullTextFailed) {
        if (fullTextFailed) {
            Toast.makeText(context, R.string.full_text_failed, Toast.LENGTH_LONG).show()
            onFullTextFailedShown()
        }
    }

    // Once the reader has slid away, forget its data and reset the session.
    LaunchedEffect(readerOpen) {
        if (!readerOpen && readerItems != null) {
            val currentId = readerCurrentId
            delay(320)
            readerItems = null
            selectedIndex = null
            onReaderClosed()
            // If the reader swiped to another article, bring it into view in
            // the list. Same article (or missing): leave the list where it was.
            val target = readerScrollTarget(items, readerAnchorId, currentId)
            if (target != null && listState.layoutInfo.visibleItemsInfo.none { it.key == currentId }) {
                listState.animateScrollToItem(target)
            }
            readerAnchorId = null
            readerCurrentId = null
        }
    }


    // The drawer swipe would steal the horizontal pan of a magnified article.
    var readerGesturesBlocked by remember { mutableStateOf(false) }
    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = !readerGesturesBlocked,
        drawerContent = {
            ModalDrawerSheet(modifier = Modifier.width(drawerWidth(LocalConfiguration.current.screenWidthDp))) {
                DrawerContent(
                    folders = folders,
                    feeds = feeds,
                    scope = scope,
                    unreadCount = unreadCount,
                    starredCount = starredCount,
                    onFeedActions = { feed ->
                        feedMenuFor = feed
                        coroutineScope.launch { drawerState.close() }
                    },
                    onSelectScope = { s ->
                        onSelectScope(s)
                        coroutineScope.launch { drawerState.close() }
                    },
                    onOpenSettings = onOpenSettings,
                    onLogoutRequest = {
                        showLogout = true
                        coroutineScope.launch { drawerState.close() }
                    },
                    expandedFolders = expandedFolders,
                    onToggleFolder = { id ->
                        expandedFolders = if (id in expandedFolders) expandedFolders - id else expandedFolders + id
                    },
                )
            }
        },
    ) {
        Box(Modifier.fillMaxSize()) {
            Scaffold(
                topBar = {
                    TopAppBar(
                        title = {
                            if (searchActive) {
                                TextField(
                                    value = searchQuery,
                                    onValueChange = onSearchQueryChange,
                                    placeholder = { Text(stringResource(R.string.search_hint)) },
                                    singleLine = true,
                                    colors = TextFieldDefaults.colors(
                                        focusedContainerColor = Color.Transparent,
                                        unfocusedContainerColor = Color.Transparent,
                                        focusedIndicatorColor = Color.Transparent,
                                        unfocusedIndicatorColor = Color.Transparent,
                                    ),
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            } else if (scope == Scope.All) {
                                ScopeTitleChip(
                                    readState = readState,
                                    onToggle = { onSetReadState(toggledFromTitle(readState)) },
                                )
                            } else {
                                // The title says where you are, nothing else. The
                                // filter moved to its own action so it can be
                                // reached from a feed or a folder too, which the
                                // title-as-control could not do: inside a feed the
                                // title has to be the feed.
                                Text(
                                    scopeLabel(scope, folders),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        },
                        navigationIcon = {
                            if (searchActive) {
                                IconButton(onClick = {
                                    onSearchQueryChange("")
                                    searchActive = false
                                }) {
                                    Icon(Icons.Filled.Close, contentDescription = stringResource(R.string.close))
                                }
                            } else {
                                IconButton(onClick = { coroutineScope.launch { drawerState.open() } }) {
                                    Text("☰")
                                }
                            }
                        },
                        actions = {
                            if (searchActive) {
                                // Search mode: no other actions.
                            } else {
                                // Same global setting the Settings row writes, now
                                // reachable from every scope. A menu rather than a
                                // toggle: there are three states, and cycling an
                                // icon through three is a guessing game. Tinted
                                // while it is filtering, because an icon that looks
                                // identical either way does not tell you what you
                                // are seeing.
                                var readStateMenuY by remember { mutableIntStateOf(0) }
                                Box(
                                    Modifier.onGloballyPositioned { coords ->
                                        readStateMenuY = (coords.positionInRoot().y + coords.size.height).toInt()
                                    },
                                ) {
                                    IconButton(onClick = { readStateMenuOpen = true }) {
                                        Icon(
                                            Icons.Filled.FilterList,
                                            contentDescription = stringResource(R.string.show_articles),
                                            tint = if (readState == ReadState.ALL) {
                                                LocalContentColor.current
                                            } else {
                                                MaterialTheme.colorScheme.primary
                                            },
                                        )
                                    }
                                    AppMenu(
                                        expanded = readStateMenuOpen,
                                        onDismissRequest = { readStateMenuOpen = false },
                                        topOffset = with(LocalDensity.current) { readStateMenuY.toDp() },
                                    ) {
                                        READ_STATE_LABELS.forEach { (state, label) ->
                                            DropdownMenuItem(
                                                text = { Text(stringResource(label)) },
                                                trailingIcon = {
                                                    if (state == readState) {
                                                        Icon(Icons.Filled.Check, contentDescription = null)
                                                    }
                                                },
                                                onClick = {
                                                    readStateMenuOpen = false
                                                    onSetReadState(state)
                                                },
                                            )
                                        }
                                    }
                                }
                                IconButton(onClick = { searchActive = true }) {
                                    Icon(Icons.Filled.Search, contentDescription = stringResource(R.string.search))
                                }
                                var profileMenuY by remember { mutableIntStateOf(0) }
                                Box(
                                    Modifier.onGloballyPositioned { coords ->
                                        profileMenuY = (coords.positionInRoot().y + coords.size.height).toInt()
                                    },
                                ) {
                                    IconButton(onClick = { profileMenuOpen = true }) {
                                        Icon(Icons.Filled.MoreVert, contentDescription = null)
                                    }
                                    AppMenu(
                                        expanded = profileMenuOpen,
                                        onDismissRequest = { profileMenuOpen = false },
                                        topOffset = with(LocalDensity.current) { profileMenuY.toDp() },
                                    ) {
                                        DropdownMenuItem(
                                            text = { Text(stringResource(R.string.add_feed)) },
                                            onClick = {
                                                profileMenuOpen = false
                                                showAddFeed = true
                                            },
                                        )
                                        DropdownMenuItem(
                                            text = { Text(stringResource(R.string.refresh)) },
                                            onClick = {
                                                profileMenuOpen = false
                                                onSync()
                                            },
                                        )
                                        DropdownMenuItem(
                                            text = { Text(stringResource(R.string.download_articles)) },
                                            onClick = {
                                                profileMenuOpen = false
                                                onDownloadArticles()
                                            },
                                        )
                                        DropdownMenuItem(
                                            text = { Text(stringResource(R.string.download_images)) },
                                            onClick = {
                                                profileMenuOpen = false
                                                onDownloadImages()
                                            },
                                        )
                                        DropdownMenuItem(
                                            text = { Text(stringResource(R.string.mark_all_read)) },
                                            onClick = {
                                                profileMenuOpen = false
                                                onMarkAllRead()
                                            },
                                        )
                                        // Global "Open with": how an article opens
                                        // from the list. Detailed reader by default.
                                        var openWithMenuY by remember { mutableIntStateOf(0) }
                                        Box(
                                            Modifier.onGloballyPositioned { coords ->
                                                openWithMenuY = (coords.positionInRoot().y + coords.size.height).toInt()
                                            },
                                        ) {
                                            DropdownMenuItem(
                                                text = {
                                                    Text(
                                                        stringResource(R.string.open_with) + ": " +
                                                            stringResource(
                                                                when (openWith) {
                                                                    OpenWith.DETAILED -> R.string.open_with_detailed
                                                                    OpenWith.CHROME_TABS -> R.string.open_with_chrome_tabs
                                                                    OpenWith.EXTERNAL_BROWSER -> R.string.open_with_external_browser
                                                                }
                                                            )
                                                    )
                                                },
                                                onClick = { openWithMenuOpen = true },
                                            )
                                            AppMenu(
                                                expanded = openWithMenuOpen,
                                                onDismissRequest = { openWithMenuOpen = false },
                                                topOffset = with(LocalDensity.current) { openWithMenuY.toDp() },
                                            ) {
                                                OPEN_WITH_OPTIONS.forEach { (label, mode) ->
                                                    DropdownMenuItem(
                                                        text = { Text(stringResource(label)) },
                                                        onClick = {
                                                            openWithMenuOpen = false
                                                            profileMenuOpen = false
                                                            onSetOpenWith(mode)
                                                        },
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        },
                    )
                },
            ) { padding ->
                Box(Modifier.fillMaxSize().padding(padding)) {
                    Column(Modifier.fillMaxSize()) {
                        download?.let { progress ->
                            Column(Modifier.fillMaxWidth()) {
                                LinearProgressIndicator(
                                progress = {
                                    if (progress.total == 0) 0f
                                    else progress.done.toFloat() / progress.total
                                },
                                modifier = Modifier.fillMaxWidth(),
                                )
                                Text(
                                    text = stringResource(
                                        R.string.download_progress,
                                        progress.done,
                                        progress.total,
                                    ),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp),
                                )
                            }
                        }
                    PullToRefreshBox(
                        isRefreshing = syncing,
                        onRefresh = onSync,
                        modifier = Modifier.fillMaxSize(),
                    ) {
                        ArticleList(
                            items = items,
                            feeds = feeds,
                            state = listState,
                            swipeRight = settings.swipeRight,
                            swipeLeft = settings.swipeLeft,
                            feedListStyle = settings.feedListStyle,
                            onToggleRead = onToggleRead,
                            onToggleStarred = onToggleStarred,
                            onItemClick = { item ->
                                when (settings.openWithFor(item.feedId)) {
                                    OpenWith.DETAILED -> {
                                        readerItems = items
                                        readerOpen = true
                                        readerAnchorId = item.id
                                        readerCurrentId = item.id
                                        selectedIndex = items.indexOfFirst { it.id == item.id }.takeIf { it >= 0 }
                                    }
                                    OpenWith.CHROME_TABS -> {
                                        if (openInChromeTabs(context, item.url)) {
                                            onToggleRead(item.id, item.unread)
                                        } else {
                                            readerItems = items
                                            readerOpen = true
                                            readerAnchorId = item.id
                                            readerCurrentId = item.id
                                            selectedIndex = items.indexOfFirst { it.id == item.id }.takeIf { it >= 0 }
                                        }
                                    }
                                    OpenWith.EXTERNAL_BROWSER -> {
                                        if (openExternal(context, item.url)) {
                                            onToggleRead(item.id, item.unread)
                                        } else {
                                            readerItems = items
                                            readerOpen = true
                                            readerAnchorId = item.id
                                            readerCurrentId = item.id
                                            selectedIndex = items.indexOfFirst { it.id == item.id }.takeIf { it >= 0 }
                                        }
                                    }
                                }
                            },
                        )
                    }
                    }
                }
            }
            val readerList = readerItems
            val readerIndex = selectedIndex ?: 0
            val readerItem = readerList?.getOrNull(readerIndex)
            // Slides in from the right and back out, so leaving an article is not a jump.
            AnimatedVisibility(
                visible = readerOpen && readerItem != null,
                enter = slideInHorizontally(animationSpec = tween(300)) { it },
                exit = slideOutHorizontally(animationSpec = tween(300)) { it },
            ) {
                if (readerItem == null || readerList == null) return@AnimatedVisibility
                Reader(
                    items = readerList,
                    initialIndex = readerIndex,
                    feeds = feeds,
                    serverUrl = serverUrl,
                    isDark = isDark,
                    fullContent = fullContent,
                    itemDetails = itemDetails,
                    navigateWithVolume = navigateWithVolume,
                    hideRelated = hideRelated,
                    fetchFullText = settings.fetchFullText,
                    fullTextFeedIds = fullTextFeedIds,
                    onEditFeed = { feedId ->
                        feeds.firstOrNull { it.id == feedId }?.let { feedSettingsFor = it }
                    },
                    onAutoRead = onAutoRead,
                    onLoadDetail = onLoadDetail,
                    onFetchFull = onFetchFull,
                    onBack = { readerOpen = false },
                    onToggleRead = onToggleRead,
                    onToggleStarred = onToggleStarred,
                    onInteractionBlocked = { readerGesturesBlocked = it },
                    onCurrentItemChange = { readerCurrentId = it },
            )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
private fun FeedSettingsDialog(
    feed: FeedEntity,
    folders: List<FolderEntity>,
    fullText: Boolean,
    notify: Boolean,
    onSave: (Long?, Boolean, Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    var folderId by remember { mutableStateOf(feed.folderId) }
    var fullTextEnabled by remember { mutableStateOf(fullText) }
    var notifyEnabled by remember { mutableStateOf(notify) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(feed.title, maxLines = 2, overflow = TextOverflow.Ellipsis) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Text(
                    text = stringResource(R.string.feed_folder),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                FolderOption(
                    label = stringResource(R.string.no_folder),
                    selected = folderId == null,
                    onClick = { folderId = null },
                )
                folders.forEach { folder ->
                    FolderOption(
                        label = folder.name,
                        selected = folderId == folder.id,
                        onClick = { folderId = folder.id },
                    )
                }
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.fetch_full_per_feed),
                            style = MaterialTheme.typography.bodyLarge,
                        )
                        Text(
                            text = stringResource(R.string.fetch_full_per_feed_hint),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    Switch(checked = fullTextEnabled, onCheckedChange = { fullTextEnabled = it })
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            text = stringResource(R.string.feed_notifications),
                            style = MaterialTheme.typography.bodyLarge,
                        )
                    }
                    Switch(checked = notifyEnabled, onCheckedChange = { notifyEnabled = it })
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(folderId, fullTextEnabled, notifyEnabled) }) {
                Text(stringResource(R.string.save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
        },
    )
}

@Composable
private fun FolderOption(label: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
    ) {
        RadioButton(selected = selected, onClick = onClick)
        Spacer(Modifier.width(8.dp))
        Text(text = label, style = MaterialTheme.typography.bodyMedium)
    }
}

// Long-press options for a feed, in the order the user asked for:
// rename, delete, move, notifications, open with.
@Composable
private fun FeedActionsDialog(
    feed: FeedEntity,
    onDismiss: () -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit,
    onMove: () -> Unit,
    onNotifications: () -> Unit,
    onOpenWith: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(feed.title, maxLines = 2, overflow = TextOverflow.Ellipsis) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                FeedActionRow(stringResource(R.string.rename_feed), onRename)
                FeedActionRow(stringResource(R.string.delete_feed), onDelete)
                FeedActionRow(stringResource(R.string.move_feed), onMove)
                FeedActionRow(stringResource(R.string.feed_notifications), onNotifications)
                FeedActionRow(stringResource(R.string.open_with), onOpenWith)
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.close)) }
        },
    )
}

@Composable
private fun FeedActionRow(label: String, onClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 14.dp),
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun FeedRenameDialog(
    feed: FeedEntity,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    var title by remember { mutableStateOf(feed.title) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.rename_feed)) },
        text = {
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                singleLine = true,
                label = { Text(stringResource(R.string.feed_name)) },
            )
        },
        confirmButton = {
            TextButton(
                onClick = { if (title.isNotBlank()) onConfirm(title.trim()) },
                enabled = title.isNotBlank(),
            ) { Text(stringResource(R.string.save)) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
        },
    )
}

@Composable
private fun FeedMoveDialog(
    feed: FeedEntity,
    folders: List<FolderEntity>,
    onConfirm: (Long?) -> Unit,
    onDismiss: () -> Unit,
) {
    var folderId by remember { mutableStateOf(feed.folderId) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.move_feed)) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                FolderOption(
                    label = stringResource(R.string.no_folder),
                    selected = folderId == null,
                    onClick = { folderId = null },
                )
                folders.forEach { folder ->
                    FolderOption(
                        label = folder.name,
                        selected = folderId == folder.id,
                        onClick = { folderId = folder.id },
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(folderId) }) {
                Text(stringResource(R.string.save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
        },
    )
}

@Composable
private fun FeedNotificationsDialog(
    feed: FeedEntity,
    notify: Boolean,
    onConfirm: (Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    var selected by remember { mutableStateOf(if (notify) FeedNotifications.THIS_FEED else FeedNotifications.NONE) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.feed_notifications)) },
        text = {
            Column {
                FeedNotificationOption(
                    label = stringResource(R.string.notifications_none),
                    selected = selected == FeedNotifications.NONE,
                    onClick = { selected = FeedNotifications.NONE },
                )
                FeedNotificationOption(
                    label = stringResource(R.string.notifications_this_feed),
                    selected = selected == FeedNotifications.THIS_FEED,
                    onClick = { selected = FeedNotifications.THIS_FEED },
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(selected == FeedNotifications.THIS_FEED) }) {
                Text(stringResource(R.string.save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
        },
    )
}

@Composable
private fun FeedNotificationOption(label: String, selected: Boolean, onClick: () -> Unit) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = 6.dp),
    ) {
        RadioButton(selected = selected, onClick = onClick)
        Spacer(Modifier.width(8.dp))
        Text(text = label, style = MaterialTheme.typography.bodyMedium)
    }
}

// Per-feed "Open with": the same three modes as the global setting, so one
// feed can be forced to the browser without touching the rest.
@Composable
private fun FeedOpenWithDialog(
    feed: FeedEntity,
    openWith: OpenWith,
    onConfirm: (OpenWith) -> Unit,
    onDismiss: () -> Unit,
) {
    var selected by remember { mutableStateOf(openWith) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(stringResource(R.string.open_with)) },
        text = {
            Column {
                OPEN_WITH_OPTIONS.forEach { (label, mode) ->
                    FeedNotificationOption(
                        label = stringResource(label),
                        selected = selected == mode,
                        onClick = { selected = mode },
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { onConfirm(selected) }) {
                Text(stringResource(R.string.save))
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel)) }
        },
    )
}

@Composable
internal fun ScopeTitleChip(readState: ReadState, onToggle: () -> Unit) {
    // Reads as a control: one tap switches between all and unread.
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHighest)
            .clickable(onClick = onToggle)
            .padding(start = 12.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
    ) {
        Text(
            text = stringResource(
                when (readState) {
                    ReadState.UNREAD -> R.string.read_state_unread
                    ReadState.READ -> R.string.read_state_read
                    ReadState.ALL -> R.string.read_state_all
                },
            ),
            style = MaterialTheme.typography.titleMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false),
        )
        Icon(
            imageVector = Icons.Filled.ArrowDropDown,
            contentDescription = null,
        )
    }
}

@Composable
private fun DrawerContent(
    folders: List<FolderEntity>,
    feeds: List<FeedEntity>,
    scope: Scope,
    unreadCount: Int,
    starredCount: Int,
    onSelectScope: (Scope) -> Unit,
    onFeedActions: (FeedEntity) -> Unit,
    onOpenSettings: () -> Unit,
    onLogoutRequest: () -> Unit,
    expandedFolders: Set<Long>,
    onToggleFolder: (Long) -> Unit,
) {
    Column(Modifier.fillMaxSize()) {
        // OpenCloud coloured band with the app identity, so the drawer reads as
        // part of the suite instead of a bare list.
        Box(
            Modifier
                .fillMaxWidth()
                .background(Color(0xFFE2BAFF))
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF20434F)),
                    contentAlignment = Alignment.Center,
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_launcher_foreground),
                        contentDescription = null,
                        modifier = Modifier.size(52.dp),
                    )
                }
                Spacer(Modifier.width(12.dp))
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF20434F),
                )
            }
        }
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 8.dp, vertical = 8.dp),
        ) {
            // "Todos los artículos" keeps its unread count; right below it, the
            // explicit unread scope with the same number, as News shows it.
            DrawerRow(
                icon = Icons.Outlined.WatchLater,
                label = stringResource(R.string.all_articles),
                badge = unreadCount,
                selected = scope == Scope.All,
                onClick = { onSelectScope(Scope.All) },
            )
            DrawerRow(
                icon = Icons.Outlined.RadioButtonUnchecked,
                label = stringResource(R.string.unread_articles),
                badge = unreadCount,
                selected = scope == Scope.Unread,
                onClick = { onSelectScope(Scope.Unread) },
            )
            // Local articles: everything the device holds (Room), like News
            // Android's "All local articles"; under the 5000-row rotation.
            DrawerRow(
                icon = Icons.Outlined.Download,
                label = stringResource(R.string.local_articles),
                badge = 0,
                selected = scope == Scope.Local,
                onClick = { onSelectScope(Scope.Local) },
            )
            DrawerRow(
                icon = Icons.Filled.Star,
                label = stringResource(R.string.starred),
                badge = starredCount,
                selected = scope == Scope.Starred,
                onClick = { onSelectScope(Scope.Starred) },
            )
            HorizontalDivider(Modifier.padding(vertical = 6.dp))

            feeds.filter { it.folderId == null }.forEach { feed ->
                DrawerFeedRow(feed, scope, onSelectScope, onFeedActions = onFeedActions)
            }

            folders.forEach { folder ->
                val folderFeeds = feeds.filter { it.folderId == folder.id }
                val expanded = folder.id in expandedFolders
                DrawerFolderRow(
                    folder = folder,
                    badge = folderFeeds.sumOf { it.unreadCount }.toInt(),
                    selected = scope == Scope.Folder(folder.id),
                    expanded = expanded,
                    onToggle = { onToggleFolder(folder.id) },
                    onSelect = { onSelectScope(Scope.Folder(folder.id)) },
                )
                if (expanded) {
                    folderFeeds.forEach { feed ->
                        DrawerFeedRow(
                            feed,
                            scope,
                            onSelectScope,
                            onFeedActions = onFeedActions,
                            indented = true,
                        )
                    }
                }
            }
        }

        HorizontalDivider()
        Column(Modifier.padding(horizontal = 8.dp, vertical = 4.dp)) {
            DrawerRow(
                icon = Icons.Outlined.Settings,
                label = stringResource(R.string.settings),
                badge = 0,
                selected = false,
                onClick = onOpenSettings,
            )
            // Logging out was only reachable through Settings > Account at the
            // bottom of the scroll; show it here too (#199).
            DrawerRow(
                icon = Icons.AutoMirrored.Filled.Logout,
                label = stringResource(R.string.log_out),
                badge = 0,
                selected = false,
                onClick = onLogoutRequest,
            )
        }
    }
}

@Composable
private fun DrawerRow(
    icon: ImageVector,
    label: String,
    badge: Int,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(if (selected) MaterialTheme.colorScheme.secondaryContainer else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(10.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        if (badge > 0) {
            Text(
                text = badge.toString(),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun DrawerFolderRow(
    folder: FolderEntity,
    badge: Int,
    selected: Boolean,
    expanded: Boolean,
    onToggle: () -> Unit,
    onSelect: () -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(if (selected) MaterialTheme.colorScheme.secondaryContainer else Color.Transparent)
            .clickable(onClick = onToggle)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        // Chevron: points right when collapsed, down when expanded, like News.
        Icon(
            imageVector = if (expanded) Icons.Filled.ArrowDropDown else Icons.Filled.ChevronRight,
            contentDescription = null,
            modifier = Modifier.size(18.dp),
        )
        Spacer(Modifier.width(4.dp))
        Icon(Icons.Outlined.Folder, contentDescription = null, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(10.dp))
        Text(
            text = folder.name,
            style = MaterialTheme.typography.bodyMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        if (badge > 0) {
            Text(
                text = badge.toString(),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun DrawerFeedRow(
    feed: FeedEntity,
    scope: Scope,
    onSelectScope: (Scope) -> Unit,
    onFeedActions: (FeedEntity) -> Unit,
    indented: Boolean = false,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(if (scope == Scope.Feed(feed.id)) MaterialTheme.colorScheme.secondaryContainer else Color.Transparent)
            .combinedClickable(
                onClick = { onSelectScope(Scope.Feed(feed.id)) },
                onLongClick = { onFeedActions(feed) },
            )
            .padding(start = if (indented) 32.dp else 12.dp, end = 12.dp, top = 6.dp, bottom = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (feed.faviconLink.isNotBlank()) {
            AsyncImage(
                model = feed.faviconLink,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
            )
        } else {
            Icon(Icons.Outlined.Folder, contentDescription = null, modifier = Modifier.size(16.dp))
        }
        Spacer(Modifier.width(10.dp))
        Text(
            text = feed.title,
            style = MaterialTheme.typography.bodyMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        if (feed.unreadCount > 0) {
            Text(
                text = feed.unreadCount.toString(),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun ArticleList(
    items: List<ItemSummary>,
    feeds: List<FeedEntity>,
    state: LazyListState,
    swipeRight: SwipeAction,
    swipeLeft: SwipeAction,
    feedListStyle: FeedListStyle,
    onToggleRead: (Long, Boolean) -> Unit,
    onToggleStarred: (Long, Boolean) -> Unit,
    onItemClick: (ItemSummary) -> Unit,
) {
    if (items.isEmpty()) {
        EmptyArticles()
        return
    }
    val feedById = feeds.associateBy { it.id }
    LazyColumn(state = state, modifier = Modifier.fillMaxSize()) {
        items(items, key = { it.id }) { item ->
            ArticleRow(
                item = item,
                feed = feedById[item.feedId],
                swipeRight = swipeRight,
                swipeLeft = swipeLeft,
                showThumbnail = feedListStyle == FeedListStyle.THUMBNAILS,
                onClick = { onItemClick(item) },
                onToggleRead = onToggleRead,
                onToggleStarred = onToggleStarred,
            )
            HorizontalDivider()
        }
    }
}

// Empty list: a little friendlier than a bare "no articles" line. The icon
// floats and sways gently; the box scrolls so pull-to-refresh still works.
@Composable
private fun EmptyArticles() {
    val motion = rememberInfiniteTransition(label = "empty")
    val float by motion.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "float",
    )
    val sway by motion.animateFloat(
        initialValue = -7f,
        targetValue = 7f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "sway",
    )
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            modifier = Modifier
                .size(112.dp)
                .graphicsLayer {
                    translationY = -float * 10.dp.toPx()
                    rotationZ = sway
                }
                .background(MaterialTheme.colorScheme.secondaryContainer, CircleShape),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.Outlined.Newspaper,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.size(56.dp),
            )
        }
        Spacer(Modifier.height(20.dp))
        Text(
            text = stringResource(R.string.empty_title),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = stringResource(R.string.empty_hint),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun ArticleRow(
    item: ItemSummary,
    feed: FeedEntity?,
    swipeRight: SwipeAction,
    swipeLeft: SwipeAction,
    showThumbnail: Boolean,
    onClick: () -> Unit,
    onToggleRead: (Long, Boolean) -> Unit,
    onToggleStarred: (Long, Boolean) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val density = LocalDensity.current
    var offsetX by remember { mutableFloatStateOf(0f) }
    val commitPx = with(density) { 140.dp.toPx() }
    val revealPx = with(density) { 48.dp.toPx() }
    val thumbnail = if (showThumbnail) item.imageUrl else null

    // Only a full swipe runs the action; a shorter one just springs back.
    val action = when {
        offsetX > revealPx -> swipeRight
        offsetX < -revealPx -> swipeLeft
        else -> SwipeAction.NOTHING
    }

    fun runAction(action: SwipeAction) {
        when (resolveSwipe(action, item)) {
            SwipeOutcome.MARK_READ, SwipeOutcome.MARK_UNREAD -> onToggleRead(item.id, item.unread)
            SwipeOutcome.STAR -> onToggleStarred(item.id, item.starred)
            SwipeOutcome.NONE -> Unit
        }
    }

    Box(Modifier.fillMaxWidth().height(96.dp)) {
        // Hint behind the row: green check for read, amber star for favourite.
        if (action != SwipeAction.NOTHING) {
            val progress = (kotlin.math.abs(offsetX) / commitPx).coerceIn(0f, 1f)
            val (background, icon) = when (action) {
                // Unread rows offer a filled check (mark read), read rows an
                // empty circle (mark unread), mirroring the row badge.
                SwipeAction.READ -> if (item.unread) {
                    Color(0xFF2E7D32) to Icons.Filled.CheckCircle
                } else {
                    Color(0xFF546E7A) to Icons.Outlined.RadioButtonUnchecked
                }
                SwipeAction.STAR -> Color(0xFFFFC107) to Icons.Filled.Star
                SwipeAction.NOTHING -> Color.Transparent to Icons.Filled.CheckCircle
            }
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(background.copy(alpha = 0.25f + 0.75f * progress)),
                contentAlignment = if (offsetX > 0) Alignment.CenterStart else Alignment.CenterEnd,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = Color.White.copy(alpha = 0.6f + 0.4f * progress),
                    modifier = Modifier
                        .padding(horizontal = 24.dp)
                        .size((24 + 8 * progress).dp),
                )
            }
        }
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(96.dp)
                .offset { IntOffset(offsetX.toInt(), 0) }
                .background(MaterialTheme.colorScheme.surface)
                .clickable(onClick = onClick)
                .pointerInput(item.id, item.unread, item.starred, swipeRight, swipeLeft) {
                    detectHorizontalDragGestures(
                        onDragEnd = {
                            val travel = offsetX
                            val target = when {
                                travel >= commitPx -> swipeRight
                                travel <= -commitPx -> swipeLeft
                                else -> SwipeAction.NOTHING
                            }
                            runAction(target)
                            scope.launch {
                                androidx.compose.animation.core.animate(
                                    initialValue = travel,
                                    targetValue = 0f,
                                    animationSpec = tween(180),
                                ) { value, _ -> offsetX = value }
                            }
                        },
                        onHorizontalDrag = { change, amount ->
                            offsetX = (offsetX + amount).coerceIn(-commitPx * 1.3f, commitPx * 1.3f)
                            change.consume()
                        },
                    )
                }
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = if (item.unread) FontWeight.SemiBold else FontWeight.Normal,
                    color = MaterialTheme.colorScheme.onSurface.copy(
                        alpha = if (item.unread) 1f else READ_ALPHA,
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
                Spacer(Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (feed != null) {
                        if (feed.faviconLink.isNotBlank()) {
                            AsyncImage(
                                model = feed.faviconLink,
                                contentDescription = null,
                                modifier = Modifier
                                    .size(14.dp)
                                    .alpha(if (item.unread) 1f else READ_ALPHA),
                            )
                            Spacer(Modifier.width(4.dp))
                        }
                        Text(
                            text = feed.title,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(
                                alpha = if (item.unread) 1f else READ_ALPHA,
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false),
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "·",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(
                                alpha = if (item.unread) 1f else READ_ALPHA,
                            ),
                        )
                        Spacer(Modifier.width(4.dp))
                    }
                    Text(
                        text = relativeTime(item.pubDate).format(context),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(
                            alpha = if (item.unread) 1f else READ_ALPHA,
                        ),
                    )
                }
            }
            if (thumbnail != null) {
                Spacer(Modifier.width(12.dp))
                AsyncImage(
                    model = thumbnail,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(80.dp)
                        .alpha(if (item.unread) 1f else READ_ALPHA)
                        .clip(RoundedCornerShape(8.dp)),
                )
            }
        }
    }
}

// Videos play inline with ExoPlayer. The poster is shown until the user taps it.
private const val READ_ALPHA = 0.55f

// Opens the link in tabs inside Chrome (Custom Tabs), falling back to a plain
// browser intent when Chrome is not installed.
private fun openInChromeTabs(context: android.content.Context, url: String): Boolean {
    if (!app.ocnews.util.isWebUrl(url)) return false
    val uri = Uri.parse(url.trim())
    val intent = try {
        androidx.browser.customtabs.CustomTabsIntent.Builder().build().intent.apply { data = uri }
    } catch (e: Throwable) {
        Intent(Intent.ACTION_VIEW, uri).addCategory(Intent.CATEGORY_BROWSABLE)
    }
    return try {
        context.startActivity(intent)
        true
    } catch (e: Exception) {
        try {
            context.startActivity(
                Intent(Intent.ACTION_VIEW, uri).addCategory(Intent.CATEGORY_BROWSABLE)
            )
            true
        } catch (e2: Exception) {
            false
        }
    }
}

@Composable
private fun Reader(
    items: List<ItemSummary>,
    initialIndex: Int,
    feeds: List<FeedEntity>,
    serverUrl: String,
    isDark: Boolean,
    fullContent: Map<Long, String>,
    itemDetails: Map<Long, ItemEntity>,
    navigateWithVolume: Boolean,
    hideRelated: Boolean,
    fetchFullText: Boolean,
    fullTextFeedIds: Set<Long>,
    onEditFeed: (Long) -> Unit,
    onAutoRead: (Long) -> Unit,
    onLoadDetail: (Long) -> Unit,
    onFetchFull: (Long) -> Unit,
    onBack: () -> Unit,
    onToggleRead: (Long, Boolean) -> Unit,
    onToggleStarred: (Long, Boolean) -> Unit,
    onInteractionBlocked: (Boolean) -> Unit,
    onCurrentItemChange: (Long) -> Unit,
) {
    BackHandler(onBack = onBack)
    if (items.isEmpty()) {
        onBack()
        return
    }
    val pagerState = rememberPagerState(initialPage = initialIndex.coerceIn(0, items.lastIndex)) { items.size }
    // The drawer edge swipe would steal a pan, so it stays closed while reading.
    DisposableEffect(Unit) {
        onInteractionBlocked(true)
        onDispose { onInteractionBlocked(false) }
    }
    val current = items.getOrNull(pagerState.currentPage) ?: items.first()
    LaunchedEffect(pagerState.currentPage) {
        items.getOrNull(pagerState.currentPage)?.let { onCurrentItemChange(it.id) }
    }
    // Opening an article marks it read, unless the user chose to keep it unread.
    LaunchedEffect(current.id) { onAutoRead(current.id) }
    val currentDetail = itemDetails[current.id]
    val feedTitle = feeds.firstOrNull { it.id == current.feedId }?.title

    val keyScope = rememberCoroutineScope()
    val focusRequester = remember { FocusRequester() }
    if (navigateWithVolume) {
        LaunchedEffect(Unit) { focusRequester.requestFocus() }
    }
    Box(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .then(
                if (navigateWithVolume) {
                    Modifier
                        .focusRequester(focusRequester)
                        .focusable()
                        .onPreviewKeyEvent { event ->
                            when (event.key) {
                                // Down goes to the next article, up to the previous one,
                                // matching the Nextcloud News client.
                                Key.VolumeDown -> {
                                    if (event.type == KeyEventType.KeyDown) {
                                        keyScope.launch {
                                            pagerState.animateScrollToPage(
                                                (pagerState.currentPage + 1).coerceAtMost(items.lastIndex)
                                            )
                                        }
                                    }
                                    true
                                }
                                Key.VolumeUp -> {
                                    if (event.type == KeyEventType.KeyDown) {
                                        keyScope.launch {
                                            pagerState.animateScrollToPage(
                                                (pagerState.currentPage - 1).coerceAtLeast(0)
                                            )
                                        }
                                    }
                                    true
                                }
                                else -> false
                            }
                        }
                } else {
                    Modifier
                }
            ),
    ) {
        Column(Modifier.fillMaxSize().statusBarsPadding()) {
            ReaderTopBar(
                item = current,
                unread = currentDetail?.unread ?: current.unread,
                feedTitle = feedTitle,
                onEditFeed = { onEditFeed(current.feedId) },
                onBack = onBack,
                onToggleRead = { onToggleRead(current.id, currentDetail?.unread ?: current.unread) },
                onFetchFull = { onFetchFull(current.id) },
            )
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.weight(1f),
                key = { page -> items[page].id },
                userScrollEnabled = true,
            ) { page ->
                val pageItem = items[page]
                val detail = itemDetails[pageItem.id]
                LaunchedEffect(pageItem.id) {
                    onLoadDetail(pageItem.id)
                    // Feeds marked in their settings, or every feed when the
                    // global option is on, get the full text on open. Feeds
                    // that already send the whole article are left alone.
                    val autoFull = fetchFullText || pageItem.feedId in fullTextFeedIds
                    if (autoFull && !pageItem.feedFullContent && itemDetails[pageItem.id]?.fullBody == null) {
                        onFetchFull(pageItem.id)
                    }
                }
                ReaderPage(
                    item = pageItem,
                    isDark = isDark,
                    body = fullContent[pageItem.id] ?: detail?.fullBody ?: detail?.body,
                    hideRelated = hideRelated,
                    serverUrl = serverUrl,
                    zoomKey = "reader-zoom",
                    // Per page, not from the top bar: reading everything at
                    // once pages across feeds.
                    faviconUrl = feeds.firstOrNull { it.id == pageItem.feedId }?.faviconLink,
                )
            }
        }
        FloatingActions(
            item = current,
            unread = currentDetail?.unread ?: current.unread,
            starred = currentDetail?.starred ?: current.starred,
            onToggleRead = { onToggleRead(current.id, currentDetail?.unread ?: current.unread) },
            onToggleStarred = { onToggleStarred(current.id, currentDetail?.starred ?: current.starred) },
            modifier = Modifier.align(Alignment.BottomEnd).navigationBarsPadding().padding(16.dp),
        )
    }
}

@Composable
private fun ReaderTopBar(
    item: ItemSummary,
    unread: Boolean,
    feedTitle: String?,
    onEditFeed: () -> Unit,
    onBack: () -> Unit,
    onToggleRead: () -> Unit,
    onFetchFull: () -> Unit,
) {
    val context = LocalContext.current
    var menuOpen by remember { mutableStateOf(false) }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
    ) {
        IconButton(onClick = onBack) {
            Icon(
                Icons.Filled.ArrowBack,
                contentDescription = stringResource(R.string.back),
                tint = MaterialTheme.colorScheme.onSurface,
            )
        }
        Text(
            text = feedTitle ?: stringResource(R.string.feed),
            style = MaterialTheme.typography.titleMedium,
            maxLines = 1,
            color = MaterialTheme.colorScheme.onSurface,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        IconButton(
            onClick = {
                val send = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_SUBJECT, item.title)
                    putExtra(Intent.EXTRA_TEXT, item.url)
                }
                context.startActivity(Intent.createChooser(send, null))
            },
        ) {
            Icon(
                Icons.Outlined.Share,
                contentDescription = stringResource(R.string.share),
                tint = MaterialTheme.colorScheme.onSurface,
            )
        }
        var menuY by remember { mutableIntStateOf(0) }
        Box(
            Modifier.onGloballyPositioned { coords ->
                menuY = (coords.positionInRoot().y + coords.size.height).toInt()
            },
        ) {
            IconButton(onClick = { menuOpen = true }) {
                Icon(
                    Icons.Filled.MoreVert,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurface,
                )
            }
            AppMenu(
                expanded = menuOpen,
                onDismissRequest = { menuOpen = false },
                // The icon sits 12dp above the bottom of its 48dp button box:
                // open at the glyph's lower edge so the card stays close to it.
                topOffset = with(LocalDensity.current) { (menuY - 12.dp.toPx()).coerceAtLeast(0f).toDp() },
                endPadding = 4.dp,
            ) {
                if (!item.feedFullContent) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.fetch_full)) },
                        onClick = {
                            menuOpen = false
                            onFetchFull()
                        },
                    )
                }
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.feed_settings)) },
                    onClick = {
                        menuOpen = false
                        onEditFeed()
                    },
                )
                DropdownMenuItem(
                    text = { Text(stringResource(R.string.open_original)) },
                    onClick = {
                        menuOpen = false
                        openExternal(context, item.url)
                    },
                )
                DropdownMenuItem(
                    text = {
                        Text(
                            stringResource(
                                if (unread) R.string.mark_read else R.string.mark_unread
                            )
                        )
                    },
                    onClick = {
                        menuOpen = false
                        onToggleRead()
                    },
                )
            }
        }
    }
}

@Composable
private fun ReaderPage(
    item: ItemSummary,
    isDark: Boolean,
    body: String?,
    hideRelated: Boolean,
    serverUrl: String,
    zoomKey: String,
    faviconUrl: String? = null,
) {
    val context = LocalContext.current
    val fontScale = LocalDensity.current.fontScale
    val meta = relativeTime(item.pubDate).format(context)
    val html = remember(item.id, body, isDark, fontScale, hideRelated, meta, faviconUrl) {
        body?.let {
            readerHtml(
                title = item.title,
                author = item.author,
                meta = meta,
                heroUrl = item.imageUrl,
                body = it,
                isDark = isDark,
                fontPx = READER_BASE_FONT_PX * fontScale,
                hideRelated = hideRelated,
                faviconUrl = faviconUrl,
            )
        }
    }
    if (html == null) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
            CircularProgressIndicator(Modifier.padding(top = 8.dp))
        }
        return
    }
    var webView by remember(item.id) { mutableStateOf<WebView?>(null) }
    // The pager moves whole articles, so the zoom of the one being read is kept
    // here and applied again when the page loads, instead of living in the view.
    val pageZoom = rememberSaveable(zoomKey) { mutableFloatStateOf(1f) }
    val pageScroll = rememberSaveable(zoomKey) { mutableIntStateOf(0) }
    AndroidView(
        // An opaque page of its own: while it is magnified the neighbours of the
        // pager must not show through, and the zoom must stay inside this page.
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .clipToBounds(),
        factory = { ctx ->
            WebView(ctx).apply {
                // The body is sanitized by the backend: no scripts are needed, and
                // the page must not reach the file system.
                settings.javaScriptEnabled = false
                settings.domStorageEnabled = false
                settings.allowFileAccess = false
                settings.allowContentAccess = false
                // Native pinch zoom, the way the Nextcloud News app does it.
                settings.setSupportZoom(true)
                settings.builtInZoomControls = true
                settings.displayZoomControls = false
                settings.loadWithOverviewMode = true
                settings.useWideViewPort = true
                isVerticalScrollBarEnabled = false
                setBackgroundColor(android.graphics.Color.TRANSPARENT)
                var downX = 0f
                var downY = 0f
                var decided = DragAxis.NONE
                val touchSlop = android.view.ViewConfiguration.get(ctx).scaledTouchSlop
                // The magnified article keeps the drag while it still has somewhere
                // to go sideways. Once it reaches the edge, the pager takes over and
                // the next swipe changes article, as in the official reader.
                // The article keeps the drag only while, once magnified, it can still
                // scroll sideways. At the edge the pager gets it and the next swipe
                // changes article, keeping the zoom. Nothing else blocks the pager,
                // so a tap never moves between articles.
                setOnTouchListener { view, event ->
                    val page = view as WebView
                    when (event.actionMasked) {
                        MotionEvent.ACTION_DOWN -> {
                            downX = event.x
                            downY = event.y
                            decided = DragAxis.NONE
                            view.parent?.requestDisallowInterceptTouchEvent(false)
                        }
                        MotionEvent.ACTION_MOVE -> {
                            if (page.scale > 1.01f) {
                                pageZoom.floatValue = page.scale
                                pageScroll.intValue = page.scrollX
                            }
                            if (decided == DragAxis.NONE) {
                                decided = dragAxis(
                                    dx = event.x - downX,
                                    dy = event.y - downY,
                                    slop = touchSlop.toFloat(),
                                )
                            }
                            view.parent?.requestDisallowInterceptTouchEvent(
                                !pagerShouldTake(
                                    axis = decided,
                                    scale = page.scale,
                                    canScrollLeft = page.canScrollHorizontally(-1),
                                    canScrollRight = page.canScrollHorizontally(1),
                                ),
                            )
                        }
                    }
                    false
                }
                webViewClient = object : WebViewClient() {
                    override fun onPageFinished(view: WebView, url: String?) {
                        super.onPageFinished(view, url)
                        val remembered = pageZoom.floatValue
                        if (remembered > 1.01f) {
                            view.zoomBy(remembered / view.scale)
                            view.post {
                                view.scrollTo(pageScroll.intValue, view.scrollY)
                            }
                        }
                    }

                    override fun shouldOverrideUrlLoading(
                        view: WebView,
                        request: WebResourceRequest,
                    ): Boolean {
                        val url = request.url
                        // Article images are signed proxy paths of this server and
                        // load in place; anything else leaves the app, and only
                        // web links do (the body comes from the feed author).
                        val sameServer = url.host != null &&
                            url.host.equals(Uri.parse(serverUrl).host, ignoreCase = true)
                        if (sameServer && url.path?.contains("/img") == true) return false
                        openExternal(ctx, url.toString())
                        return true
                    }
                }
                webView = this
            }
        },
        update = { web ->
            if (web.tag != html) {
                web.tag = html
                web.loadDataWithBaseURL(serverUrl, html, "text/html", "utf-8", null)
            }
        },
    )
    DisposableEffect(item.id) {
        onDispose {
            webView?.let { view ->
                view.stopLoading()
                view.destroy()
            }
            webView = null
        }
    }
}

@Composable
private fun FloatingActions(
    item: ItemSummary,
    unread: Boolean,
    starred: Boolean,
    onToggleRead: () -> Unit,
    onToggleStarred: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.primaryContainer,
        tonalElevation = 6.dp,
    ) {
        Row(Modifier.padding(horizontal = 4.dp)) {
            IconButton(onClick = onToggleStarred) {
                Icon(
                    imageVector = if (starred) Icons.Filled.Star else Icons.Outlined.StarBorder,
                    contentDescription = stringResource(R.string.star),
                    tint = if (starred) StarGold else LocalContentColor.current,
                )
            }
            IconButton(onClick = onToggleRead) {
                Icon(
                    imageVector = if (unread) Icons.Outlined.RadioButtonUnchecked else Icons.Filled.CheckCircle,
                    contentDescription = stringResource(
                        if (unread) R.string.mark_read else R.string.mark_unread
                    ),
                    tint = if (unread) LocalContentColor.current else MaterialTheme.colorScheme.primary,
                )
            }
            IconButton(
                onClick = {
                    openExternal(context, item.url)
                },
            ) {
                Icon(
                    Icons.Outlined.OpenInNew,
                    contentDescription = stringResource(R.string.open_in_browser),
                )
            }
        }
    }
}

@Composable
private fun scopeLabel(scope: Scope, folders: List<FolderEntity>): String = when (scope) {
    Scope.All -> stringResource(R.string.all_articles)
    Scope.Unread -> stringResource(R.string.unread_articles)
    Scope.Local -> stringResource(R.string.local_articles)
    Scope.Starred -> stringResource(R.string.starred)
    is Scope.Feed -> stringResource(R.string.feed)
    is Scope.Folder -> folders.firstOrNull { it.id == scope.id }?.name ?: stringResource(R.string.feed)
}

// The drawer takes 90% of the screen width, like the News drawer the user
// asked for: wide enough for long folder and feed names.
private const val DRAWER_WIDTH_FRACTION = 0.9f

private fun drawerWidth(screenWidthDp: Int): Dp {
    val width = if (screenWidthDp > 0) screenWidthDp.toFloat() else 360f
    return (width * DRAWER_WIDTH_FRACTION).dp
}
