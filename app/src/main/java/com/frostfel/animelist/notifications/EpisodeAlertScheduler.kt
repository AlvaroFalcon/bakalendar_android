package com.frostfel.animelist.notifications

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import com.frostfel.animelist.data.repository.AnimeDbRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import timber.log.Timber
import java.time.ZonedDateTime
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Announces each favourite at its broadcast time. Only one alarm is set, for the next broadcast;
 * when it fires, [update] announces what is due and sets the following one.
 */
@Singleton
class EpisodeAlertScheduler @Inject constructor(
    @ApplicationContext private val context: Context,
    private val animeDbRepository: AnimeDbRepository,
    private val store: EpisodeAlertStore,
) {
    internal var clock: () -> ZonedDateTime = ZonedDateTime::now
    private val mutex = Mutex()

    /** Updates now and whenever favourites or their schedules change, while the process lives. */
    fun start(scope: CoroutineScope): Job = scope.launch {
        animeDbRepository.getAllFavFlow().distinctUntilChanged().collect {
            try {
                update()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Timber.e(e, "Could not update the episode alerts")
            }
        }
    }

    /** Safe to call at any time: it never repeats an alert and replaces the previous alarm. */
    suspend fun update() = mutex.withLock {
        val favourites = animeDbRepository.getAllFav()
        val now = clock()
        val due = store.lastCheck
            ?.let { favourites.dueEpisodes(it, now, store.lastAlerts) }
            .orEmpty()
        store.save(now.toInstant(), due)
        due.forEach { FavouritesNotifier.notifyEpisode(context, it) }
        setAlarm(favourites.nextAlertAfter(now))
    }

    private fun setAlarm(at: ZonedDateTime?) {
        val alarms = context.getSystemService(AlarmManager::class.java)
        val pending = PendingIntent.getBroadcast(
            context,
            0,
            Intent(context, EpisodeAlertReceiver::class.java).setAction(EpisodeAlertReceiver.ACTION_EPISODE),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        if (at == null) {
            alarms.cancel(pending)
            return
        }
        val millis = at.toInstant().toEpochMilli()
        try {
            if (ExactAlarmAccess.isGranted(context)) {
                alarms.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, millis, pending)
                return
            }
        } catch (e: SecurityException) {
            Timber.w(e, "Exact alarm access withdrawn between the check and the call")
        }
        alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, millis, pending)
    }
}
