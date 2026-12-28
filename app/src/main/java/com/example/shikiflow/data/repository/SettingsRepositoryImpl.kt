package com.example.shikiflow.data.repository

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.fromColorLong
import androidx.compose.ui.graphics.toColorLong
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import com.example.shikiflow.domain.model.auth.AuthType
import com.example.shikiflow.domain.model.common.ScoreFormat
import com.example.shikiflow.domain.model.media_details.PreferredTitleType
import com.example.shikiflow.domain.model.notification.NotificationType
import com.example.shikiflow.domain.model.settings.BrowseUiSettings
import com.example.shikiflow.domain.model.settings.MangaChapterSettings
import com.example.shikiflow.domain.model.settings.Settings
import com.example.shikiflow.domain.model.settings.ThemeSettings
import com.example.shikiflow.domain.model.sort.MediaSort
import com.example.shikiflow.domain.repository.SettingsRepository
import com.example.shikiflow.domain.model.settings.ChapterUIMode
import com.example.shikiflow.domain.model.settings.AppUiMode
import com.example.shikiflow.domain.model.settings.BrowseUiMode
import com.example.shikiflow.domain.model.settings.NotificationSettings
import com.example.shikiflow.domain.model.tracks.MediaType
import com.example.shikiflow.domain.model.user.CurrentUser
import com.example.shikiflow.domain.model.user.UserSettings
import com.example.shikiflow.domain.model.user.UserShort
import com.example.shikiflow.utils.ThemeMode
import com.materialkolor.PaletteStyle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.Json
import java.util.Locale
import javax.inject.Inject
import kotlin.collections.component1
import kotlin.collections.component2
import kotlin.time.Instant
import kotlin.to

class SettingsRepositoryImpl @Inject constructor(
    private val dataStore: DataStore<Preferences>
): SettingsRepository {

    companion object {
        private val AUTH_TYPE = stringPreferencesKey("auth_type")

        private fun userId(authType: AuthType) = stringPreferencesKey("${authType}user_id")
        private fun userAvatar(authType: AuthType) = stringPreferencesKey("${authType}_user_avatar_url")
        private fun userNickname(authType: AuthType) = stringPreferencesKey("${authType}user_nickname")
        private fun userBanner(authType: AuthType) = stringPreferencesKey("${authType}user_banner")
        private fun userScoreFormat(authType: AuthType) = stringPreferencesKey("${authType}_score_format")
        private fun userCustomAnimeLists(authType: AuthType) = stringPreferencesKey("${authType}_custom_anime_lists")
        private fun userCustomMangaLists(authType: AuthType) = stringPreferencesKey("${authType}_custom_manga_lists")
        private fun userUnreadNotificationsCount(authType: AuthType) = intPreferencesKey("${authType}_unread_notifications_count")
        private fun userDisabledNotificationTypes(authType: AuthType) = stringSetPreferencesKey("${authType}_disabled_notification_types")
        private fun userLastNotificationTimestamp(authType: AuthType) = longPreferencesKey("${authType}_last_notification_timestamp")

        private val TRACKER_SERVICE_UPDATE = booleanPreferencesKey("tracker_update")
        private val APP_UI_MODE = stringPreferencesKey("app_ui_mode")
        private val BROWSE_UI_MODE = stringPreferencesKey("browse_ui_mode")
        private val AL_BROWSE_ONGOING_ORDER = stringPreferencesKey("al_browse_ongoing_order")
        private val SHIKI_BROWSE_ONGOING_ORDER = stringPreferencesKey("shiki_browse_ongoing_order")

        private val THEME_KEY = stringPreferencesKey("theme")
        private val OLED_KEY = booleanPreferencesKey("oled")
        private val DYNAMIC_THEME_KEY = booleanPreferencesKey("dynamic_mode")
        private val PALETTE_STYLE_KEY = stringPreferencesKey("palette_style")
        private val PRIMARY_COLOR_KEY = longPreferencesKey("primary_color")
        private val SYSTEM_WALLPAPER_COLOR = booleanPreferencesKey("system_wallpaper")
        private val TITLE_TYPE = stringPreferencesKey("title_type")

        private val LOCALE_KEY = stringPreferencesKey("locale")
        private val TRACK_MODE = stringPreferencesKey("track_theme")

        private val SHOW_NOTIFICATIONS = booleanPreferencesKey("show_notifications")
        private val SHOW_AIRING_NOTIFICATIONS = booleanPreferencesKey("airing_notifications")
        private val SHOW_UPCOMING_NOTIFICATIONS = booleanPreferencesKey("upcoming_notifications")
        private val AIRING_NOTIFICATIONS_DELAY = floatPreferencesKey("airing_notifications_delay")
        private val NOTIFICATIONS_TIME_RANGE_START = floatPreferencesKey("notifications_time_range_start")
        private val NOTIFICATIONS_TIME_RANGE_END = floatPreferencesKey("notifications_time_range_end")

        private val DATA_SAVER_MODE = booleanPreferencesKey("data_saver")
        private val CHAPTER_UI_MODE = stringPreferencesKey("chapter_ui_mode")
        private val TRACKER_CHAPTER_UPDATE = booleanPreferencesKey("chapter_update")
        private val TRANSLATED_LANGUAGES = stringSetPreferencesKey("translated_languages")
    }

    override val userFlow: Flow<CurrentUser?> = dataStore.data
        .map { preferences ->
            val currentAuthType = preferences[AUTH_TYPE]?.let { authType ->
                AuthType.valueOf(authType)
            }

            currentAuthType?.let { authType ->
                preferences[userId(authType)]?.let { userId ->
                    CurrentUser(
                        id = userId.toInt(),
                        nickname = preferences[userNickname(authType)] ?: "",
                        avatarUrl = preferences[userAvatar(authType)] ?: "",
                        profileBannerUrl = preferences[userBanner(authType)],
                        unreadNotificationsCount = preferences[userUnreadNotificationsCount(authType)]
                    )
                }
            }
    }

    override val userSettingsFlow = dataStore.data
        .map { preferences ->
            val currentAuthType = preferences[AUTH_TYPE]?.let { authType ->
                AuthType.valueOf(authType)
            } ?: AuthType.ANILIST

            UserSettings(
                showAdultContent = false,
                preferredTitleType = preferences[TITLE_TYPE]?.let { type ->
                    PreferredTitleType.valueOf(type)
                } ?: PreferredTitleType.ROMAJI,
                scoreFormat = preferences[userScoreFormat(currentAuthType)]?.let { format ->
                    ScoreFormat.valueOf(format)
                } ?: ScoreFormat.POINT_10,
                customLists = buildMap {
                    preferences[userCustomAnimeLists(currentAuthType)]?.let { animeLists ->
                        put(MediaType.ANIME, Json.decodeFromString<List<String>>(animeLists))
                    }
                    preferences[userCustomMangaLists(currentAuthType)]?.let { mangaLists ->
                        put(MediaType.MANGA, Json.decodeFromString<List<String>>(mangaLists))
                    }
                },
                notificationPreferences = NotificationType.entries.associateWith { type ->
                    preferences[userDisabledNotificationTypes(currentAuthType)]
                        ?.contains(type.name) == false
                }
            )
        }

    override val authTypeFlow = dataStore.data
        .map { preferences ->
            preferences[AUTH_TYPE]?.let { authType ->
                AuthType.valueOf(authType)
            }
        }

    override val connectedServicesFlow: Flow<Map<AuthType, UserShort>> = dataStore.data
        .map { preferences ->
            val currentAuthType = preferences[AUTH_TYPE]?.let { authType ->
                AuthType.valueOf(authType)
            }

            AuthType.entries
                .filter { it != currentAuthType }
                .mapNotNull { authType ->
                    preferences[userId(authType)]?.let { userId ->
                        authType to UserShort(
                            id = userId.toInt(),
                            nickname = preferences[userNickname(authType)] ?: "",
                            avatarUrl = preferences[userAvatar(authType)] ?: "",
                            profileBannerUrl = preferences[userBanner(authType)]
                        )
                    }
                }
                .toMap()
        }

    override val settingsFlow: Flow<Settings> = dataStore.data
        .map { preferences ->
            Settings(
                serviceUpdateState = preferences[TRACKER_SERVICE_UPDATE] ?: true,
                appUiMode = AppUiMode.fromString(preferences[APP_UI_MODE]),
                browseUiMode = BrowseUiMode.fromString(preferences[BROWSE_UI_MODE]),
                trackMode = preferences[TRACK_MODE]?.let { MediaType.valueOf(it) }
                    ?: MediaType.ANIME
            )
    }

    override val themeSettingsFlow: Flow<ThemeSettings> = dataStore.data
        .map { preferences ->
            ThemeSettings(
                themeMode = ThemeMode.valueOf(preferences[THEME_KEY] ?: ThemeMode.SYSTEM.name),
                isOledEnabled = preferences[OLED_KEY] ?: false,
                isDynamicThemeEnabled = preferences[DYNAMIC_THEME_KEY] ?: false,
                paletteStyle = PaletteStyle.valueOf(preferences[PALETTE_STYLE_KEY] ?: PaletteStyle.Expressive.name),
                primaryColor = preferences[PRIMARY_COLOR_KEY]?.let { colorKey ->
                    Color.fromColorLong(colorKey)
                } ?: Color(0xFF526CFD),
                useSystemWallpaperColor = preferences[SYSTEM_WALLPAPER_COLOR] ?: true
            )
        }
    override val notificationSettingsFlow: Flow<NotificationSettings> = dataStore.data
        .map { preferences ->
            val currentAuthType = preferences[AUTH_TYPE]?.let { authType ->
                AuthType.valueOf(authType)
            } ?: AuthType.ANILIST

            NotificationSettings(
                showNotifications = preferences[SHOW_NOTIFICATIONS] ?: false,
                showAiringNotifications = preferences[SHOW_AIRING_NOTIFICATIONS] ?: true,
                showUpcomingNotifications = preferences[SHOW_UPCOMING_NOTIFICATIONS] ?: true,
                airingDelay = preferences[AIRING_NOTIFICATIONS_DELAY] ?: 0f,
                timeRange = (preferences[NOTIFICATIONS_TIME_RANGE_START] ?: 0f) to
                    (preferences[NOTIFICATIONS_TIME_RANGE_END] ?: 1440f),
                lastNotificationTimestamp = Instant.fromEpochMilliseconds(
                    preferences[userLastNotificationTimestamp(currentAuthType)] ?: 0L
                )
            )
        }

    override val browseUiSettingsFlow: Flow<BrowseUiSettings> = dataStore.data
        .map { preferences ->
            BrowseUiSettings(
                appUiMode = AppUiMode.fromString(preferences[APP_UI_MODE]),
                browseUiMode = BrowseUiMode.fromString(preferences[BROWSE_UI_MODE]),
                browseOngoingOrder = getBrowseOngoingOrder(preferences)
            )
        }

    private suspend fun getBrowseOngoingOrder(preferences: Preferences): MediaSort {
        return when(authTypeFlow.first()) {
            AuthType.SHIKIMORI -> MediaSort.Shikimori.from(
                name = preferences[SHIKI_BROWSE_ONGOING_ORDER] ?: MediaSort.Common.SCORE.name
            )
            AuthType.ANILIST -> MediaSort.Anilist.from(
                name = preferences[AL_BROWSE_ONGOING_ORDER] ?: MediaSort.Common.POPULARITY.name
            )
            else -> MediaSort.Common.POPULARITY
        }
    }

    override val mangaSettingsFlow: Flow<MangaChapterSettings> = dataStore.data
        .map { preferences ->
            MangaChapterSettings(
                chapterUIMode = ChapterUIMode.entries.find { it.name == preferences[CHAPTER_UI_MODE] }
                    ?: ChapterUIMode.SCROLL,
                isDataSaverEnabled = preferences[DATA_SAVER_MODE] ?: false,
                updateTrackProgress = preferences[TRACKER_CHAPTER_UPDATE] ?: false
            )
        }

    override val localeFlow: Flow<String> = dataStore.data
        .map { preferences ->
            preferences[LOCALE_KEY] ?: Locale.getDefault().language
        }

    override val chapterLanguagesFlow: Flow<Set<String>> = dataStore.data
        .map { preferences ->
            preferences[TRANSLATED_LANGUAGES] ?: emptySet()
        }

    override fun scoreFormat(authType: AuthType): Flow<ScoreFormat> = dataStore.data
        .map { preferences ->
            preferences[userScoreFormat(authType)]?.let { format ->
                ScoreFormat.valueOf(format)
            } ?: ScoreFormat.POINT_10
        }

    override suspend fun saveAuthType(authType: AuthType) {
        dataStore.edit { preferences ->
            preferences[AUTH_TYPE] = authType.name
        }
    }

    override suspend fun saveUserData(user: CurrentUser, authType: AuthType) {
        dataStore.edit { preferences ->
            preferences[userId(authType)] = user.id.toString()
            preferences[userNickname(authType)] = user.nickname
            preferences[userAvatar(authType)] = user.avatarUrl
            user.profileBannerUrl?.let { profileBannerUrl ->
                preferences[userBanner(authType)] = profileBannerUrl
            }
            preferences[userScoreFormat(authType)] = user.scoreFormat.name
            user.customLists.forEach { [mediaType, lists] ->
                when (mediaType) {
                    MediaType.ANIME -> preferences[userCustomAnimeLists(authType)] = Json.encodeToString(lists.distinct())
                    MediaType.MANGA -> preferences[userCustomMangaLists(authType)] = Json.encodeToString(lists.distinct())
                }
            }
            if (user.notificationPreferences.isNotEmpty()) {
                preferences[userDisabledNotificationTypes(authType)] = user.notificationPreferences
                    .filter { !it.value }
                    .keys
                    .map { it.name }
                    .toSet()
            }
            user.unreadNotificationsCount?.let { unreadNotificationsCount ->
                preferences[userUnreadNotificationsCount(authType)] = unreadNotificationsCount
            }
        }
    }

    override suspend fun saveUnreadCount(unreadNotificationsCount: Int) {
        dataStore.edit { preferences ->
            val currentAuthType = preferences[AUTH_TYPE]?.let { authType ->
                AuthType.valueOf(authType)
            } ?: AuthType.ANILIST

            preferences[userUnreadNotificationsCount(currentAuthType)] = unreadNotificationsCount
        }
    }

    override suspend fun saveServiceUpdatePreference(shouldUpdate: Boolean) {
        dataStore.edit { preferences ->
            preferences[TRACKER_SERVICE_UPDATE] = shouldUpdate
        }
    }

    override suspend fun saveAppUiMode(appUiMode: AppUiMode) {
        dataStore.edit { preferences ->
            preferences[APP_UI_MODE] = appUiMode.name
        }
    }

    override suspend fun saveBrowseUiMode(browseUiMode: BrowseUiMode) {
        dataStore.edit { preferences ->
            preferences[BROWSE_UI_MODE] = browseUiMode.name
        }
    }

    override suspend fun saveBrowseOngoingOrder(ongoingOrder: MediaSort) {
        val key = when(authTypeFlow.first()) {
            AuthType.SHIKIMORI -> SHIKI_BROWSE_ONGOING_ORDER
            AuthType.ANILIST -> AL_BROWSE_ONGOING_ORDER
            else -> SHIKI_BROWSE_ONGOING_ORDER
        }

        dataStore.edit { preferences ->
            preferences[key] = ongoingOrder.toString()
        }
    }

    override suspend fun saveTheme(themeMode: ThemeMode) {
        dataStore.edit { preferences ->
            preferences[THEME_KEY] = themeMode.name
        }
    }

    override suspend fun saveOLEDMode(isEnabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[OLED_KEY] = isEnabled
        }
    }

    override suspend fun saveDynamicMode(isDynamicTheme: Boolean) {
        dataStore.edit { preferences ->
            preferences[DYNAMIC_THEME_KEY] = isDynamicTheme
        }
    }

    override suspend fun savePaletteStyle(paletteStyle: PaletteStyle) {
        dataStore.edit { preferences ->
            preferences[PALETTE_STYLE_KEY] = paletteStyle.name
        }
    }

    override suspend fun savePrimaryColorPreferences(
        color: Color,
        useSystemWallpaperColor: Boolean
    ) {
        dataStore.edit { preferences ->
            preferences[PRIMARY_COLOR_KEY] = color.toColorLong()
            preferences[SYSTEM_WALLPAPER_COLOR] = useSystemWallpaperColor
        }
    }

    override suspend fun saveLocale(locale: String) {
        dataStore.edit { preferences ->
            preferences[LOCALE_KEY] = locale
        }
    }

    override suspend fun saveTrackMode(mediaType: MediaType) {
        dataStore.edit { preferences ->
            preferences[TRACK_MODE] = mediaType.name
        }
    }

    override suspend fun saveDataSaverMode(newMode: Boolean) {
        dataStore.edit { preferences ->
            preferences[DATA_SAVER_MODE] = newMode
        }
    }

    override suspend fun saveTrackerChapterUpdate(isEnabled: Boolean) {
        dataStore.edit { preferences ->
            preferences[TRACKER_CHAPTER_UPDATE] = isEnabled
        }
    }

    override suspend fun saveChapterUiMode(newMode: ChapterUIMode) {
        dataStore.edit { preferences ->
            preferences[CHAPTER_UI_MODE] = newMode.name
        }
    }

    override suspend fun updateMangaSettings(settings: MangaChapterSettings) {
        dataStore.edit { preferences ->
            preferences[CHAPTER_UI_MODE] = settings.chapterUIMode.name
            preferences[DATA_SAVER_MODE] = settings.isDataSaverEnabled
            preferences[TRACKER_CHAPTER_UPDATE] = settings.updateTrackProgress
        }
    }

    override suspend fun saveChapterLanguages(chapterLanguages: Set<String>) {
        dataStore.edit { preferences ->
            preferences[TRANSLATED_LANGUAGES] = chapterLanguages
        }
    }

    override suspend fun savePreferredTitleType(preferredType: PreferredTitleType) {
        dataStore.edit { preferences ->
            preferences[TITLE_TYPE] = preferredType.name
        }
    }

    override suspend fun saveScoreFormat(scoreFormat: ScoreFormat) {
        dataStore.edit { preferences ->
            val currentAuthType = preferences[AUTH_TYPE]?.let { authType ->
                AuthType.valueOf(authType)
            } ?: AuthType.ANILIST

            preferences[userScoreFormat(currentAuthType)] = scoreFormat.name
        }
    }

    override suspend fun saveCustomLists(lists: Map<MediaType, List<String>>) {
        dataStore.edit { preferences ->
            val currentAuthType = preferences[AUTH_TYPE]
                ?.let(AuthType::valueOf)
                ?: AuthType.ANILIST

            lists.forEach { [mediaType, lists] ->
                val key = when (mediaType) {
                    MediaType.ANIME -> userCustomAnimeLists(currentAuthType)
                    MediaType.MANGA -> userCustomMangaLists(currentAuthType)
                }

                preferences[key] = Json.encodeToString(lists.distinct())
            }
        }
    }

    override suspend fun deleteCustomList(
        mediaType: MediaType,
        listName: String
    ) {
        dataStore.edit { preferences ->
            val currentAuthType = preferences[AUTH_TYPE]
                ?.let(AuthType::valueOf)
                ?: AuthType.ANILIST

            val key = when (mediaType) {
                MediaType.ANIME -> userCustomAnimeLists(currentAuthType)
                MediaType.MANGA -> userCustomMangaLists(currentAuthType)
            }

            preferences[key]?.let { json ->
                val names = Json.decodeFromString<List<String>>(json)
                preferences[key] = Json.encodeToString(names - listName)
            }
        }
    }

    override suspend fun saveNotificationPreferences(preferences: Map<NotificationType, Boolean>) {
        dataStore.edit { prefs ->
            val currentAuthType = prefs[AUTH_TYPE]?.let { authType ->
                AuthType.valueOf(authType)
            } ?: AuthType.ANILIST

            prefs[userDisabledNotificationTypes(currentAuthType)] = preferences
                .filter { !it.value }
                .keys
                .map { it.name }
                .toSet()
        }
    }

    override suspend fun saveNotificationTimestamp(instant: Instant) {
        dataStore.edit { preferences ->
            val currentAuthType = preferences[AUTH_TYPE]?.let { authType ->
                AuthType.valueOf(authType)
            } ?: AuthType.ANILIST

            preferences[userLastNotificationTimestamp(currentAuthType)] = instant.toEpochMilliseconds()
        }
    }

    override suspend fun saveShowNotifications(value: Boolean) {
        dataStore.edit { preferences ->
            preferences[SHOW_NOTIFICATIONS] = value
        }
    }

    override suspend fun saveAiringNotifications(value: Boolean) {
        dataStore.edit { preferences ->
            preferences[SHOW_AIRING_NOTIFICATIONS] = value
        }
    }

    override suspend fun saveUpcomingNotifications(value: Boolean) {
        dataStore.edit { preferences ->
            preferences[SHOW_UPCOMING_NOTIFICATIONS] = value
        }
    }

    override suspend fun saveAiringDelay(delay: Float) {
        dataStore.edit { preferences ->
            preferences[AIRING_NOTIFICATIONS_DELAY] = delay
        }
    }

    override suspend fun saveTimeRange(range: Pair<Float, Float>) {
        dataStore.edit { preferences ->
            preferences[NOTIFICATIONS_TIME_RANGE_START] = range.first
            preferences[NOTIFICATIONS_TIME_RANGE_END] = range.second
        }
    }

    override suspend fun clearUserData() {
        dataStore.edit { preferences ->
            AuthType.entries.forEach { authType ->
                preferences.remove(userId(authType))
                preferences.remove(userNickname(authType))
                preferences.remove(userAvatar(authType))
                preferences.remove(userBanner(authType))
                preferences.remove(userCustomAnimeLists(authType))
                preferences.remove(userCustomMangaLists(authType))
            }

            preferences.remove(AUTH_TYPE)
            preferences.remove(TITLE_TYPE)
        }
    }

    override suspend fun clearUserData(authType: AuthType) {
        dataStore.edit { preferences ->
            preferences.remove(userId(authType))
            preferences.remove(userNickname(authType))
            preferences.remove(userAvatar(authType))
            preferences.remove(userBanner(authType))
        }
    }
}