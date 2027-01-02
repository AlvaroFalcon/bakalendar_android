package com.frostfel.animelist

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.frostfel.animelist.data.repository.AnimeDbRepository
import com.frostfel.animelist.notifications.FavouritesNotificationScheduler
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class MainActivityViewModel @Inject constructor(
    private val animeDbRepository: AnimeDbRepository
) : ViewModel() {
    lateinit var navigator: AnimeListNavigation
    fun initViewModel(animeListNavigation: AnimeListNavigation) {
        navigator = animeListNavigation
    }

    fun initNotifications(context: Context) {
        val appContext = context.applicationContext
        viewModelScope.launch { FavouritesNotificationScheduler.schedule(appContext) }
    }

    suspend fun hasFavourites(): Boolean = animeDbRepository.getAllFav().isNotEmpty()
}
