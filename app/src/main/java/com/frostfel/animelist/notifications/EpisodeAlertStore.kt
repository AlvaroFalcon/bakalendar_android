package com.frostfel.animelist.notifications

import android.annotation.SuppressLint
import android.content.Context
import dagger.hilt.android.qualifiers.ApplicationContext
import java.time.Duration
import java.time.Instant
import javax.inject.Inject
import javax.inject.Singleton

/** What was already checked and announced, so that no broadcast is announced twice. */
@Singleton
class EpisodeAlertStore @Inject constructor(@ApplicationContext context: Context) {
    private val prefs = context.getSharedPreferences("episode_alerts", Context.MODE_PRIVATE)

    /** Null until the first check, which announces nothing. */
    val lastCheck: Instant?
        get() = if (prefs.contains(LAST_CHECK_KEY)) Instant.ofEpochMilli(prefs.getLong(LAST_CHECK_KEY, 0L)) else null

    val lastAlerts: Map<Int, Instant>
        get() = prefs.all.mapNotNull { (key, value) ->
            val malId = key.removePrefix(ALERT_PREFIX).toIntOrNull() ?: return@mapNotNull null
            (value as? Long)?.let { malId to Instant.ofEpochMilli(it) }
        }.toMap()

    @SuppressLint("ApplySharedPref")
    fun save(checkedAt: Instant, announced: List<UpcomingEpisode>) {
        val editor = prefs.edit().putLong(LAST_CHECK_KEY, checkedAt.toEpochMilli())
        lastAlerts.forEach { (malId, airedAt) ->
            if (airedAt.isBefore(checkedAt.minus(KEEP_ALERTS))) editor.remove(ALERT_PREFIX + malId)
        }
        announced.forEach { editor.putLong(ALERT_PREFIX + it.anime.malId, it.airsAt.toInstant().toEpochMilli()) }
        // The process may end right after a broadcast receiver: write now.
        editor.commit()
    }

    private companion object {
        const val LAST_CHECK_KEY = "last_check"
        const val ALERT_PREFIX = "alert_"
        val KEEP_ALERTS: Duration = Duration.ofDays(3)
    }
}
