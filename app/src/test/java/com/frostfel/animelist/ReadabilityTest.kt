package com.frostfel.animelist

import android.graphics.Color
import android.view.View
import android.widget.TextView
import androidx.core.view.GravityCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.recyclerview.widget.RecyclerView
import androidx.test.core.app.ActivityScenario
import com.frostfel.animelist.data.season.SeasonCacheStore
import com.frostfel.animelist.data.storage.AppDatabase
import com.frostfel.animelist.testing.AppTestSetup
import com.frostfel.animelist.testing.AppTestSetup.waitUntil
import com.frostfel.animelist.testing.Fixtures
import com.frostfel.animelist.testing.TestLocale
import com.google.android.material.color.MaterialColors
import com.google.android.material.navigation.NavigationView
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import dagger.hilt.android.testing.HiltTestApplication
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import javax.inject.Inject

/** Texts fit and can be read on a 360 dp wide phone. Native graphics measure them for real. */
@HiltAndroidTest
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = HiltTestApplication::class, qualifiers = "w360dp-h760dp-xhdpi")
class ReadabilityTest {
    @get:Rule
    val hiltRule = HiltAndroidRule(this)

    @Inject
    lateinit var db: AppDatabase

    @Inject
    lateinit var cacheStore: SeasonCacheStore

    @Before
    fun setUp() {
        hiltRule.inject()
        AppTestSetup.init()
        cacheStore.lastRefreshMillis = System.currentTimeMillis()
        runBlocking { db.animeDao().insertAll(listOf(Fixtures.airing.copy(page = 1))) }
    }

    /** The screens have fixed light colours: a dark surface would leave black texts on dark grey. */
    @Test
    fun theAppStaysLightOnAPhoneInDarkMode() {
        RuntimeEnvironment.setQualifiers("+night")
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                fun color(attr: Int) = MaterialColors.getColor(activity, attr, "theme")
                assertEquals(Color.WHITE, color(com.google.android.material.R.attr.colorSurface))
                assertEquals(Color.WHITE, color(com.google.android.material.R.attr.colorOnPrimary))
                assertEquals(activity.getColor(R.color.primary_color), color(androidx.appcompat.R.attr.colorPrimary))
            }
        }
    }

    private fun checkCountdown(language: String, longest: String) {
        TestLocale.set(language)
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                val list = activity.findViewById<RecyclerView>(R.id.recylcerView)
                waitUntil { list.findViewHolderForAdapterPosition(0) != null }
                val countdown = list.findViewHolderForAdapterPosition(0)!!.itemView.findViewById<TextView>(R.id.next_episode)
                countdown.text = activity.getString(R.string.next_episode_in, longest)
                waitUntil { !countdown.isLayoutRequested }
                assertEquals(countdown.text.toString(), 1, countdown.lineCount)
            }
        }
    }

    @Test
    fun theCountdownFitsInOneLineInSpanish() = checkCountdown("es-rES", "23 horas y 59 minutos")

    @Test
    fun theCountdownFitsInOneLineInPortuguese() = checkCountdown("pt-rBR", "23 horas e 59 minutos")

    @Test
    fun theCountdownFitsInOneLineInEnglish() = checkCountdown("en-rUS", "23 hours, 59 minutes")

    @Test
    fun theMenuIsNotCutWithLargeText() {
        TestLocale.set("es-rES")
        RuntimeEnvironment.setFontScale(1.5f)
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                activity.findViewById<DrawerLayout>(R.id.drawerLayout).openDrawer(GravityCompat.END, false)
                val title = activity.getString(R.string.menu_calendar)
                val found = ArrayList<View>()
                waitUntil {
                    found.clear()
                    activity.findViewById<NavigationView>(R.id.navigationView)
                        .findViewsWithText(found, title, View.FIND_VIEWS_WITH_TEXT)
                    found.any { it is TextView && it.layout != null }
                }
                val layout = found.filterIsInstance<TextView>().single().layout
                assertEquals(1, layout.lineCount)
                assertEquals(title, layout.text.toString())
                assertEquals(0, layout.getEllipsisCount(0))
            }
        }
    }
}
