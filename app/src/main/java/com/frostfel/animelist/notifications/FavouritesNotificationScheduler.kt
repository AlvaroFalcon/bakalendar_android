package com.frostfel.animelist.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.await
import kotlinx.coroutines.flow.first
import java.time.Duration
import java.time.LocalTime
import java.time.ZonedDateTime
import java.util.concurrent.TimeUnit

/**
 * Schedules the daily "airing in the next 24 hours" check with WorkManager, which survives
 * reboots and app updates (the old AlarmManager alarm did not).
 */
object FavouritesNotificationScheduler {
    internal const val WORK_NAME = "favourites_airing_daily"
    private val NOTIFY_AT: LocalTime = LocalTime.of(10, 0)

    suspend fun schedule(context: Context, now: ZonedDateTime = ZonedDateTime.now()) {
        FavouritesNotifier.createChannels(context)
        cancelLegacyAlarm(context)
        val scheduledFor = WorkManager.getInstance(context)
            .getWorkInfosForUniqueWorkFlow(WORK_NAME).first()
            .firstOrNull { !it.state.isFinished }?.nextScheduleTimeMillis
        // Today's summary is late and about to run: moving it would skip it. It sets the next one.
        if (scheduledFor != null && scheduledFor <= now.toInstant().toEpochMilli()) return
        scheduleNext(context, now)
    }

    /**
     * Sets the next summary for the next 10:00. WorkManager counts each period from the end of the
     * previous run, so without this every delay would add up and the time would drift. It waits until
     * the time is saved: a run that ended first would leave its own.
     */
    suspend fun scheduleNext(context: Context, now: ZonedDateTime = ZonedDateTime.now()) {
        val next = now.plus(delayUntilNext(NOTIFY_AT, now))
        val request = PeriodicWorkRequestBuilder<FavouritesAiringWorker>(1, TimeUnit.DAYS)
            .setNextScheduleTimeOverride(next.toInstant().toEpochMilli())
            .build()
        WorkManager.getInstance(context)
            .enqueueUniquePeriodicWork(WORK_NAME, ExistingPeriodicWorkPolicy.UPDATE, request)
            .await()
    }

    internal fun delayUntilNext(time: LocalTime, now: ZonedDateTime): Duration {
        var next = now.with(time).withSecond(0).withNano(0)
        if (!next.isAfter(now)) next = next.plusDays(1)
        return Duration.between(now, next)
    }

    /** Versions before 1.8 used a repeating alarm on AnimeAlertAlarm; remove it. */
    private fun cancelLegacyAlarm(context: Context) {
        val intent = Intent().setComponent(
            ComponentName(context.packageName, "com.frostfel.animelist.broadcast.AnimeAlertAlarm")
        )
        val pending = PendingIntent.getBroadcast(
            context, 0, intent, PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        ) ?: return
        context.getSystemService(AlarmManager::class.java).cancel(pending)
        pending.cancel()
    }
}
