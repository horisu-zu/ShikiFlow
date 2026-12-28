package com.example.shikiflow.presentation.viewmodel.settings

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.shikiflow.domain.model.auth.AuthType
import com.example.shikiflow.domain.model.common.ScoreFormat
import com.example.shikiflow.domain.model.episode_notification.EpisodeNotificationType
import com.example.shikiflow.domain.model.media_details.PreferredTitleType
import com.example.shikiflow.domain.model.notification.NotificationType
import com.example.shikiflow.domain.repository.AuthRepository
import com.example.shikiflow.domain.repository.CacheRepository
import com.example.shikiflow.domain.repository.SettingsRepository
import com.example.shikiflow.domain.model.settings.ChapterUIMode
import com.example.shikiflow.domain.model.settings.AppUiMode
import com.example.shikiflow.domain.model.settings.MangaChapterSettings
import com.example.shikiflow.domain.model.settings.NotificationSettings
import com.example.shikiflow.domain.model.settings.Settings
import com.example.shikiflow.domain.model.settings.ThemeSettings
import com.example.shikiflow.domain.model.tracks.MediaType
import com.example.shikiflow.domain.model.user.UserSettings
import com.example.shikiflow.domain.model.user.UserShort
import com.example.shikiflow.domain.repository.UserRepository
import com.example.shikiflow.utils.result.DataResult
import com.example.shikiflow.utils.ThemeMode
import com.example.shikiflow.worker.notification.NotificationScheduler
import com.example.shikiflow.worker.track.MediaTracksScheduler
import com.materialkolor.PaletteStyle
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val userRepository: UserRepository,
    private val settingsRepository: SettingsRepository,
    private val authRepository: AuthRepository,
    private val cacheRepository: CacheRepository,
    private val mediaTracksScheduler: MediaTracksScheduler,
    private val notificationScheduler: NotificationScheduler
): ViewModel() {

    private val _settingsState = MutableStateFlow(SettingsUiState())
    val settingsState = _settingsState.asStateFlow()

    init {
        combine(
            settingsRepository.settingsFlow.distinctUntilChanged(),
            settingsRepository.themeSettingsFlow.distinctUntilChanged(),
            settingsRepository.mangaSettingsFlow.distinctUntilChanged(),
            settingsRepository.userSettingsFlow.distinctUntilChanged(),
            settingsRepository.connectedServicesFlow.distinctUntilChanged(),
            settingsRepository.chapterLanguagesFlow.distinctUntilChanged(),
            settingsRepository.notificationSettingsFlow.distinctUntilChanged()
        ) { values ->
            _settingsState.update { state ->
                state.copy(
                    settings = values[0] as Settings,
                    themeSettings = values[1] as ThemeSettings,
                    mangaSettings = values[2] as MangaChapterSettings,
                    userSettings = values[3] as UserSettings,
                    connectedServices = values[4] as Map<AuthType, UserShort>,
                    chapterLanguages = values[5] as Set<String>,
                    notificationSettings = values[6] as NotificationSettings
                )
            }
        }.launchIn(viewModelScope)

        settingsRepository.userFlow
            .filterNotNull()
            .distinctUntilChanged()
            .onEach { user ->
                _settingsState.update { state ->
                    state.copy(user = user)
                }
            }.launchIn(viewModelScope)

        settingsRepository.authTypeFlow
            .filterNotNull()
            .distinctUntilChanged()
            .onEach { authType ->
                _settingsState.update { state ->
                    state.copy(authType = authType)
                }
            }.launchIn(viewModelScope)
    }

    fun syncTracks() {
        mediaTracksScheduler.scheduleSyncs(applyDelay = false)
    }

    fun getAuthorizationUrl(authType: AuthType): String {
        return authRepository.getAuthorizationUrl(authType)
    }

    fun loadCacheSize() {
        viewModelScope.launch {
            _settingsState.update { state ->
                state.copy(cacheSize = cacheRepository.getCacheSize())
            }
        }
    }

    fun clearCache() {
        viewModelScope.launch {
            cacheRepository.clearCache().let { isSuccess ->
                if(isSuccess) {
                    loadCacheSize()
                }
            }
        }
    }

    fun setAuthType(authType: AuthType) {
        viewModelScope.launch {
            settingsRepository.saveAuthType(authType)

            mediaTracksScheduler.scheduleOneTimeSync()
        }
    }

    fun clearUserData(authType: AuthType) {
        viewModelScope.launch {
            settingsRepository.clearUserData(authType)
        }
    }

    fun setTrackerServiceUpdate(shouldUpdate: Boolean) {
        viewModelScope.launch {
            settingsRepository.saveServiceUpdatePreference(shouldUpdate)
        }
    }

    fun setTrackMode(mediaType: MediaType) {
        viewModelScope.launch {
            settingsRepository.saveTrackMode(mediaType)
        }
    }

    fun setAppUiMode(appUiMode: AppUiMode) {
        viewModelScope.launch {
            settingsRepository.saveAppUiMode(appUiMode)
        }
    }

    fun setTitleType(preferredType: PreferredTitleType) {
        viewModelScope.launch {
            val authType = _settingsState.firstOrNull()?.authType

            authType?.let {
                when (authType) {
                    AuthType.SHIKIMORI -> {
                        settingsRepository.savePreferredTitleType(preferredType)
                    }
                    AuthType.ANILIST -> {
                        userRepository.setUserSettings(preferredTitleType = preferredType)
                            .let { result ->
                                if (result is DataResult.Success) {
                                    settingsRepository.savePreferredTitleType(preferredType)
                                }
                            }
                    }
                }
            }
        }
    }

    fun setScoreFormat(scoreFormat: ScoreFormat) {
        viewModelScope.launch {
            userRepository.setUserSettings(scoreFormat = scoreFormat)
                .let { result ->
                    if (result is DataResult.Success) {
                        settingsRepository.saveScoreFormat(result.data.scoreFormat)
                    }
                }
        }
    }

    fun updateCustomLists(lists: Map<MediaType, List<String>>) {
        viewModelScope.launch {
            userRepository.updateCustomLists(customLists = lists).let { result ->
                if (result is DataResult.Success) {
                    settingsRepository.saveCustomLists(result.data)
                }
            }
        }
    }

    fun deleteCustomList(mediaType: MediaType, listName: String) {
        viewModelScope.launch {
            userRepository.deleteCustomList(mediaType, listName).let { result ->
                if (result is DataResult.Success) {
                    settingsRepository.deleteCustomList(mediaType, listName)
                }
            }
        }
    }

    fun updateNotificationPreferences(preferences: Map<NotificationType, Boolean>) {
        viewModelScope.launch {
            userRepository.setUserSettings(notificationPreferences = preferences)
                .let { result ->
                    if (result is DataResult.Success) {
                        settingsRepository.saveNotificationPreferences(preferences)
                    }
                }
        }
    }

    fun setTheme(themeMode: ThemeMode) {
        viewModelScope.launch {
            settingsRepository.saveTheme(themeMode)
        }
    }

    fun setOled(isEnabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.saveOLEDMode(isEnabled)
        }
    }

    fun setDynamicTheme(isDynamicTheme: Boolean) {
        viewModelScope.launch {
            settingsRepository.saveDynamicMode(isDynamicTheme)
        }
    }

    fun setPaletteStyle(paletteStyle: PaletteStyle) {
        viewModelScope.launch {
            settingsRepository.savePaletteStyle(paletteStyle)
        }
    }

    fun setPrimaryColorPreferences(color: Color, useSystemWallpaperColor: Boolean) {
        viewModelScope.launch {
            settingsRepository.savePrimaryColorPreferences(color, useSystemWallpaperColor)
        }
    }

    fun setNotifications(value: Boolean) {
        viewModelScope.launch {
            settingsRepository.saveShowNotifications(value)

            when (value) {
                true -> notificationScheduler.schedulePeriodicWork()
                false -> notificationScheduler.cancel()
            }
        }
    }

    fun setEpisodeNotifications(value: Boolean, type: EpisodeNotificationType) {
        viewModelScope.launch {
            when(type) {
                EpisodeNotificationType.UPCOMING -> settingsRepository.saveUpcomingNotifications(value)
                EpisodeNotificationType.AIRING -> settingsRepository.saveAiringNotifications(value)
            }
        }

        notificationScheduler.schedulePeriodicWork()
    }

    fun setAiringDelay(newValue: Float) {
        viewModelScope.launch {
            settingsRepository.saveAiringDelay(newValue)
        }
    }

    fun setNotificationsTimeRange(range: Pair<Float, Float>) {
        viewModelScope.launch {
            settingsRepository.saveTimeRange(range)
        }
    }

    fun rescheduleNotificationWork() {
        notificationScheduler.schedulePeriodicWork()
    }

    fun setDataSaver(isEnabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.saveDataSaverMode(isEnabled)
        }
    }

    fun setChapterLanguages(languagesSet: Set<String>) {
        viewModelScope.launch {
            settingsRepository.saveChapterLanguages(languagesSet)
        }
    }

    fun setTrackerChapterUpdate(isEnabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.saveTrackerChapterUpdate(isEnabled)
        }
    }

    fun setChapterUIMode(chapterUIMode: ChapterUIMode) {
        viewModelScope.launch {
            settingsRepository.saveChapterUiMode(chapterUIMode)
        }
    }

    fun logout() {
        viewModelScope.launch {
            authRepository.logout()
        }
    }
}