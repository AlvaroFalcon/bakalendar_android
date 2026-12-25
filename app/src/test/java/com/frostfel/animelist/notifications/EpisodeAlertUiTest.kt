package com.frostfel.animelist.notifications

import android.Manifest
import android.app.AlarmManager
import android.content.DialogInterface
import android.content.Intent
import android.provider.Settings
import android.view.View
import android.widget.TextView
import androidx.appcompat.app.AlertDialog
import androidx.core.view.isVisible
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.work.ListenableWorker
import androidx.work.testing.TestListenableWorkerBuilder
import com.frostfel.animelist.MainActivity
import com.frostfel.animelist.R
import com.frostfel.animelist.data.season.SeasonCacheStore
import com.frostfel.animelist.data.storage.AppDatabase
import com.frostfel.animelist.model.AnimePreferences
import com.frostfel.animelist.model.Broadcast
import com.frostfel.animelist.testing.AppTestSetup
import com.frostfel.animelist.testing.AppTestSetup.waitUntil
import com.frostfel.animelist.testing.Fixtures
import com.frostfel.animelist.views.anime_detail.AnimeDetailActivity
import com.google.android.material.navigation.NavigationView
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import dagger.hilt.android.testing.HiltTestApplication
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowAlarmManager
import org.robolectric.shadows.ShadowDialog
import javax.inject.Inject

@HiltAndroidTest
@RunWith(RobolectricTestRunner::class)
@Config(application = HiltTestApplication::class)
class EpisodeAlertUiTest {
    @get:Rule
    val hiltRule = HiltAndroidRule(this)

    @Inject
    lateinit var db: AppDatabase

    @Inject
    lateinit var cacheStore: SeasonCacheStore

    private val app = ApplicationProvider.getApplicationContext<android.app.Application>()

    @Before
    fun setUp() {
        hiltRule.inject()
        AppTestSetup.init()
        shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        ShadowAlarmManager.setCanScheduleExactAlarms(false)
        runBlocking {
            db.animeDao().insertAll(
                listOf(
                    Fixtures.anime(1, "Frieren").copy(page = 1),
                    Fixtures.anime(2, "Web release").copy(page = 2, broadcast = Broadcast(null, null, null, null)),
                )
            )
        }
        cacheStore.lastRefreshMillis = System.currentTimeMillis()
    }

    private fun star(id: Int) = runBlocking { db.animeDao().setStarred(AnimePreferences(id, true, 0L)) }

    private fun openMain(check: (MainActivity) -> Unit) =
        ActivityScenario.launch(MainActivity::class.java).use { it.onActivity(check) }

    private fun shownDialog() = (ShadowDialog.getLatestDialog() as? AlertDialog)?.takeIf { it.isShowing }

    private fun settle(activity: MainActivity) {
        var turns = 0
        waitUntil { ++turns > 15 && !activity.isFinishing }
    }

    @Test
    fun theExplanationOpensAndroidsScreenAndIsShownOnlyOnce() {
        star(1)
        openMain { activity ->
            waitUntil { shownDialog() != null }
            shownDialog()!!.getButton(DialogInterface.BUTTON_POSITIVE).performClick()
            waitUntil { shownDialog() == null }
            val started = shadowOf(activity).nextStartedActivity
            assertEquals(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, started.action)
            assertEquals("package:${app.packageName}", started.dataString)
        }
        ShadowDialog.reset()
        openMain { activity ->
            settle(activity)
            assertNull(shownDialog())
        }
    }

    @Test
    fun notNowIsAlsoRemembered() {
        star(1)
        openMain { _ ->
            waitUntil { shownDialog() != null }
            shownDialog()!!.getButton(DialogInterface.BUTTON_NEGATIVE).performClick()
            waitUntil { ExactAlarmAccess.wasOffered(app) }
        }
    }

    @Test
    fun noExplanationWithoutFavouritesOrWithAccessGranted() {
        openMain { settle(it); assertNull(shownDialog()) }
        star(1)
        ShadowAlarmManager.setCanScheduleExactAlarms(true)
        openMain { settle(it); assertNull(shownDialog()) }
    }

    @Test
    @Config(sdk = [30])
    fun olderAndroidNeedsNoPermission() {
        star(1)
        openMain { activity ->
            settle(activity)
            assertNull(shownDialog())
            assertFalse(menuItemVisible(activity))
        }
    }

    private fun menuItemVisible(activity: MainActivity) =
        activity.findViewById<NavigationView>(R.id.navigationView).menu.findItem(R.id.menu_exact_alarms).isVisible

    @Test
    fun theDrawerOpensAndroidsSettings() {
        openMain { activity ->
            assertTrue(menuItemVisible(activity))
            val menu = activity.findViewById<NavigationView>(R.id.navigationView).menu
            menu.performIdentifierAction(R.id.menu_notifications, 0)
            val notifications = shadowOf(activity).nextStartedActivity
            assertEquals(Settings.ACTION_APP_NOTIFICATION_SETTINGS, notifications.action)
            assertEquals(app.packageName, notifications.getStringExtra(Settings.EXTRA_APP_PACKAGE))
            menu.performIdentifierAction(R.id.menu_exact_alarms, 0)
            assertEquals(
                Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                shadowOf(activity).nextStartedActivity.action
            )
        }
        ShadowAlarmManager.setCanScheduleExactAlarms(true)
        openMain { assertFalse(menuItemVisible(it)) }
    }

    @Test
    fun theDetailSaysWhenThereWillBeNoAlert() {
        star(1)
        star(2)
        mapOf(1 to false, 2 to true).forEach { (id, expected) ->
            ActivityScenario.launch<AnimeDetailActivity>(AnimeDetailActivity.intent(app, id)).use { scenario ->
                scenario.onActivity { activity ->
                    waitUntil {
                        activity.findViewById<TextView>(R.id.favoriteFab)?.text == app.getString(R.string.detail_in_favorites)
                    }
                    assertEquals(expected, activity.findViewById<View>(R.id.noAlertNote).isVisible)
                }
            }
        }
    }

    /** The whole path in the app: a system broadcast sets the alarm through Hilt. */
    @Test
    fun systemBroadcastsSetTheAlarmAgain() {
        star(1)
        val alarms = shadowOf(app.getSystemService(AlarmManager::class.java))
        listOf(
            Intent.ACTION_BOOT_COMPLETED,
            Intent.ACTION_MY_PACKAGE_REPLACED,
            AlarmManager.ACTION_SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED
        ).forEach { action ->
            alarms.scheduledAlarms.toList().forEach { it.operation?.let(app.getSystemService(AlarmManager::class.java)::cancel) }
            EpisodeAlertReceiver().onReceive(app, Intent(action))
            waitUntil { alarms.scheduledAlarms.size == 1 }
        }
    }

    @Test
    fun theDailyCheckSetsTheAlarmAgain() {
        star(1)
        val result = runBlocking {
            TestListenableWorkerBuilder<FavouritesAiringWorker>(app).build().doWork()
        }
        assertEquals(ListenableWorker.Result.success(), result)
        assertEquals(1, shadowOf(app.getSystemService(AlarmManager::class.java)).scheduledAlarms.size)
    }
}
