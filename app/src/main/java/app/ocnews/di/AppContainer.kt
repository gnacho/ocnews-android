package app.ocnews.di

import android.content.Context
import androidx.room.Room
import app.ocnews.data.local.OcnewsDatabase
import app.ocnews.data.remote.ApiClient
import app.ocnews.data.remote.Credentials
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import app.ocnews.data.repo.ImagePrefetcher
import app.ocnews.data.repo.NetworkStatus
import app.ocnews.data.repo.NewsRepository
import app.ocnews.data.session.DataStoreSessionStore
import app.ocnews.data.session.SessionStore
import app.ocnews.data.settings.DataStoreSettingsStore
import app.ocnews.data.settings.SettingsStore
import app.ocnews.update.ApkUpdateInstaller
import app.ocnews.update.DataStoreUpdateStore
import app.ocnews.update.GitHubReleases
import app.ocnews.update.GitHubUpdateRepository
import app.ocnews.update.UpdateInstaller
import app.ocnews.update.UpdateRepository
import app.ocnews.notify.FeedNotifier
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

// Manual DI (no Hilt for the MVP): a single graph owned by the Application.
class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    private val database: OcnewsDatabase = Room.databaseBuilder(
        appContext,
        OcnewsDatabase::class.java,
        "ocnews.db",
    ).addMigrations(OcnewsDatabase.MIGRATION_1_2, OcnewsDatabase.MIGRATION_2_3, OcnewsDatabase.MIGRATION_3_4).build()

    val sessionStore: SessionStore = DataStoreSessionStore(appContext)

    val settingsStore: SettingsStore = DataStoreSettingsStore(appContext)

    val networkStatus: NetworkStatus = NetworkStatus {
        val cm = appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        val caps = cm?.getNetworkCapabilities(cm.activeNetwork)
        caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
    }

    val imagePrefetcher: ImagePrefetcher = ImagePrefetcher { url ->
        val request = coil3.request.ImageRequest.Builder(appContext).data(url).build()
        coil3.SingletonImageLoader.get(appContext).execute(request)
        Unit
    }

    val notifier: FeedNotifier = FeedNotifier(appContext)

    val repository: NewsRepository = NewsRepository(
        sessionStore = sessionStore,
        folderDao = database.folderDao(),
        feedDao = database.feedDao(),
        itemDao = database.itemDao(),
        apiFactory = { session ->
            ApiClient.create(session.baseUrl) { Credentials(session.username, session.token) }
        },
        onNewItems = { items, feeds, notifyFeedIds -> notifier.notifyNewItems(items, feeds, notifyFeedIds) },
        notifyFeedIds = { settingsStore.settings.first().notifyFeedIds },
    )

    fun start() {
        // Nothing to start here yet; kept so the Application boot stays a single call.
    }

    // The updater talks to GitHub only: no credentials, no interceptors of the News API.
    private val updateHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    val updateInstaller: UpdateInstaller by lazy {
        ApkUpdateInstaller(appContext, updateHttpClient)
    }

    val updateRepository: UpdateRepository by lazy {
        GitHubUpdateRepository(
            fetchReleases = {
                withContext(Dispatchers.IO) {
                    GitHubReleases.fetch(updateHttpClient, UPDATE_OWNER, UPDATE_REPO)
                }
            },
            store = DataStoreUpdateStore(appContext),
        )
    }

    // Moves a legacy plaintext token into the encrypted store (one-time).
    suspend fun migrateLegacyToken() {
        (sessionStore as? DataStoreSessionStore)?.migrateLegacyToken()
    }

    private companion object {
        /** The repository the app's releases are published from. */
        const val UPDATE_OWNER = "gnacho"
        const val UPDATE_REPO = "ocnews-android"
    }
}
