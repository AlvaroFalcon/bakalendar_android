package com.frostfel.animelist.model

import android.content.Context
import com.frostfel.animelist.R
import com.frostfel.animelist.views.utils.broadcastText
import com.frostfel.animelist.views.utils.quantityText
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

/** "2 days, 3 hours", "3 hours, 20 minutes" or "20 minutes" until [next]; parts that are zero are left out. */
fun countdownText(context: Context, now: ZonedDateTime, next: ZonedDateTime): String {
    val untilNext = Duration.between(now, next)
    val days = untilNext.toDays().toInt()
    val hours = (untilNext.toHours() % 24).toInt()
    val minutes = (untilNext.toMinutes() % 60).toInt()
    fun text(plural: Int, count: Int) = context.quantityText(plural, count)
    fun join(first: String, second: String?) =
        if (second == null) first else context.getString(R.string.countdown_two_parts, first, second)
    return when {
        days > 0 -> join(text(R.plurals.airing_days, days), if (hours > 0) text(R.plurals.airing_hours, hours) else null)
        hours > 0 -> join(
            text(R.plurals.airing_hours, hours), if (minutes > 0) text(R.plurals.airing_minutes, minutes) else null
        )
        else -> text(R.plurals.airing_minutes, minutes.coerceAtLeast(1))
    }
}

/** "Next episode in 2 days, 3 hours", or the weekly slot in Japan when no episode is expected. */
fun Anime.getNextBroadcastString(context: Context, now: ZonedDateTime = ZonedDateTime.now()): String {
    val next = nextEpisodeAt(now) ?: return context.broadcastText(broadcast).orEmpty()
    return context.getString(R.string.next_episode_in, countdownText(context, now, next))
}
