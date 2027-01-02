package com.frostfel.animelist.notifications

import com.frostfel.animelist.model.AnimeWithPreferences
import com.frostfel.animelist.model.nextEpisodeAt
import java.time.Duration
import java.time.Instant
import java.time.ZonedDateTime

/** A broadcast missed by more than this (phone off, app stopped) is not worth an alert. */
val MAX_ALERT_DELAY: Duration = Duration.ofHours(12)

/** Broadcasts are weekly, so two this close are the same one with a corrected time. */
private val SAME_BROADCAST: Duration = Duration.ofHours(24)

/**
 * Favourites whose broadcast time came after [lastCheck] and not after [now], soonest first.
 * [lastAlerts] has the broadcast time last announced for each anime.
 */
fun List<AnimeWithPreferences>.dueEpisodes(
    lastCheck: Instant,
    now: ZonedDateTime,
    lastAlerts: Map<Int, Instant> = emptyMap()
): List<UpcomingEpisode> = mapNotNull { favourite ->
    val starredAt = Instant.ofEpochMilli(favourite.userPreferences?.starredAt ?: 0L)
    val since = maxOf(lastCheck, starredAt, now.toInstant().minus(MAX_ALERT_DELAY))
    favourite.anime.nextEpisodeAt(since.atZone(now.zone).justAfter())
        ?.takeIf { !it.isAfter(now) }
        ?.takeIf { airsAt ->
            val alerted = lastAlerts[favourite.anime.malId]
            alerted == null || Duration.between(alerted, airsAt).abs() >= SAME_BROADCAST
        }
        ?.let { UpcomingEpisode(favourite.anime, it) }
}.sortedBy { it.airsAt }

/** When the next favourite airs, strictly after [now]; null if none has a known time. */
fun List<AnimeWithPreferences>.nextAlertAfter(now: ZonedDateTime): ZonedDateTime? =
    mapNotNull { it.anime.nextEpisodeAt(now.justAfter()) }.minByOrNull { it.toInstant() }

/** `nextEpisodeAt` includes the given moment; alerts work in milliseconds. */
private fun ZonedDateTime.justAfter(): ZonedDateTime = plus(Duration.ofMillis(1))
