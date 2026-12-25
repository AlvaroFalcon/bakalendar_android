package com.frostfel.animelist.notifications

import android.app.AlarmManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Looper
import android.Manifest
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.frostfel.animelist.MainActivity
import com.frostfel.animelist.data.repository.impl.AnimeDbRepositoryImpl
import com.frostfel.animelist.data.storage.AppDatabase
import com.frostfel.animelist.model.Aired
import com.frostfel.animelist.model.Broadcast
import com.frostfel.animelist.testing.Fixtures
import com.frostfel.animelist.views.anime_detail.AnimeDetailActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.shadows.ShadowAlarmManager
import java.time.ZoneId
import java.time.ZonedDateTime

@RunWith(RobolectricTestRunner::class)
class EpisodeAlertSchedulerTest {
    private val context = ApplicationProvider.getApplicationContext<android.app.Application>()
    private val alarms = context.getSystemService(AlarmManager::class.java)
    private val notifications = context.getSystemService(NotificationManager::class.java)
    private lateinit var db: AppDatabase
    private lateinit var favourites: AnimeDbRepositoryImpl
    private lateinit var scheduler: EpisodeAlertScheduler

    // Far enough in the future for starredAt (the real clock) to be earlier.
    private val friday2300 = ZonedDateTime.of(2040, 10, 5, 23, 0, 0, 0, ZoneId.of("Asia/Tokyo"))
    private var now = friday2300.minusHours(3)

    @Before
    fun setUp() {
        db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java).allowMainThreadQueries().build()
        favourites = AnimeDbRepositoryImpl(db.animeDao())
        scheduler = newScheduler()
        shadowOf(context).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        ShadowAlarmManager.setCanScheduleExactAlarms(true)
        runBlocking { db.animeDao().insertAll(listOf(anime(1, "Frieren"), anime(2, "Mushoku"))) }
    }

    @After
    fun tearDown() = db.close()

    private fun newScheduler() =
        EpisodeAlertScheduler(context, favourites, EpisodeAlertStore(context)).also { it.clock = { now } }

    private fun anime(id: Int, title: String) = Fixtures.anime(id, title).copy(
        broadcast = Broadcast("Fridays", "23:00", "Asia/Tokyo", null),
        aired = Aired(null, null, null),
        page = id
    )

    private fun alarm() = shadowOf(alarms).scheduledAlarms.singleOrNull()

    private fun alerts() = shadowOf(notifications).allNotifications
        .filter { it.channelId == FavouritesNotifier.EPISODE_CHANNEL_ID }

    @Test
    fun setsAnExactAlarmForTheNextBroadcastAndAnnouncesItOnce() = runBlocking {
        favourites.setStarred(1, true)
        scheduler.update()
        assertEquals(friday2300.toInstant().toEpochMilli(), alarm()!!.triggerAtMs)
        assertEquals(0L, alarm()!!.windowLengthMs)
        assertTrue(alarm()!!.isAllowWhileIdle)
        assertEquals(0, alerts().size)

        now = friday2300
        scheduler.update()
        assertEquals(1, alerts().size)
        assertEquals(friday2300.plusWeeks(1).toInstant().toEpochMilli(), alarm()!!.triggerAtMs)

        notifications.cancelAll()
        now = friday2300.plusMinutes(5)
        newScheduler().update() // as after a restart
        assertEquals(0, alerts().size)
    }

    @Test
    fun withoutAccessTheAlarmIsInexactButStillSet() = runBlocking {
        ShadowAlarmManager.setCanScheduleExactAlarms(false)
        favourites.setStarred(1, true)
        scheduler.update()
        assertEquals(friday2300.toInstant().toEpochMilli(), alarm()!!.triggerAtMs)
        assertTrue(alarm()!!.windowLengthMs != 0L)
        assertTrue(alarm()!!.isAllowWhileIdle)

        ShadowAlarmManager.setCanScheduleExactAlarms(true)
        scheduler.update()
        assertEquals(0L, alarm()!!.windowLengthMs)
    }

    @Test
    fun theFirstCheckAfterUpdatingAnnouncesNothing() = runBlocking {
        favourites.setStarred(1, true)
        now = friday2300.plusHours(1)
        scheduler.update()
        assertEquals(0, alerts().size)
    }

    @Test
    fun theAlertSaysWhenItWasScheduledAndOpensTheAnime() = runBlocking {
        favourites.setStarred(1, true)
        favourites.setStarred(2, true)
        scheduler.update()
        now = friday2300
        scheduler.update()

        assertEquals(setOf("Frieren", "Mushoku"), alerts().map { it.extras.getString(Notification.EXTRA_TITLE) }.toSet())
        val alert = alerts().single { it.extras.getString(Notification.EXTRA_TITLE) == "Frieren" }
        val time = FavouritesNotifier.formatAiringTime(context, friday2300)
        assertEquals(
            "Scheduled on Japanese TV: $time (your time). Streaming platforms may have it later.",
            alert.extras.getCharSequence(Notification.EXTRA_TEXT).toString()
        )
        val intents = shadowOf(alert.contentIntent).savedIntents
        assertEquals(
            listOf(MainActivity::class.java.name, AnimeDetailActivity::class.java.name),
            intents.map { it.component!!.className }
        )
        assertEquals(1, intents.last().getIntExtra(AnimeDetailActivity.ANIME_ID_EXTRA, -1))
    }

    @Test
    fun changingFavouritesMovesOrRemovesTheAlarm() {
        val job = scheduler.start(CoroutineScope(Dispatchers.Default))
        try {
            runBlocking { favourites.setStarred(1, true) }
            waitFor { alarm() != null }
            runBlocking { db.animeDao().insertAll(listOf(anime(1, "Frieren").copy(broadcast = Broadcast("Fridays", "22:00", "Asia/Tokyo", null)))) }
            waitFor { alarm()?.triggerAtMs == friday2300.minusHours(1).toInstant().toEpochMilli() }
            runBlocking { favourites.setStarred(1, false) }
            waitFor { alarm() == null }
        } finally {
            job.cancel()
        }
    }

    @Test
    fun withoutNotificationPermissionNothingIsShown() = runBlocking {
        shadowOf(context).denyPermissions(Manifest.permission.POST_NOTIFICATIONS)
        favourites.setStarred(1, true)
        scheduler.update()
        now = friday2300
        scheduler.update()
        assertEquals(0, alerts().size)
    }

    @Test
    fun theDailySummaryBecomesSilent() {
        notifications.createNotificationChannel(
            NotificationChannel(FavouritesNotifier.CHANNEL_ID, "old", NotificationManager.IMPORTANCE_HIGH)
        )
        FavouritesNotifier.createChannels(context)
        assertEquals(
            NotificationManager.IMPORTANCE_HIGH,
            notifications.getNotificationChannel(FavouritesNotifier.EPISODE_CHANNEL_ID).importance
        )
        // Robolectric replaces the channel; Android only lowers it if the user has not changed it.
        assertEquals(
            NotificationManager.IMPORTANCE_LOW,
            notifications.getNotificationChannel(FavouritesNotifier.CHANNEL_ID).importance
        )
    }

    @Test
    fun theReceiverIsRegisteredForEveryEventThatDropsOrUnlocksAlarms() {
        listOf(
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            AlarmManager.ACTION_SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED
        ).forEach { action ->
            val receivers = context.packageManager
                .queryBroadcastReceivers(Intent(action).setPackage(context.packageName), 0)
                .map { it.activityInfo.name }
            assertTrue(action, EpisodeAlertReceiver::class.java.name in receivers)
        }
        val requested = context.packageManager
            .getPackageInfo(context.packageName, PackageManager.GET_PERMISSIONS).requestedPermissions!!.toList()
        assertTrue(Manifest.permission.SCHEDULE_EXACT_ALARM in requested)
        assertFalse(Manifest.permission.USE_EXACT_ALARM in requested)
    }

    private fun waitFor(condition: () -> Boolean) {
        repeat(200) {
            shadowOf(Looper.getMainLooper()).idle()
            if (condition()) return
            Thread.sleep(20)
        }
        throw AssertionError("condition not met")
    }
}
