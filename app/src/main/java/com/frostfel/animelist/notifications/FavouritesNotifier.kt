package com.frostfel.animelist.notifications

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
import androidx.core.app.TaskStackBuilder
import androidx.core.content.ContextCompat
import com.frostfel.animelist.MainActivity
import com.frostfel.animelist.R
import com.frostfel.animelist.views.anime_detail.AnimeDetailActivity
import com.frostfel.animelist.views.utils.quantityText
import com.frostfel.animelist.views.utils.timeText
import com.frostfel.animelist.views.utils.weekdayText
import java.time.LocalDate
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.TextStyle

object FavouritesNotifier {
    const val CHANNEL_ID = "fav_anime"
    const val EPISODE_CHANNEL_ID = "episode_alerts"
    const val EPISODE_TAG = "episode"
    private const val NOTIFICATION_ID = 1

    /** Also updates the names, and silences the daily summary unless the user changed that channel. */
    fun createChannels(context: Context) {
        val episodes = NotificationChannel(
            EPISODE_CHANNEL_ID,
            context.getString(R.string.episode_channel_name),
            NotificationManager.IMPORTANCE_HIGH
        ).apply { description = context.getString(R.string.episode_channel_description) }
        val summary = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.notification_channel_name),
            NotificationManager.IMPORTANCE_LOW
        ).apply { description = context.getString(R.string.notification_channel_description) }
        context.getSystemService(NotificationManager::class.java)
            .createNotificationChannels(listOf(episodes, summary))
    }

    /** One alert per anime. It says when the broadcast was scheduled, not that it can be watched. */
    fun notifyEpisode(context: Context, episode: UpcomingEpisode) {
        if (!canNotify(context)) return
        createChannels(context)
        val anime = episode.anime
        val text = context.getString(R.string.episode_alert_text, formatAiringTime(context, episode.airsAt))
        val openDetail = TaskStackBuilder.create(context)
            .addNextIntent(Intent(context, MainActivity::class.java))
            .addNextIntent(AnimeDetailActivity.intent(context, anime.malId))
            .getPendingIntent(anime.malId, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val notification = NotificationCompat.Builder(context, EPISODE_CHANNEL_ID)
            .setContentTitle(anime.title ?: context.getString(R.string.app_name))
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setSmallIcon(R.drawable.ic_star)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(openDetail)
            .build()
        try {
            NotificationManagerCompat.from(context).notify(EPISODE_TAG, anime.malId, notification)
        } catch (e: SecurityException) {
            // Permission revoked between the check and the call.
        }
    }

    fun notify(context: Context, upcoming: List<UpcomingEpisode>) {
        if (upcoming.isEmpty() || !canNotify(context)) return
        // Android keeps the channels' texts: this also updates them if the language changed.
        createChannels(context)

        val times = upcoming.map { formatAiringTime(context, it.airsAt) }
        val lines = upcoming.zip(times).map { (episode, time) ->
            context.getString(R.string.notification_line, episode.anime.title ?: "", time)
        }
        val count = upcoming.size
        val text = lines.singleOrNull()
            ?: context.quantityText(R.plurals.notification_summary, count)
        val style = NotificationCompat.InboxStyle()
        lines.forEach(style::addLine)

        val openApp = PendingIntent.getActivity(
            context,
            0,
            Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setContentTitle(context.getString(if (count == 1) R.string.notification_title_one else R.string.notification_title_several))
            .setContentText(text)
            .setStyle(if (upcoming.size > 1) style else NotificationCompat.BigTextStyle().bigText(text))
            .setSmallIcon(R.drawable.ic_star)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .setContentIntent(openApp)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
        } catch (e: SecurityException) {
            // Permission revoked between the check and the call.
        }
    }

    private fun canNotify(context: Context): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) return false
        return NotificationManagerCompat.from(context).areNotificationsEnabled()
    }

    /** "16:00" for today, "Sat 01:05" otherwise, in the user's timezone. */
    internal fun formatAiringTime(
        context: Context,
        airsAt: ZonedDateTime,
        zone: ZoneId = ZoneId.systemDefault()
    ): String {
        val local = airsAt.withZoneSameInstant(zone)
        val time = context.timeText(local)
        return if (local.toLocalDate() == LocalDate.now(zone)) time
        else "${context.weekdayText(local.dayOfWeek, TextStyle.SHORT)} $time"
    }
}
