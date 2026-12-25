package com.example.shikiflow.presentation.screen.more.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.retain.retain
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.shikiflow.R
import com.example.shikiflow.domain.model.auth.AuthType
import com.example.shikiflow.domain.model.user.CurrentUser
import com.example.shikiflow.domain.model.user.FavoriteCategory
import com.example.shikiflow.domain.model.user.UserPrivacy
import com.example.shikiflow.domain.model.user.UserShort
import com.example.shikiflow.domain.model.user.UserStatsCategories.Companion.isEmpty
import com.example.shikiflow.presentation.common.ConnectedButtonGroup
import com.example.shikiflow.presentation.common.ConnectedButtonGroupPlaceholder
import com.example.shikiflow.presentation.common.ErrorItem
import com.example.shikiflow.presentation.screen.main.details.DetailsNavRoute.*
import com.example.shikiflow.presentation.screen.more.profile.favorites.FavoritesSection
import com.example.shikiflow.presentation.screen.more.profile.activity.UserActivitySection
import com.example.shikiflow.presentation.screen.more.profile.social.SocialSection
import com.example.shikiflow.presentation.viewmodel.user.profile.ProfileViewModel
import com.example.shikiflow.presentation.viewmodel.user.profile.ProfileUiState

@Composable
fun ProfileScreen(
    userData: UserShort?,
    navOptions: ProfileNavOptions,
    profileViewModel: ProfileViewModel = hiltViewModel()
) {
    val uiState by profileViewModel.uiState.collectAsStateWithLifecycle()
    val user = remember(userData, uiState.currentUser) {
        userData ?: uiState.currentUser
    }

    LaunchedEffect(user) {
        user?.let {
            profileViewModel.setUser(user)
        }
    }

    user?.let {
        ProfileScreenContent(
            uiState = uiState,
            navOptions = navOptions,
            onPageChange = { index -> profileViewModel.setTab(index) },
            onProfileRefresh = { profileViewModel.onRefresh() },
            onToggleFollow = { requestNote, isFollowing, isFollowRequested ->
                profileViewModel.toggleFollow(user.id, requestNote, isFollowing, isFollowRequested)
            }
        )
    }
}

@Composable
fun ProfileScreenContent(
    uiState: ProfileUiState,
    navOptions: ProfileNavOptions,
    onPageChange: (Int) -> Unit,
    onProfileRefresh: () -> Unit,
    onToggleFollow: (String?, Boolean, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollBehavior = TopAppBarDefaults.exitUntilCollapsedScrollBehavior(
        snapAnimationSpec = MaterialTheme.motionScheme.defaultSpatialSpec()
    )
    val backgroundColor = MaterialTheme.colorScheme.background
    val showFollowRequestBottomSheet = remember { mutableStateOf(false) }

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            ProfileAppBar(
                userData = uiState.user,
                userFollow = uiState.userFollow,
                authType = uiState.authType,
                scrollBehavior = scrollBehavior,
                statusBarsPadding = WindowInsets.statusBars.asPaddingValues(),
                backgroundColor = backgroundColor,
                navOptions = navOptions,
                onToggleFollow = { isFollowing, isFollowRequested ->
                    if (uiState.authType == AuthType.ANILIST &&
                        uiState.userFollow?.privacy == UserPrivacy.FOLLOWER_REQUESTS &&
                        !uiState.userFollow.isFollowRequested!! && !uiState.userFollow.isFollowing
                    ) {
                        showFollowRequestBottomSheet.value = true
                    } else {
                        onToggleFollow(null, isFollowing, isFollowRequested)
                    }
                }
            )
        }
    ) { paddingValues ->
        val horizontalPadding = 12.dp
        val sectionsList = retain(uiState.userStatsCategories) {
            ProfileSectionType.getTabRows(uiState.userStatsCategories)
        }

        Column(
            modifier = modifier
                .fillMaxSize()
                .padding(top = paddingValues.calculateTopPadding())
        ) {
            if(uiState.isLoading && uiState.userStatsCategories.isEmpty()) {
                ConnectedButtonGroupPlaceholder(
                    itemsCount = 3,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                )
            } else if(sectionsList.isNotEmpty()) {
                ConnectedButtonGroup(
                    items = sectionsList,
                    selectedIndex = uiState.selectedTabIndex,
                    onItemSelection = { index ->
                        onPageChange(index)
                    },
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )

                uiState.user?.let { userData ->
                    when(sectionsList[uiState.selectedTabIndex].value) {
                        ProfileSectionType.USER_STATS -> {
                            UserStatsSection(
                                userData = userData,
                                typesList = uiState.userStatsCategories.scoreMediaTypes,
                                isCurrentUser = userData is CurrentUser,
                                horizontalPadding = horizontalPadding,
                                navOptions = navOptions
                            )
                        }
                        ProfileSectionType.ACTIVITY -> {
                            UserActivitySection(
                                userId = userData.id,
                                isRefreshEnabled = scrollBehavior.state.collapsedFraction == 0f,
                                horizontalPadding = horizontalPadding,
                                onRefresh = onProfileRefresh,
                                navOptions = navOptions
                            )
                        }
                        ProfileSectionType.SOCIAL -> {
                            SocialSection(
                                userId = userData.id,
                                socialCategories = uiState.userStatsCategories.socialCategories,
                                isRefreshEnabled = scrollBehavior.state.collapsedFraction == 0f,
                                horizontalPadding = horizontalPadding,
                                onRefresh = onProfileRefresh,
                                navOptions = navOptions
                            )
                        }
                        ProfileSectionType.FAVORITES -> {
                            FavoritesSection(
                                userId = userData.id,
                                favoriteCategories = uiState.userStatsCategories.favoriteCategories,
                                isRefreshEnabled = scrollBehavior.state.collapsedFraction == 0f,
                                horizontalPadding = horizontalPadding,
                                onRefresh = onProfileRefresh,
                                onFavoriteClick = { category, id ->
                                    val detailsNavRoute = when(category) {
                                        FavoriteCategory.ANIME -> AnimeDetails(id)
                                        FavoriteCategory.MANGA -> MangaDetails(id)
                                        FavoriteCategory.CHARACTER -> CharacterDetails(id)
                                        else -> Staff(id)
                                    }

                                    navOptions.navigateToDetails(detailsNavRoute)
                                },
                                onStudioClick = { id, name ->
                                    navOptions.navigateToDetails(Studio(id, name))
                                }
                            )
                        }
                    }
                }
            } else {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    when (
                        uiState.userFollow?.privacy == UserPrivacy.FOLLOWER_REQUESTS ||
                        uiState.errorMessage?.contains("Not Found") == true
                    ) {
                        true -> {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 24.dp, vertical = 12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp, Alignment.Top)
                            ) {
                                Icon(
                                    painter = painterResource(R.drawable.ic_lock),
                                    contentDescription = null,
                                    modifier = Modifier.size(64.dp)
                                )

                                Text(
                                    text = stringResource(
                                        R.string.profile_error_private,
                                        uiState.user?.nickname ?: ""
                                    ),
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        textAlign = TextAlign.Center,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                )

                                if (uiState.userFollow?.privacy == UserPrivacy.FOLLOWER_REQUESTS) {
                                    Text(
                                        text = stringResource(
                                            R.string.profile_error_request_follow,
                                            uiState.user?.nickname ?: ""
                                        ),
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            textAlign = TextAlign.Center,
                                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                                        )
                                    )
                                }
                            }
                        }
                        false -> {
                            when (uiState.errorMessage) {
                                null -> {
                                    ErrorItem(
                                        message = stringResource(
                                            id = R.string.profile_screen_empty,
                                            uiState.user?.nickname ?: ""
                                        )
                                    )
                                }
                                else -> {
                                    ErrorItem(
                                        message = uiState.errorMessage,
                                        showFace = true,
                                        buttonLabel = stringResource(R.string.common_retry),
                                        onButtonClick = { onProfileRefresh() }
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showFollowRequestBottomSheet.value) {
        FollowRequestBottomSheet(
            userNickname = uiState.user?.nickname ?: "",
            onDismiss = { showFollowRequestBottomSheet.value = false },
            onSubmit = { requestNote ->
                val pair = when {
                    uiState.userFollow?.isFollowRequested == true -> false to true
                    else -> (uiState.userFollow?.isFollowing == true) to false
                }

                onToggleFollow(requestNote, pair.first, pair.second)
            }
        )
    }
}