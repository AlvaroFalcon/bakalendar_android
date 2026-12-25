package com.frostfel.animelist

import androidx.multidex.MultiDexApplication
import com.frostfel.animelist.notifications.EpisodeAlertScheduler
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import javax.inject.Inject

@HiltAndroidApp
class Application : MultiDexApplication() {
    @Inject
    lateinit var episodeAlertScheduler: EpisodeAlertScheduler

    override fun onCreate() {
        super.onCreate()
        episodeAlertScheduler.start(CoroutineScope(SupervisorJob() + Dispatchers.Default))
    }
}
