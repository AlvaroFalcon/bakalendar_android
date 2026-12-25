package com.frostfel.animelist.views.utils

import android.content.Context
import android.provider.Settings
import com.frostfel.animelist.R
import com.frostfel.animelist.model.Aired
import com.frostfel.animelist.model.AiredProp
import com.frostfel.animelist.model.AiredPropDetail
import com.frostfel.animelist.model.Broadcast
import com.frostfel.animelist.model.countdownText
import com.frostfel.animelist.notifications.FavouritesNotifier
import com.frostfel.animelist.testing.TestLocale
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import java.time.LocalTime
import java.time.ZoneId
import java.time.ZonedDateTime

@RunWith(RobolectricTestRunner::class)
class TextFormatsTest {
    private val friday = ZonedDateTime.of(2026, 10, 9, 23, 0, 0, 0, ZoneId.of("Asia/Tokyo"))

    private fun phone(qualifier: String, hours: String = "24"): Context = TestLocale.set(qualifier).also {
        Settings.System.putString(it.contentResolver, Settings.System.TIME_12_24, hours)
    }

    private fun aired(from: AiredPropDetail?, to: AiredPropDetail?, string: String?) =
        Aired(null, null, AiredProp(from, to, null), string)

    @Test
    fun countdownLeavesOutZeros() {
        fun Context.countdown(days: Long = 0, hours: Long = 0, minutes: Long = 0) =
            countdownText(this, friday, friday.plusDays(days).plusHours(hours).plusMinutes(minutes))

        val english = phone("en-rUS")
        assertEquals("2 days, 1 hour", english.countdown(days = 2, hours = 1, minutes = 30))
        assertEquals("1 day", english.countdown(days = 1, minutes = 30))
        assertEquals("2 hours", english.countdown(hours = 2))
        assertEquals("1 minute", english.countdown())
        val spanish = phone("es-rES")
        assertEquals("1 día y 2 horas", spanish.countdown(days = 1, hours = 2))
        assertEquals("2 minutos", spanish.countdown(minutes = 2))
        val portuguese = phone("pt-rBR")
        assertEquals("1 hora e 1 minuto", portuguese.countdown(hours = 1, minutes = 1))
        assertEquals("2 dias", portuguese.countdown(days = 2))
    }

    @Test
    fun airDates() {
        val from = AiredPropDetail(2, 10, 2026)
        val to = AiredPropDetail(18, 12, 2026)
        val none = AiredPropDetail(null, null, null)
        val english = phone("en-rUS")
        assertEquals("Oct 2, 2026 – Dec 18, 2026", english.airedText(aired(from, to, "Oct 2, 2026 to Dec 18, 2026")))
        assertEquals("From Oct 2, 2026", english.airedText(aired(from, none, "Oct 2, 2026 to ?")))
        assertEquals("Oct 2, 2026", english.airedText(aired(from, none, "Oct 2, 2026")))
        val spanish = phone("es-rES")
        assertEquals("Desde el 2 oct 2026", spanish.airedText(aired(from, none, "Oct 2, 2026 to ?")))
        assertEquals("2026", spanish.airedText(aired(AiredPropDetail(null, null, 2026), none, "2026")))
        assertEquals("oct 2026", spanish.airedText(aired(AiredPropDetail(null, 10, 2026), none, "Oct 2026")))
        assertEquals("Desde oct 2026", spanish.airedText(aired(AiredPropDetail(null, 10, 2026), none, "Oct 2026 to ?")))
        assertNull(spanish.airedText(aired(none, none, "Not available")))
        assertNull(spanish.airedText(Aired(null, null, null)))
        assertNull(spanish.airedText(aired(AiredPropDetail(31, 2, 2026), none, "?")))
    }

    @Test
    fun japaneseSchedule() {
        val spanish = phone("es-rES")
        fun text(day: String?, time: String?, string: String?) =
            spanish.broadcastText(Broadcast(day, time, "Asia/Tokyo", string))
        assertEquals("Viernes, 23:00 (hora de Japón)", text("Fridays", "23:00", "Fridays at 23:00 (JST)"))
        assertEquals("Domingo, hora por confirmar", text("Sundays", null, "Sundays at Unknown"))
        assertEquals("Sin horario semanal fijo", text(null, null, "Not scheduled once per week"))
        assertNull(text(null, null, "Unknown"))
        assertNull(text(null, null, null))
        assertEquals("Something new", text(null, null, "Something new"))
    }

    @Test
    fun durations() {
        val spanish = phone("es-rES")
        assertEquals("24 min por episodio", spanish.durationText("24 min per ep"))
        assertEquals("1 h 30 min", spanish.durationText("1 hr 30 min"))
        assertEquals("1 h 5 min por episodio", spanish.durationText("1 hr 5 min per ep"))
        assertEquals("2 h", spanish.durationText("2 hr"))
        assertEquals("30 s", spanish.durationText("30 sec"))
        assertEquals("Desconocido", spanish.durationText("Unknown"))
        assertEquals("about an hour", spanish.durationText("about an hour"))
    }

    @Test
    fun aPhoneInAnotherLanguageIsAllInEnglish() {
        val french = phone("fr-rFR")
        assertEquals("en", french.textLocale().language)
        assertEquals("Friday", french.weekdayText(friday.dayOfWeek))
        assertEquals("Oct 9, 2026", french.dateText(friday))
        // Arabic has its own digits and Japanese has no plurals: neither may leak into the English texts.
        for (qualifier in listOf("ar-rEG", "fa-rIR", "ja-rJP")) {
            val phone = phone(qualifier)
            assertEquals("1 day, 2 hours", countdownText(phone, friday, friday.plusDays(1).plusHours(2)))
            assertEquals("1 episode", phone.quantityText(R.plurals.detail_episodes, 1))
            assertEquals("#90", phone.numberText(R.string.detail_rank, 90))
            assertEquals("24 min per episode", phone.durationText("24 min per ep"))
            assertEquals("Oct 9, 2026", phone.dateText(friday))
        }
    }

    @Test
    fun timesFollowThe12Or24HourSetting() {
        assertEquals("23:00", phone("en-rUS", hours = "24").timeText(friday))
        assertEquals("11:00", phone("en-rUS", hours = "12").timeText(friday).take(5))
        assertEquals("23:00", phone("es-rMX", hours = "24").timeText(friday))
    }

    @Test
    fun notificationTimeSaysTheDayUnlessItIsToday() {
        val madrid = ZoneId.of("Europe/Madrid")
        val today = ZonedDateTime.now(madrid).with(LocalTime.of(0, 1))
        val spanish = phone("es-rES")
        assertEquals("0:01", FavouritesNotifier.formatAiringTime(spanish, today, madrid))
        val later = today.plusDays(2).withHour(18).withMinute(5)
        val day = spanish.weekdayText(later.dayOfWeek, java.time.format.TextStyle.SHORT)
        assertEquals("$day 18:05", FavouritesNotifier.formatAiringTime(spanish, later, madrid))
    }
}
