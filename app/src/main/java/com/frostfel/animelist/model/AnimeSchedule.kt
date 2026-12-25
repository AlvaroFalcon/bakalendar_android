package com.frostfel.animelist.model

import android.content.Context
import com.frostfel.animelist.R
import java.time.Duration
import java.time.LocalDate
import java.time.ZonedDateTime

private const val STATUS_FINISHED = "Finished Airing"
private const val STATUS_NOT_STARTED = "Not yet aired"

/** When the next episode airs, or null if it is unknown or the series has finished. */
fun Anime.nextEpisodeAt(now: ZonedDateTime = ZonedDateTime.now()): ZonedDateTime? {
    if (status == STATUS_FINISHED || hasUnknownPremiere()) return null
    val next = broadcast.nextAiringAfter(now, notBefore = aired.prop?.from.toLocalDate()) ?: return null
    // The API keeps a series as airing for a while after its last episode.
    val lastDay = aired.prop?.to.toLocalDate()
    return next.takeIf { lastDay == null || !it.toLocalDate().isAfter(lastDay) }
}

/** The series has not finished, but its weekly day and time are unknown (usual in web releases). */
fun Anime.hasUnknownSchedule(now: ZonedDateTime = ZonedDateTime.now()): Boolean =
    status != STATUS_FINISHED && (hasUnknownPremiere() || broadcast.nextAiringAfter(now) == null)

/** E.g. "Oct 2027": the weekly slot may be announced, but not the day it starts. */
private fun Anime.hasUnknownPremiere(): Boolean =
    status == STATUS_NOT_STARTED && aired.prop?.from.toLocalDate() == null

/** Next episode time if it airs within [window] from [now]. */
fun Anime.nextEpisodeWithin(now: ZonedDateTime, window: Duration): ZonedDateTime? =
    nextEpisodeAt(now)?.takeIf { Duration.between(now, it) <= window }

private fun AiredPropDetail?.toLocalDate(): LocalDate? {
    val (day, month, year) = Triple(this?.day ?: return null, month ?: return null, year ?: return null)
    return runCatching { LocalDate.of(year, month, day) }.getOrNull()
}

/** "2 days, 3 hours", "3 hours, 20 minutes" or "20 minutes" until [next]. */
fun countdownText(context: Context, now: ZonedDateTime, next: ZonedDateTime): String {
    val untilNext = Duration.between(now, next)
    val days = untilNext.toDays().toInt()
    val hours = (untilNext.toHours() % 24).toInt()
    val minutes = (untilNext.toMinutes() % 60).toInt()
    val resources = context.resources
    val daysText = resources.getQuantityString(R.plurals.airing_days, days, days)
    val hoursText = resources.getQuantityString(R.plurals.airing_hours, hours, hours)
    val minutesText = resources.getQuantityString(R.plurals.airing_minutes, minutes, minutes)
    return when {
        days > 0 -> "$daysText, $hoursText"
        hours > 0 -> "$hoursText, $minutesText"
        else -> minutesText
    }
}

fun Anime.getNextBroadcastString(context: Context, now: ZonedDateTime = ZonedDateTime.now()): String {
    val next = nextEpisodeAt(now) ?: return broadcast.stringValue ?: ""
    val untilNext = Duration.between(now, next)
    val days = untilNext.toDays()
    val hours = untilNext.toHours() % 24
    val minutes = untilNext.toMinutes() % 60
    val resources = context.resources
    val daysText = resources.getQuantityString(R.plurals.airing_days, days.toInt(), days.toInt())
    val hoursText = resources.getQuantityString(R.plurals.airing_hours, hours.toInt(), hours.toInt())
    val minutesText = resources.getQuantityString(R.plurals.airing_minutes, minutes.toInt(), minutes.toInt())
    return when {
        days > 0 -> context.getString(R.string.two_values_airing, daysText, hoursText)
        hours > 0 -> context.getString(R.string.two_values_airing, hoursText, minutesText)
        else -> context.getString(R.string.one_value_airing, minutesText)
    }
}
