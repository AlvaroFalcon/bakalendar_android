package com.frostfel.animelist.views.utils

import android.content.Context
import android.content.res.Configuration
import android.text.format.DateFormat
import androidx.annotation.PluralsRes
import androidx.annotation.StringRes
import com.frostfel.animelist.R
import com.frostfel.animelist.data.DayOfWeek as ApiDayOfWeek
import com.frostfel.animelist.model.Aired
import com.frostfel.animelist.model.AiredPropDetail
import com.frostfel.animelist.model.Broadcast
import java.time.DateTimeException
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.time.temporal.TemporalAccessor
import java.util.Locale

/**
 * The locale of the texts on screen. On a phone in a language the app is not translated to, the
 * texts are in English, so dates and numbers must be too.
 */
fun Context.textLocale(): Locale {
    val language = getString(R.string.text_language)
    val locales = resources.configuration.locales
    return (0 until locales.size()).map { locales[it] }.firstOrNull { it.language == language }
        ?: Locale.forLanguageTag(language)
}

/**
 * This context in the language of the texts. Android takes digits and plural rules from the phone's
 * language, so without it a phone in Arabic would show Arabic digits inside English texts.
 */
private fun Context.inTextLanguage(): Context {
    val locale = textLocale()
    if (resources.configuration.locales[0] == locale) return this
    return createConfigurationContext(Configuration(resources.configuration).apply { setLocale(locale) })
}

/** Like getString, for texts with a number inside. */
fun Context.numberText(@StringRes id: Int, number: Int): String = inTextLanguage().getString(id, number)

/** Like getQuantityString, with [count] both as the quantity and as the number shown. */
fun Context.quantityText(@PluralsRes id: Int, count: Int): String =
    inTextLanguage().resources.getQuantityString(id, count, count)

private fun Context.format(skeleton: String, value: TemporalAccessor): String {
    val locale = textLocale()
    return DateTimeFormatter.ofPattern(DateFormat.getBestDateTimePattern(locale, skeleton), locale).format(value)
}

/** "16:00" or "4:00 PM", following the phone's 12 or 24-hour setting. */
fun Context.timeText(value: TemporalAccessor): String =
    format(if (DateFormat.is24HourFormat(this)) "Hm" else "hm", value)

/** "Oct 2, 2026". */
fun Context.dateText(value: TemporalAccessor): String = format("yMMMd", value)

/** "Fri, Oct 2, 16:00". */
fun Context.dayAndTimeText(value: TemporalAccessor): String =
    format(if (DateFormat.is24HourFormat(this)) "EEEdMMMHm" else "EEEdMMMhm", value)

/** "Friday" or "Fri", capitalised to stand on its own. */
fun Context.weekdayText(day: DayOfWeek, style: TextStyle = TextStyle.FULL): String {
    val locale = textLocale()
    return day.getDisplayName(style, locale).trimEnd('.').replaceFirstChar { it.titlecase(locale) }
}

/** The dates it airs, or null when there is no start date. */
fun Context.airedText(aired: Aired): String? {
    val from = aired.prop?.from?.let(::dateText) ?: return null
    val to = aired.prop.to?.let(::dateText)
    return when {
        to != null && to != from -> getString(R.string.aired_range, from, to)
        // Films have a single date and no "to"; open-ended series come as "Oct 2, 2026 to ?".
        to == null && aired.stringValue?.endsWith("to ?") == true ->
            // Spanish says "desde el 2 oct 2026" but "desde oct 2026".
            getString(if (aired.prop.from.day == null) R.string.aired_from_month else R.string.aired_from, from)
        else -> from
    }
}

/** The API sometimes knows only the year, or the month and year. */
private fun Context.dateText(date: AiredPropDetail): String? {
    val year = date.year ?: return null
    return try {
        when {
            date.month == null -> year.toString()
            date.day == null -> format("yMMM", YearMonth.of(year, date.month))
            else -> dateText(LocalDate.of(year, date.month, date.day))
        }
    } catch (invalid: DateTimeException) {
        null
    }
}

/** The weekly slot in Japan, or null when nothing is known about it. */
fun Context.broadcastText(broadcast: Broadcast): String? {
    val day = ApiDayOfWeek.from(broadcast.day).toJavaDayOfWeek()?.let { weekdayText(it) }
    val time = broadcast.time?.let { runCatching { LocalTime.parse(it) }.getOrNull() }
    return when {
        day != null && time != null -> getString(R.string.broadcast_day_time, day, timeText(time))
        day != null -> getString(R.string.broadcast_day_only, day)
        broadcast.stringValue == "Not scheduled once per week" -> getString(R.string.broadcast_not_weekly)
        broadcast.stringValue == "Unknown" -> null
        else -> broadcast.stringValue
    }
}

private val DURATION = Regex("""(?:(\d+) hr)? ?(?:(\d+) min)? ?(?:(\d+) sec)?( per ep)?""")

/** "1 h 30 min" or "24 min per episode"; the API value when it has another form. */
fun Context.durationText(duration: String): String {
    val match = DURATION.matchEntire(duration.trim()) ?: return if (duration == "Unknown") getString(R.string.api_source_unknown) else duration
    val units = listOf(R.string.duration_hours, R.string.duration_minutes, R.string.duration_seconds)
    val length = units.mapIndexedNotNull { index, unit ->
        match.groupValues[index + 1].toIntOrNull()?.let { numberText(unit, it) }
    }.joinToString(" ")
    if (length.isEmpty()) return duration
    return if (match.groupValues[4].isEmpty()) length else getString(R.string.duration_per_episode, length)
}
