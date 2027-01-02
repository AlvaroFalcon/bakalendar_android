package com.frostfel.animelist

import android.content.Intent
import android.os.Bundle
import android.provider.Settings
import android.view.View
import androidx.activity.OnBackPressedCallback
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.lifecycle.lifecycleScope
import com.frostfel.animelist.databinding.ActivityMainBinding
import com.frostfel.animelist.model.AnimeWithPreferences
import com.frostfel.animelist.notifications.ExactAlarmAccess
import com.frostfel.animelist.notifications.NotificationPermissionRequest
import com.frostfel.animelist.pager.AnimeListPagerAdapter
import com.frostfel.animelist.views.anime_detail.AnimeDetailActivity
import com.frostfel.animelist.views.calendar.CalendarActivity
import com.google.android.material.tabs.TabLayoutMediator
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : AppCompatActivity(), AnimeListNavigation {
    private val viewModel by viewModels<MainActivityViewModel>()
    private lateinit var binding: ActivityMainBinding
    private val adapter = AnimeListPagerAdapter(this)
    private lateinit var tabTitles : Array<String>
    private val notificationPermission = NotificationPermissionRequest(this)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        val view = binding.root
        setContentView(view)
        initView()
        viewModel.initViewModel(this)
        viewModel.initNotifications(this)
        // Users updating with favourites already saved have never been asked.
        if (savedInstanceState == null) {
            lifecycleScope.launch {
                if (viewModel.hasFavourites()) notificationPermission.requestIfNeeded()
            }
        }
    }

    private fun initView() {
        tabTitles = arrayOf(
            resources.getString(R.string.all_tab_title),
            resources.getString(R.string.favorites_tab_title)
        )
        binding.pager.adapter = adapter
        TabLayoutMediator(binding.tabLayout, binding.pager) { tab, position ->
            tab.text = tabTitles[position]
        }.attach()
        initDrawer()
    }

    private fun initDrawer() {
        val drawer = binding.drawerLayout
        binding.menuButton.setOnClickListener { drawer.openDrawer(GravityCompat.END) }
        binding.navigationView.setNavigationItemSelectedListener { item ->
            drawer.closeDrawer(GravityCompat.END)
            when (item.itemId) {
                R.id.menu_calendar -> startActivity(Intent(this, CalendarActivity::class.java))
                R.id.menu_notifications -> openNotificationSettings()
                R.id.menu_exact_alarms -> ExactAlarmAccess.openSettings(this)
            }
            item.itemId == R.id.menu_season
        }
        // Back closes the drawer first (works with predictive back).
        val closeDrawerOnBack = object : OnBackPressedCallback(false) {
            override fun handleOnBackPressed() = drawer.closeDrawer(GravityCompat.END)
        }
        onBackPressedDispatcher.addCallback(this, closeDrawerOnBack)
        drawer.addDrawerListener(object : DrawerLayout.SimpleDrawerListener() {
            override fun onDrawerOpened(drawerView: View) {
                closeDrawerOnBack.isEnabled = true
            }

            override fun onDrawerClosed(drawerView: View) {
                closeDrawerOnBack.isEnabled = false
            }
        })
    }

    override fun onResume() {
        super.onResume()
        hideSystemUI()
        binding.navigationView.setCheckedItem(R.id.menu_season)
        binding.navigationView.menu.findItem(R.id.menu_exact_alarms).isVisible = !ExactAlarmAccess.isGranted(this)
    }

    /** Android's own screen, with one switch for episode alerts and another for the summary. */
    private fun openNotificationSettings() {
        startActivity(
            Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS)
                .putExtra(Settings.EXTRA_APP_PACKAGE, packageName)
        )
    }

    private fun hideSystemUI() {
        WindowCompat.setDecorFitsSystemWindows(window, false)
        WindowInsetsControllerCompat(window, window.decorView).let { controller ->
            controller.hide(WindowInsetsCompat.Type.statusBars())
            controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        }
    }

    override fun navigateToAnimeDetail(anime: AnimeWithPreferences) {
        startActivity(AnimeDetailActivity.intent(this, anime.anime.malId))
    }
}