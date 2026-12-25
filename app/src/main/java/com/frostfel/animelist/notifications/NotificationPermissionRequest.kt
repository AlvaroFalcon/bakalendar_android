package com.frostfel.animelist.notifications

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.ComponentActivity
import androidx.activity.result.ActivityResultCaller
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import com.frostfel.animelist.R
import com.google.android.material.dialog.MaterialAlertDialogBuilder

/**
 * Asks for what episode alerts need: POST_NOTIFICATIONS (Android 13+) and then, once, exact
 * alarms (Android 12+). Must be created while the fragment or activity is being initialised (as a
 * property). The system stops showing the notifications dialog after two denials.
 */
class NotificationPermissionRequest private constructor(
    caller: ActivityResultCaller,
    owner: LifecycleOwner,
    private val context: () -> Context?
) {
    constructor(fragment: Fragment) : this(fragment, fragment, { fragment.context })
    constructor(activity: ComponentActivity) : this(activity, activity, { activity })

    private var dialog: AlertDialog? = null

    private val launcher =
        caller.registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) offerExactAlarms()
        }

    init {
        owner.lifecycle.addObserver(object : DefaultLifecycleObserver {
            override fun onDestroy(owner: LifecycleOwner) {
                dialog?.dismiss()
            }
        })
    }

    fun requestIfNeeded() {
        val context = context() ?: return
        val granted = Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(
                context, Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        if (granted) offerExactAlarms() else launcher.launch(Manifest.permission.POST_NOTIFICATIONS)
    }

    private fun offerExactAlarms() {
        val context = context() ?: return
        if (dialog?.isShowing == true ||
            ExactAlarmAccess.isGranted(context) ||
            ExactAlarmAccess.wasOffered(context) ||
            !NotificationManagerCompat.from(context).areNotificationsEnabled()
        ) return
        dialog = MaterialAlertDialogBuilder(context)
            .setTitle(R.string.exact_alarm_title)
            .setMessage(R.string.exact_alarm_message)
            .setPositiveButton(R.string.exact_alarm_allow) { _, _ ->
                ExactAlarmAccess.setOffered(context)
                ExactAlarmAccess.openSettings(context)
            }
            .setNegativeButton(R.string.exact_alarm_not_now) { _, _ -> ExactAlarmAccess.setOffered(context) }
            .setOnCancelListener { ExactAlarmAccess.setOffered(context) }
            .show()
    }
}
