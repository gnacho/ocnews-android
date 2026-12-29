package app.ocnews.notify

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import app.ocnews.MainActivity
import app.ocnews.R
import app.ocnews.data.local.FeedEntity
import app.ocnews.data.local.ItemEntity

// Posts one notification per feed that has new unread articles and is marked
// for notifications. Nothing is posted for a feed the user did not opt in to.
class FeedNotifier(private val context: Context) {

    fun notifyNewItems(items: List<ItemEntity>, feeds: List<FeedEntity>, notifyFeedIds: Set<Long>) {
        if (notifyFeedIds.isEmpty() || items.isEmpty()) return
        if (!canNotify()) return
        ensureChannel()

        val byFeed = items.filter { it.unread }.groupBy { it.feedId }
        for ((feedId, unread) in byFeed) {
            if (feedId !in notifyFeedIds) continue
            val feed = feeds.firstOrNull { it.id == feedId } ?: continue
            val newest = unread.maxByOrNull { it.pubDate } ?: continue
            val count = unread.size
            val text = if (count == 1) newest.title
            else context.resources.getQuantityString(R.plurals.notify_new_articles, count, count)

            val intent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val pending = PendingIntent.getActivity(
                context,
                feedId.toInt(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            val notification = NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.ic_launcher_foreground)
                .setContentTitle(feed.title)
                .setContentText(text)
                .setStyle(NotificationCompat.BigTextStyle().bigText(text))
                .setAutoCancel(true)
                .setContentIntent(pending)
                .setNumber(count)
                .build()

            try {
                NotificationManagerCompat.from(context).notify(feedId.toInt(), notification)
            } catch (e: SecurityException) {
                // Permission withdrawn between the check and the call.
                return
            }
        }
    }

    private fun canNotify(): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return false
        }
        return NotificationManagerCompat.from(context).areNotificationsEnabled()
    }

    private fun ensureChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (manager.getNotificationChannel(CHANNEL_ID) != null) return
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.notification_channel_name),
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply {
            description = context.getString(R.string.notification_channel_description)
        }
        manager.createNotificationChannel(channel)
    }

    companion object {
        const val CHANNEL_ID = "new_articles"
    }
}
