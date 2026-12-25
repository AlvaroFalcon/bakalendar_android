package com.frostfel.animelist.notifications

import android.app.AlarmManager
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import timber.log.Timber

/** "Alarms & reminders" access (Android 12+): with it, episode alerts arrive on time. */
object ExactAlarmAccess {
    private const val PREFS = "exact_alarm_access"
    private const val OFFERED_KEY = "offered"

    fun isGranted(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
            context.getSystemService(AlarmManager::class.java).canScheduleExactAlarms()

    /** Whether the user has already answered the explanation, which is shown only once. */
    fun wasOffered(context: Context): Boolean = prefs(context).getBoolean(OFFERED_KEY, false)

    fun setOffered(context: Context) = prefs(context).edit().putBoolean(OFFERED_KEY, true).apply()

    /** Android only allows granting it from its own settings screen. */
    fun openSettings(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return
        try {
            context.startActivity(
                Intent(
                    Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                    Uri.fromParts("package", context.packageName, null)
                )
            )
        } catch (e: ActivityNotFoundException) {
            Timber.w(e, "No exact alarm settings on this device")
        }
    }

    private fun prefs(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
}
