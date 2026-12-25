package com.frostfel.animelist

import android.app.Activity
import android.app.Notification
import android.app.NotificationManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.view.View
import android.view.ViewGroup
import android.widget.EditText
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.view.isVisible
import androidx.recyclerview.widget.RecyclerView
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import com.frostfel.animelist.data.season.SeasonCacheStore
import com.frostfel.animelist.data.storage.AppDatabase
import com.frostfel.animelist.model.AnimePreferences
import com.frostfel.animelist.notifications.FavouritesNotifier
import com.frostfel.animelist.notifications.UpcomingEpisode
import com.frostfel.animelist.testing.AppTestSetup
import com.frostfel.animelist.testing.AppTestSetup.waitUntil
import com.frostfel.animelist.testing.Fixtures
import com.frostfel.animelist.testing.TestLocale
import com.frostfel.animelist.views.anime_detail.AnimeDetailActivity
import com.frostfel.animelist.views.season_list.adapter.AnimeListAdapter
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton
import com.google.android.material.navigation.NavigationView
import dagger.hilt.android.testing.HiltAndroidRule
import dagger.hilt.android.testing.HiltAndroidTest
import dagger.hilt.android.testing.HiltTestApplication
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowDialog
import java.time.ZonedDateTime
import javax.inject.Inject

/** The real screens on phones in each language, including one the app is not translated to. */
@HiltAndroidTest
@RunWith(RobolectricTestRunner::class)
@Config(application = HiltTestApplication::class)
class LocalizedScreensTest {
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
        runBlocking {
            db.animeDao().insertAll(
                listOf(
                    Fixtures.airing.copy(page = 1),
                    Fixtures.anime(2, "Spy x Family", genres = listOf("Comedy", "Brand New Genre")).copy(page = 2),
                )
            )
            db.animeDao().setStarred(AnimePreferences(2, true, 0L))
        }
    }

    private fun ChipGroup.chips() = (0 until childCount).map { getChildAt(it) as Chip }

    private fun View.texts(): List<String> = when (this) {
        is TextView -> listOf(text.toString())
        is ViewGroup -> (0 until childCount).flatMap { getChildAt(it).texts() }
        else -> emptyList()
    }

    private fun checkMain(qualifier: String, search: String, menu: String, prefix: String, comedy: String, remove: String) {
        TestLocale.set(qualifier)
        ActivityScenario.launch(MainActivity::class.java).use { scenario ->
            scenario.onActivity { activity ->
                val list = activity.findViewById<RecyclerView>(R.id.recylcerView)
                val ids = { (list.adapter as AnimeListAdapter).currentList.map { it.anime.malId } }
                waitUntil { ids().size == 2 && list.findViewHolderForAdapterPosition(1) != null }
                assertEquals(search, activity.findViewById<EditText>(R.id.searchField).hint.toString())
                val drawer = activity.findViewById<NavigationView>(R.id.navigationView).menu
                assertEquals(menu, drawer.findItem(R.id.menu_calendar).title.toString())
                val row = (list.findViewHolderForAdapterPosition(1) as AnimeListAdapter.RowViewHolder).binding
                assertTrue(row.nextEpisode.text.toString(), row.nextEpisode.text.startsWith(prefix))
                assertEquals(remove, row.favoriteButton.contentDescription.toString())

                // The filter shows the translation and still compares the API value.
                activity.findViewById<ImageButton>(R.id.filterButton).performClick()
                val sheet = ShadowDialog.getLatestDialog() as BottomSheetDialog
                val genres = sheet.findViewById<ChipGroup>(R.id.genreFilter)!!
                assertTrue(genres.chips().any { it.text == "Brand New Genre" })
                genres.chips().single { it.text == comedy }.performClick()
                waitUntil { ids() == listOf(2) && genres.chips().single { it.text == comedy }.isChecked }
            }
        }
    }

    @Test
    fun mainInSpain() = checkMain(
        "es-rES", "Buscar por título", "Calendario semanal", "Próximo episodio en", "Comedia", "Quitar de favoritos"
    )

    @Test
    fun mainInMexico() = checkMain(
        "es-rMX", "Buscar por título", "Calendario semanal", "Próximo episodio en", "Comedia", "Quitar de favoritos"
    )

    @Test
    fun mainInBrazil() = checkMain(
        "pt-rBR", "Buscar por título", "Calendário semanal", "Próximo episódio em", "Comédia", "Remover dos favoritos"
    )

    @Test
    fun mainInPortugal() = checkMain(
        "pt-rPT", "Buscar por título", "Calendário semanal", "Próximo episódio em", "Comédia", "Remover dos favoritos"
    )

    @Test
    fun mainInFranceIsInEnglish() = checkMain(
        "fr-rFR", "Search by title", "Weekly calendar", "Next episode in", "Comedy", "Remove from favorites"
    )

    private fun detail(qualifier: String, check: (Activity) -> Unit) {
        TestLocale.set(qualifier)
        val context = ApplicationProvider.getApplicationContext<Context>()
        ActivityScenario.launch<AnimeDetailActivity>(AnimeDetailActivity.intent(context, Fixtures.airing.malId)).use {
            it.onActivity { activity ->
                waitUntil { activity.findViewById<ChipGroup>(R.id.stats).childCount > 0 }
                check(activity)
            }
        }
    }

    private fun Activity.stats() = findViewById<ChipGroup>(R.id.stats).chips().map { it.text.toString() }
    private fun Activity.info() = findViewById<LinearLayout>(R.id.infoRows).texts().chunked(2).associate { it[0] to it[1] }

    @Test
    fun detailInSpanish() = detail("es-rES") { activity ->
        assertEquals(listOf("8,65", "#90", "TV", "12 episodios", "Otoño 2026"), activity.stats())
        assertEquals(listOf("Drama", "Misterio"), activity.findViewById<ChipGroup>(R.id.genres).texts())
        val info = activity.info()
        assertEquals("En emisión", info["Estado"])
        assertEquals("Novela ligera", info["Origen"])
        assertEquals("Histórico, Medicina", info["Temas"])
        assertTrue(info["Horario en Japón"], info.getValue("Horario en Japón").startsWith("Viernes, "))
        assertEquals("Añadir a favoritos", activity.findViewById<ExtendedFloatingActionButton>(R.id.favoriteFab).text.toString())
    }

    @Test
    fun detailInPortuguese() = detail("pt-rBR") { activity ->
        assertEquals(listOf("8,65", "#90", "TV", "12 episódios", "Outono 2026"), activity.stats())
        assertEquals("Em exibição", activity.info()["Status"])
    }

    @Test
    fun detailInFrenchIsInEnglishWithoutTranslation() = detail("fr-rFR") { activity ->
        assertEquals(listOf("8.65", "#90", "TV", "12 episodes", "Fall 2026"), activity.stats())
        assertEquals("Currently Airing", activity.info()["Status"])
        assertFalse(activity.findViewById<View>(R.id.translate).isVisible)
    }

    @Test
    fun synopsisOpensGoogleTranslate() = detail("es-rES") { activity ->
        val component = ComponentName("com.google.android.apps.translate", "Popup")
        shadowOf(activity.packageManager).run {
            addActivityIfNotPresent(component)
            addIntentFilterForActivity(component, IntentFilter(Intent.ACTION_PROCESS_TEXT).apply {
                addCategory(Intent.CATEGORY_DEFAULT)
                addDataType("text/plain")
            })
        }
        activity.findViewById<View>(R.id.translate).performClick()
        val started = shadowOf(activity).nextStartedActivity
        assertEquals(Intent.ACTION_PROCESS_TEXT, started.action)
        assertEquals("com.google.android.apps.translate", started.`package`)
        assertEquals(Fixtures.airing.synopsis, started.getStringExtra(Intent.EXTRA_PROCESS_TEXT))
    }

    @Test
    fun synopsisOpensTheWebsiteWithoutTheApp() = detail("pt-rBR") { activity ->
        // Robolectric only refuses unknown activities when told to; the browser is then known.
        val browser = ComponentName("browser", "Browser")
        shadowOf(activity.packageManager).run {
            addActivityIfNotPresent(browser)
            addIntentFilterForActivity(browser, IntentFilter(Intent.ACTION_VIEW).apply {
                addCategory(Intent.CATEGORY_DEFAULT)
                addDataScheme("https")
            })
        }
        shadowOf(ApplicationProvider.getApplicationContext<android.app.Application>()).checkActivities(true)
        activity.findViewById<View>(R.id.translate).performClick()
        val url = shadowOf(activity).nextStartedActivity.data!!
        assertEquals("translate.google.com", url.host)
        assertEquals("en" to "pt", url.getQueryParameter("sl") to url.getQueryParameter("tl"))
        assertEquals(Fixtures.airing.synopsis, url.getQueryParameter("text"))
    }

    private fun notification(vararg titles: String): Notification {
        val context = TestLocale.set("es-rES")
        shadowOf(context as android.app.Application).grantPermissions(android.Manifest.permission.POST_NOTIFICATIONS)
        val soon = ZonedDateTime.now().plusDays(1).withHour(18).withMinute(5)
        FavouritesNotifier.notify(context, titles.mapIndexed { i, it -> UpcomingEpisode(Fixtures.anime(i, it), soon) })
        val manager = context.getSystemService(NotificationManager::class.java)
        assertEquals("Resumen diario", manager.getNotificationChannel(FavouritesNotifier.CHANNEL_ID).name)
        return shadowOf(manager).allNotifications.single()
    }

    private fun Notification.text(key: String) = extras.getCharSequence(key).toString()

    @Test
    fun notificationForOneEpisode() {
        val shown = notification("Frieren")
        assertEquals("Nuevo episodio en camino", shown.text(Notification.EXTRA_TITLE))
        assertTrue(shown.text(Notification.EXTRA_TEXT), shown.text(Notification.EXTRA_TEXT).startsWith("Frieren · "))
    }

    @Test
    fun notificationForSeveral() {
        val shown = notification("Frieren", "Spy x Family")
        assertEquals("Nuevos episodios en camino", shown.text(Notification.EXTRA_TITLE))
        assertEquals(
            "2 de tus favoritos tienen episodio nuevo en las próximas 24 horas", shown.text(Notification.EXTRA_TEXT)
        )
    }

    @Test
    fun episodeAlert() {
        val context = TestLocale.set("es-rES")
        shadowOf(context as android.app.Application).grantPermissions(android.Manifest.permission.POST_NOTIFICATIONS)
        val airsAt = ZonedDateTime.now()
        FavouritesNotifier.notifyEpisode(context, UpcomingEpisode(Fixtures.anime(1, "Frieren"), airsAt))
        val shown = shadowOf(context.getSystemService(NotificationManager::class.java)).allNotifications.single()
        val time = FavouritesNotifier.formatAiringTime(context, airsAt)
        assertEquals("Frieren", shown.text(Notification.EXTRA_TITLE))
        assertEquals(
            "Previsto en la TV japonesa: $time (tu hora). Las plataformas pueden publicarlo más tarde.",
            shown.text(Notification.EXTRA_TEXT)
        )
    }
}
