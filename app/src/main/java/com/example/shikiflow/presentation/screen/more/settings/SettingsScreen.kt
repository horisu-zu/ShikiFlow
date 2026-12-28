package com.example.shikiflow.presentation.screen.more.settings

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SheetValue
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.fastRoundToInt
import androidx.core.app.ActivityCompat
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.shikiflow.R
import com.example.shikiflow.domain.model.auth.AuthType
import com.example.shikiflow.domain.model.common.FileSize
import com.example.shikiflow.domain.model.common.ScoreFormat
import com.example.shikiflow.domain.model.episode_notification.EpisodeNotificationType
import com.example.shikiflow.domain.model.media_details.PreferredTitleType
import com.example.shikiflow.presentation.common.CustomDialog
import com.example.shikiflow.domain.model.settings.ChapterUIMode
import com.example.shikiflow.presentation.viewmodel.settings.SettingsViewModel
import com.example.shikiflow.domain.model.settings.AppUiMode
import com.example.shikiflow.domain.model.tracks.MediaType
import com.example.shikiflow.presentation.common.mappers.MediaTypeMapper.displayValue
import com.example.shikiflow.presentation.common.mappers.ScoreFormatMapper.displayValue
import com.example.shikiflow.presentation.common.mappers.SettingsMapper.displayValue
import com.example.shikiflow.presentation.common.mappers.SettingsMapper.iconResource
import com.example.shikiflow.utils.Converter
import com.example.shikiflow.presentation.common.IconResource
import com.example.shikiflow.utils.LocaleUtils
import com.example.shikiflow.utils.LocaleUtils.getAvailableLocales
import com.example.shikiflow.utils.ThemeMode
import com.example.shikiflow.utils.ThemeMode.Companion.isDarkTheme
import com.example.shikiflow.utils.WebIntent.openActionView
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    settingsViewModel: SettingsViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val resources = LocalResources.current

    val settingsState by settingsViewModel.settingsState.collectAsStateWithLifecycle()
    val openCacheDialog = remember { mutableStateOf(false) }
    var showColorPickerBottomSheet by remember { mutableStateOf(false) }
    var showLanguagesBottomSheet by remember { mutableStateOf(false) }
    var showCustomListsBottomSheet by remember { mutableStateOf(false) }
    var showPaletteStyleBottomSheet by remember { mutableStateOf(false) }
    val showNotificationsBottomSheet = remember { mutableStateOf(false) }

    val sheetState = rememberBottomSheetState(initialValue = SheetValue.Hidden)
    val scope = rememberCoroutineScope()
    val bottomSheetConfig = remember { mutableStateOf<BottomSheetConfig?>(null) }
    var selectedTracker by remember { mutableStateOf<AuthType?>(null) }

    val availableLocales = remember { context.getAvailableLocales() }
    var currentLocale by remember { mutableStateOf(LocaleUtils.getDefaultLocale()) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        settingsViewModel.setNotifications(granted)
    }

    if(openCacheDialog.value) {
        CustomDialog(
            onDismissRequest = { openCacheDialog.value = false },
            text = stringResource(R.string.settings_cache_confirmation),
            confirmButtonText = stringResource(R.string.settings_cache_button_label),
            onConfirm = { settingsViewModel.clearCache() }
        )
    }

    LaunchedEffect(Unit) {
        settingsViewModel.loadCacheSize()
    }

    Scaffold { innerPadding ->
        settingsState.themeSettings?.let { themeSettings ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(
                        top = innerPadding.calculateTopPadding(),
                        start = 24.dp,
                        end = 24.dp,
                        bottom = 12.dp
                    ),
                verticalArrangement = Arrangement.spacedBy(12.dp, Alignment.Top)
            ) {
                SettingsSection(
                    title = stringResource(R.string.settings_account_section_title),
                    items = listOfNotNull(
                        settingsState.user?.let { userData ->
                            SectionItem.User(
                                title = userData.nickname,
                                displayValue = stringResource(R.string.settings_sign_out),
                                authType = settingsState.authType,
                                imageUrl = userData.avatarUrl,
                                onClick = { settingsViewModel.logout() }
                            )
                        },
                        SectionItem.TrackerServices(
                            title = stringResource(R.string.settings_tracker_services_title),
                            currentAuthType = settingsState.authType,
                            serviceUpdateState = settingsState.settings.serviceUpdateState,
                            connectedServicesMap = settingsState.connectedServices,
                            onServiceClick = { authType, isConnected ->
                                when(isConnected) {
                                    true -> {
                                        selectedTracker = authType
                                    }
                                    false -> {
                                        val authUrl = settingsViewModel.getAuthorizationUrl(authType)

                                        context.openActionView(authUrl)
                                    }
                                }
                            },
                            onServiceUpdateToggle = {
                                settingsViewModel.setTrackerServiceUpdate(!settingsState.settings.serviceUpdateState)
                            }
                        ),
                        SectionItem.Default(
                            title = stringResource(R.string.settings_resync_tracks_label),
                            displayValue = stringResource(R.string.settings_resync_tracks_value),
                            trailingIcon = IconResource.Drawable(R.drawable.ic_sync),
                            onClick = { settingsViewModel.syncTracks() }
                        )
                    )
                )

                SettingsSection(
                    title = stringResource(R.string.settings_theme_section_title),
                    items = listOf(
                        SectionItem.Mode(
                            title = stringResource(R.string.settings_dynamic_theme_label),
                            displayValue = when (themeSettings.isDynamicThemeEnabled) {
                                true -> stringResource(R.string.settings_enabled)
                                false -> stringResource(R.string.settings_disabled)
                            },
                            entries = listOf(
                                stringResource(R.string.settings_enabled),
                                stringResource(R.string.settings_disabled)
                            ),
                            iconResources = listOf(
                                IconResource.Drawable(resId = R.drawable.ic_palette),
                                IconResource.Drawable(resId = R.drawable.ic_format_paint)
                            ),
                            onClick = { index ->
                                settingsViewModel.setDynamicTheme(
                                    when(index) {
                                        0 -> true
                                        else -> false
                                    }
                                )
                            }
                        ),
                        SectionItem.Default(
                            title = stringResource(R.string.settings_palette_style_label),
                            displayValue = themeSettings.paletteStyle.name,
                            isVisible = themeSettings.isDynamicThemeEnabled,
                            onClick = { showPaletteStyleBottomSheet = true }
                        ),
                        SectionItem.Mode(
                            title = stringResource(R.string.settings_app_theme_label),
                            displayValue = stringResource(themeSettings.themeMode.displayValue()),
                            entries = ThemeMode.entries.map { stringResource(it.displayValue()) },
                            iconResources = ThemeMode.entries.map { it.iconResource() },
                            weights = listOf(3f, 2f, 2f),
                            onClick = { index ->
                                settingsViewModel.setTheme(ThemeMode.entries[index])
                            }
                        ),
                        SectionItem.Default(
                            title = stringResource(R.string.settings_theme_primary_color),
                            displayValue = stringResource(R.string.settings_theme_primary_color_desc),
                            isVisible = themeSettings.isDynamicThemeEnabled,
                            onClick = { showColorPickerBottomSheet = true }
                        ),
                        SectionItem.Switch(
                            title = stringResource(R.string.settings_oled_theme),
                            displayValue = stringResource(R.string.settings_oled_desc),
                            isChecked = themeSettings.isOledEnabled,
                            isVisible = themeSettings.themeMode.isDarkTheme(isSystemInDarkTheme()),
                            onClick = {
                                settingsViewModel.setOled(!themeSettings.isOledEnabled)
                            }
                        )
                    )
                )

                SettingsSection(
                    title = stringResource(R.string.seetings_interface_section_title),
                    items = listOf(
                        SectionItem.Default(
                            title = stringResource(R.string.settings_language_label),
                            displayValue = availableLocales[currentLocale] ?: stringResource(R.string.settings_language_system),
                            onClick = {
                                bottomSheetConfig.value = BottomSheetConfig(
                                    title = resources.getString(R.string.settings_language_select),
                                    options = availableLocales.values.toList(),
                                    currentValue = availableLocales[currentLocale] ?: resources.getString(R.string.settings_language_system),
                                    onOptionClick = { selectedIndex ->
                                        currentLocale = availableLocales.keys.toList()[selectedIndex]
                                        LocaleUtils.setDefaultLocale(currentLocale)

                                        scope.launch { sheetState.hide() }.invokeOnCompletion {
                                            bottomSheetConfig.value = null
                                        }
                                    }
                                )
                            }
                        ),
                        SectionItem.Default(
                            title = stringResource(R.string.settings_preferred_title_type),
                            displayValue = stringResource(settingsState.userSettings.preferredTitleType.displayValue()),
                            onClick = {
                                val filteredTypes = PreferredTitleType.entries
                                    .filter { type ->
                                        if (settingsState.authType == AuthType.ANILIST) {
                                            type != PreferredTitleType.RUSSIAN
                                        } else true
                                    }

                                bottomSheetConfig.value = BottomSheetConfig(
                                    title = resources.getString(R.string.settings_preferred_title_type_desc),
                                    options = filteredTypes.map {
                                        resources.getString(it.displayValue())
                                    },
                                    currentValue = resources.getString(
                                        settingsState.userSettings.preferredTitleType.displayValue()
                                    ),
                                    onOptionClick = { selectedIndex ->
                                        settingsViewModel.setTitleType(filteredTypes[selectedIndex])
                                        scope.launch { sheetState.hide() }.invokeOnCompletion {
                                            bottomSheetConfig.value = null
                                        }
                                    }
                                )
                            }
                        ),
                        SectionItem.Default(
                            title = stringResource(R.string.settings_track_mode),
                            displayValue = stringResource(settingsState.settings.trackMode.displayValue()),
                            onClick = {
                                bottomSheetConfig.value = BottomSheetConfig(
                                    title = resources.getString(R.string.settings_track_mode_select),
                                    options = MediaType.entries.map { resources.getString(it.displayValue()) },
                                    currentValue = resources.getString(settingsState.settings.trackMode.displayValue()),
                                    onOptionClick = { selectedIndex ->
                                        settingsViewModel.setTrackMode(MediaType.entries[selectedIndex])
                                        scope.launch { sheetState.hide() }.invokeOnCompletion {
                                            bottomSheetConfig.value = null
                                        }
                                    }
                                )
                            }
                        ),
                        SectionItem.Default(
                            title = stringResource(R.string.settings_app_ui_mode),
                            displayValue = stringResource(settingsState.settings.appUiMode.displayValue()),
                            onClick = {
                                bottomSheetConfig.value = BottomSheetConfig(
                                    title = resources.getString(R.string.settings_app_mode_select),
                                    options = AppUiMode.entries.map { resources.getString(it.displayValue()) },
                                    currentValue = resources.getString(settingsState.settings.appUiMode.displayValue()),
                                    onOptionClick = { selectedIndex ->
                                        settingsViewModel.setAppUiMode(AppUiMode.entries[selectedIndex])
                                        scope.launch { sheetState.hide() }.invokeOnCompletion {
                                            bottomSheetConfig.value = null
                                        }
                                    }
                                )
                            }
                        )
                    )
                )

                AnimatedVisibility(
                    visible = settingsState.authType == AuthType.ANILIST
                ) {
                    SettingsSection(
                        title = stringResource(R.string.settings_lists_label),
                        items = listOf(
                            SectionItem.Default(
                                title = stringResource(R.string.settings_score_format),
                                displayValue = stringResource(settingsState.userSettings.scoreFormat.displayValue()),
                                onClick = {
                                    bottomSheetConfig.value = BottomSheetConfig(
                                        title = resources.getString(R.string.settings_score_format_desc),
                                        options = ScoreFormat.entries.map { format ->
                                            resources.getString(format.displayValue())
                                        },
                                        currentValue = resources.getString(settingsState.userSettings.scoreFormat.displayValue()),
                                        onOptionClick = { selectedIndex ->
                                            settingsViewModel.setScoreFormat(ScoreFormat.entries[selectedIndex])

                                            scope.launch { sheetState.hide() }.invokeOnCompletion {
                                                bottomSheetConfig.value = null
                                            }
                                        }
                                    )
                                }
                            ),
                            SectionItem.Default(
                                title = stringResource(R.string.settings_custom_lists_label),
                                displayValue = buildString {
                                    append(stringResource(
                                        R.string.media_custom_lists,
                                        stringResource(MediaType.ANIME.displayValue())
                                    ))
                                    append(": ${settingsState.userSettings.customLists[MediaType.ANIME]?.size ?: 0}")
                                    append(", ")
                                    append(stringResource(
                                        R.string.media_custom_lists,
                                        stringResource(MediaType.MANGA.displayValue())
                                    ))
                                    append(": ${settingsState.userSettings.customLists[MediaType.MANGA]?.size ?: 0}")
                                },
                                onClick = { showCustomListsBottomSheet = true }
                            )
                        )
                    )
                }

                SettingsSection(
                    title = stringResource(R.string.settings_notifications_section_title),
                    items = listOf(
                        SectionItem.Switch(
                            title = stringResource(R.string.settings_show_notifications_label),
                            displayValue = stringResource(R.string.settings_show_notifications_description),
                            onClick = {
                                if (!settingsState.notificationSettings.showNotifications &&
                                    ActivityCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.POST_NOTIFICATIONS
                                    ) != PackageManager.PERMISSION_GRANTED &&
                                    Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU
                                ) {
                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    settingsViewModel.setNotifications(!settingsState.notificationSettings.showNotifications)
                                }
                            },
                            isChecked = settingsState.notificationSettings.showNotifications
                        ),
                        SectionItem.RangeSlider(
                            title = stringResource(R.string.settings_notifications_delivery_window_label),
                            displayValue = stringResource(R.string.settings_notifications_delivery_window_description),
                            values = settingsState.notificationSettings.timeRange,
                            rangeDisplayValue = { value ->
                                Converter.formatToDisplayTime(value.fastRoundToInt())
                            },
                            range = 0f..1440f,
                            steps = 287,
                            onChange = { newValue ->
                                settingsViewModel.setNotificationsTimeRange(newValue)
                            },
                            onChangeFinished = { settingsViewModel.rescheduleNotificationWork() },
                            isVisible = settingsState.notificationSettings.showNotifications
                        ),
                        SectionItem.Switch(
                            title = stringResource(R.string.airing_premiere_notifications_settings_label),
                            displayValue = stringResource(R.string.airing_premiere_notification_settings_description),
                            onClick = {
                                settingsViewModel.setEpisodeNotifications(
                                    value = !settingsState.notificationSettings.showUpcomingNotifications,
                                    type = EpisodeNotificationType.UPCOMING
                                )
                            },
                            isChecked = settingsState.notificationSettings.showUpcomingNotifications,
                            isVisible = settingsState.notificationSettings.showNotifications
                        ),
                        SectionItem.Switch(
                            title = stringResource(R.string.airing_notifications_settings_label),
                            displayValue = stringResource(R.string.airing_episode_notification_settings_description),
                            onClick = {
                                settingsViewModel.setEpisodeNotifications(
                                    value = !settingsState.notificationSettings.showAiringNotifications,
                                    type = EpisodeNotificationType.AIRING
                                )
                            },
                            isChecked = settingsState.notificationSettings.showAiringNotifications,
                            isVisible = settingsState.notificationSettings.showNotifications
                        ),
                        SectionItem.Slider(
                            title = stringResource(R.string.airing_notifications_settings_delay_label),
                            displayValue = stringResource(R.string.airing_notifications_settings_delay_description),
                            value = settingsState.notificationSettings.airingDelay,
                            trackRange = 0f..120f,
                            onChange = { newValue ->
                                settingsViewModel.setAiringDelay(newValue)
                            },
                            onChangeFinished = { settingsViewModel.rescheduleNotificationWork() },
                            isVisible = settingsState.notificationSettings.showNotifications &&
                                settingsState.notificationSettings.showAiringNotifications
                        ),
                        SectionItem.Default(
                            title = stringResource(R.string.settings_notifications_preferences_label),
                            displayValue = stringResource(R.string.settings_notifications_preferences_description),
                            onClick = { showNotificationsBottomSheet.value = true },
                            isVisible = settingsState.notificationSettings.showNotifications &&
                                settingsState.authType == AuthType.ANILIST
                        )
                    )
                )

                SettingsSection(
                    title = stringResource(R.string.settings_data_section_title),
                    items = listOf(
                        SectionItem.Default(
                            title = stringResource(R.string.settings_clear_cache),
                            displayValue = buildString {
                                settingsState.cacheSize?.let { size ->
                                    append(stringResource(R.string.settings_cache_size))
                                    append(": ")
                                    append(
                                        when(size.unit) {
                                            FileSize.SizeUnit.B -> stringResource(R.string.cache_size_bytes, size.value.toLong())
                                            FileSize.SizeUnit.KB -> stringResource(R.string.cache_size_kbytes, size.value)
                                            FileSize.SizeUnit.MB -> stringResource(R.string.cache_size_mbytes, size.value)
                                            FileSize.SizeUnit.GB -> stringResource(R.string.cache_size_gbytes, size.value)
                                        }
                                    )
                                }
                            },
                            onClick = {
                                if(settingsState.cacheSize != FileSize(value = 0.0, unit = FileSize.SizeUnit.B))
                                    openCacheDialog.value = true
                            }
                        )
                    )
                )

                SettingsSection(
                    title = stringResource(R.string.media_type_manga),
                    items = listOf(
                        SectionItem.Mode(
                            title = stringResource(R.string.settings_chapter_ui_mode),
                            displayValue = stringResource(settingsState.mangaSettings.chapterUIMode.displayValue()),
                            entries = ChapterUIMode.entries.map { stringResource(it.displayValue()) },
                            iconResources = ChapterUIMode.entries.map { it.iconResource() },
                            onClick = { index ->
                                settingsViewModel.setChapterUIMode(ChapterUIMode.entries[index])
                            }
                        ),
                        SectionItem.Switch(
                            title = stringResource(R.string.settings_data_saver_mode),
                            displayValue = stringResource(R.string.settings_data_saver_desc),
                            onClick = {
                                settingsViewModel.setDataSaver(!settingsState.mangaSettings.isDataSaverEnabled)
                            },
                            isChecked = settingsState.mangaSettings.isDataSaverEnabled
                        ),
                        SectionItem.Switch(
                            title = stringResource(R.string.settings_update_progress_mode),
                            displayValue = stringResource(R.string.settings_update_progress_desc),
                            onClick = {
                                settingsViewModel.setTrackerChapterUpdate(!settingsState.mangaSettings.updateTrackProgress)
                            },
                            isChecked = settingsState.mangaSettings.updateTrackProgress
                        ),
                        SectionItem.Default(
                            title = stringResource(R.string.settings_chapter_languages),
                            displayValue = stringResource(R.string.settings_chapter_languages_desc),
                            onClick = { showLanguagesBottomSheet = true }
                        )
                    )
                )
            }
        }

        bottomSheetConfig.value?.let { config ->
            SettingsBottomSheet(
                sheetState = sheetState,
                title = config.title,
                currentValue = config.currentValue,
                options = config.options,
                onOptionClick = config.onOptionClick,
                onDismiss = { bottomSheetConfig.value = null }
            )
        }

        if (showColorPickerBottomSheet) {
            settingsState.themeSettings?.let { themeSettings ->
                ColorPickerBottomSheet(
                    currentColor = themeSettings.primaryColor,
                    useSystemWallpaperColor = themeSettings.useSystemWallpaperColor,
                    onDismiss = { showColorPickerBottomSheet = false },
                    onSave = { color, useSystemColor ->
                        settingsViewModel.setPrimaryColorPreferences(color, useSystemColor)
                    }
                )
            }
        }

        if (showLanguagesBottomSheet) {
            LanguagesBottomSheet(
                initialLanguages = settingsState.chapterLanguages,
                onSave = { languagesSet ->
                    settingsViewModel.setChapterLanguages(languagesSet)
                },
                onDismiss = { showLanguagesBottomSheet = false }
            )
        }

        if (showCustomListsBottomSheet) {
            val customMediaLists = remember(settingsState.userSettings.customLists) {
                settingsState.userSettings.customLists.mapValues { [_, value] ->
                    value.map { CustomList(listName = it) }
                }
            }

            CustomListsBottomSheet(
                customMediaLists = customMediaLists,
                onSave = { lists ->
                    settingsViewModel.updateCustomLists(lists)
                },
                onDismiss = { showCustomListsBottomSheet = false },
                onDeleteCustomList = { mediaType, listName ->
                    settingsViewModel.deleteCustomList(mediaType, listName)
                }
            )
        }

        if (showPaletteStyleBottomSheet) {
            settingsState.themeSettings?.let { themeSettings ->
                PaletteStyleBottomSheet(
                    themeSettings = themeSettings,
                    onStyleChange = { paletteStyle ->
                        settingsViewModel.setPaletteStyle(paletteStyle)
                    },
                    onDismiss = { showPaletteStyleBottomSheet = false }
                )
            }
        }

        if (showNotificationsBottomSheet.value) {
            NotificationPreferencesBottomSheet(
                preferences = settingsState.userSettings.notificationPreferences,
                onSave = { preferences ->
                    settingsViewModel.updateNotificationPreferences(preferences)
                },
                onDismiss = { showNotificationsBottomSheet.value = false }
            )
        }

        selectedTracker?.let { authType ->
            settingsState.connectedServices[authType]?.let { serviceUser ->
                TrackerUserBottomSheet(
                    authType = authType,
                    user = serviceUser,
                    onSwitch = { settingsViewModel.setAuthType(authType) },
                    onLogout = { settingsViewModel.clearUserData(authType) },
                    onDismiss = { selectedTracker = null }
                )
            }
        }
    }
}