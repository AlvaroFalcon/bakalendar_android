package com.frostfel.animelist.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import dagger.hilt.EntryPoint
import dagger.hilt.InstallIn
import dagger.hilt.android.EntryPointAccessors
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import timber.log.Timber

/**
 * Runs when an episode airs, and when the system has dropped the alarm (restart, app update) or
 * allows exact ones. In every case the answer is the same: announce what is due and set the next.
 */
class EpisodeAlertReceiver : BroadcastReceiver() {

    @EntryPoint
    @InstallIn(SingletonComponent::class)
    interface Dependencies {
        fun episodeAlertScheduler(): EpisodeAlertScheduler
    }

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action !in ACTIONS) return
        val scheduler = EntryPointAccessors
            .fromApplication(context.applicationContext, Dependencies::class.java)
            .episodeAlertScheduler()
        val result = goAsync()
        CoroutineScope(Dispatchers.Default).launch {
            try {
                scheduler.update()
            } catch (e: Exception) {
                Timber.e(e, "Could not update the episode alerts")
            } finally {
                result?.finish()
            }
        }
    }

    companion object {
        const val ACTION_EPISODE = "com.frostfel.animelist.EPISODE_AIRS"
        private val ACTIONS = setOf(
            ACTION_EPISODE,
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            // AlarmManager.ACTION_SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED, API 31.
            "android.app.action.SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED",
        )
    }
}
