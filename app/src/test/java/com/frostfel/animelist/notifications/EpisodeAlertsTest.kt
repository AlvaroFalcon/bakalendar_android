package com.frostfel.animelist.notifications

import com.frostfel.animelist.model.Aired
import com.frostfel.animelist.model.AiredProp
import com.frostfel.animelist.model.AiredPropDetail
import com.frostfel.animelist.model.AnimePreferences
import com.frostfel.animelist.model.AnimeWithPreferences
import com.frostfel.animelist.model.Broadcast
import com.frostfel.animelist.testing.Fixtures
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.time.ZoneId
import java.time.ZonedDateTime

class EpisodeAlertsTest {
    private val jst = ZoneId.of("Asia/Tokyo")

    // Friday 2026-10-09
    private fun jst(day: Int, hour: Int, minute: Int = 0) =
        ZonedDateTime.of(2026, 10, day, hour, minute, 0, 0, jst)

    private fun favourite(
        id: Int = 1,
        day: String? = "Fridays",
        time: String? = "23:00",
        starredAt: Long = 0L,
        status: String = "Currently Airing",
        first: Int = 2,
        last: Int? = null,
    ) = AnimeWithPreferences(
        Fixtures.anime(id).copy(
            broadcast = Broadcast(day, time, "Asia/Tokyo", null),
            status = status,
            aired = Aired(
                null, null,
                AiredProp(AiredPropDetail(first, 10, 2026), last?.let { AiredPropDetail(it, 10, 2026) }, null)
            )
        ),
        AnimePreferences(id, true, starredAt)
    )

    private fun List<AnimeWithPreferences>.dueIds(from: ZonedDateTime, to: ZonedDateTime) =
        dueEpisodes(from.toInstant(), to).map { it.anime.malId }

    @Test
    fun dueExactlyAtItsTimeAndNeverBefore() {
        val favourites = listOf(favourite())
        assertEquals(emptyList<Int>(), favourites.dueIds(jst(9, 12), jst(9, 23).minusNanos(1_000_000)))
        assertEquals(listOf(1), favourites.dueIds(jst(9, 12), jst(9, 23)))
        assertEquals(jst(9, 23), favourites.dueEpisodes(jst(9, 12).toInstant(), jst(9, 23, 40)).single().airsAt)
    }

    @Test
    fun notDueAgainOnTheNextCheck() {
        assertEquals(emptyList<Int>(), listOf(favourite()).dueIds(jst(9, 23), jst(9, 23, 1)))
    }

    @Test
    fun aCorrectedTimeIsTheSameBroadcast() {
        val corrected = listOf(favourite(time = "23:30"))
        val alerts = mapOf(1 to jst(9, 23).toInstant())
        assertEquals(emptyList<UpcomingEpisode>(), corrected.dueEpisodes(jst(9, 23).toInstant(), jst(9, 23, 30), alerts))
        assertEquals(1, corrected.dueEpisodes(jst(16, 23).toInstant(), jst(16, 23, 30), alerts).size)
    }

    @Test
    fun twoAtTheSameTimeAreBothDue() {
        assertEquals(listOf(1, 2), listOf(favourite(1), favourite(2)).dueIds(jst(9, 12), jst(9, 23)))
    }

    @Test
    fun missedBroadcastsAreAnnouncedForTwelveHours() {
        assertEquals(listOf(1), listOf(favourite()).dueIds(jst(9, 12), jst(10, 10, 59)))
        assertEquals(emptyList<Int>(), listOf(favourite()).dueIds(jst(9, 12), jst(10, 11, 1)))
    }

    @Test
    fun broadcastsBeforeAddingTheFavouriteAreNotDue() {
        val addedLater = favourite(starredAt = jst(9, 23, 10).toInstant().toEpochMilli())
        assertEquals(emptyList<Int>(), listOf(addedLater).dueIds(jst(9, 12), jst(9, 23, 20)))
    }

    @Test
    fun nothingOutsideTheRunOfTheSeries() {
        val outside = listOf(
            favourite(1, status = "Finished Airing"),
            favourite(2, first = 16),
            favourite(3, last = 2),
            favourite(4, day = null, time = null),
        )
        assertEquals(emptyList<Int>(), outside.dueIds(jst(9, 12), jst(9, 23)))
        assertEquals(listOf(5), listOf(favourite(5, last = 9)).dueIds(jst(9, 12), jst(9, 23)))
    }

    @Test
    fun nextAlertIsTheSoonestAndStrictlyLater() {
        val favourites = listOf(favourite(1), favourite(2, "Saturdays", "01:05"))
        assertEquals(jst(9, 23), favourites.nextAlertAfter(jst(9, 12)))
        assertEquals(jst(10, 1, 5), favourites.nextAlertAfter(jst(9, 23)))
        assertNull(listOf(favourite(day = null, time = null)).nextAlertAfter(jst(9, 12)))
        assertNull(listOf(favourite(last = 9)).nextAlertAfter(jst(9, 23)))
    }

    @Test
    fun theMomentDoesNotDependOnTheUsersTimezone() {
        val lima = jst(9, 12).withZoneSameInstant(ZoneId.of("America/Lima"))
        assertEquals(jst(9, 23).toInstant(), listOf(favourite()).nextAlertAfter(lima)!!.toInstant())
    }
}
