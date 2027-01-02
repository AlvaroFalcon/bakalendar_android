package com.frostfel.animelist.notifications

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.testing.WorkManagerTestInitHelper
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.time.ZonedDateTime
import java.util.concurrent.TimeUnit

@RunWith(RobolectricTestRunner::class)
class DailySummaryScheduleTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val workManager get() = WorkManager.getInstance(context)

    // Tomorrow, so that the times set here are in the future for WorkManager too.
    private val morning = ZonedDateTime.now().plusDays(1).withHour(10).withMinute(0).withSecond(0).withNano(0)

    @Before
    fun setUp() = WorkManagerTestInitHelper.initializeTestWorkManager(context)

    private fun work(): WorkInfo = workManager
        .getWorkInfosForUniqueWork(FavouritesNotificationScheduler.WORK_NAME).get().single()

    private fun enqueueFor(time: ZonedDateTime) {
        val request = PeriodicWorkRequestBuilder<FavouritesAiringWorker>(1, TimeUnit.DAYS)
            .setNextScheduleTimeOverride(time.toInstant().toEpochMilli()).build()
        workManager.enqueueUniquePeriodicWork(
            FavouritesNotificationScheduler.WORK_NAME, ExistingPeriodicWorkPolicy.KEEP, request
        ).result.get()
    }

    private fun assertNext(expected: ZonedDateTime) =
        assertEquals(expected.toInstant().toEpochMilli(), work().nextScheduleTimeMillis)

    @Test
    fun theFirstTimeItIsSetForTheNextMorning() = runBlocking {
        FavouritesNotificationScheduler.schedule(context, morning.minusHours(2))
        assertNext(morning)
    }

    @Test
    fun openingTheAppFixesATimeThatHasDrifted() = runBlocking {
        enqueueFor(morning.plusHours(14).plusMinutes(27))
        val id = work().id
        FavouritesNotificationScheduler.schedule(context, morning.plusHours(3))
        assertNext(morning.plusDays(1))
        assertEquals(id, work().id)
    }

    @Test
    fun aLateSummaryIsNotSkipped() = runBlocking {
        enqueueFor(morning)
        FavouritesNotificationScheduler.schedule(context, morning.plusMinutes(5))
        assertNext(morning)
    }

    @Test
    fun aLateRunDoesNotDelayTheNextOne() = runBlocking {
        enqueueFor(morning)
        FavouritesNotificationScheduler.scheduleNext(context, morning.plusHours(14))
        assertNext(morning.plusDays(1))
    }
}
