package com.example.shikiflow.presentation.screen.more.profile

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.lerp
import com.example.shikiflow.R
import com.example.shikiflow.domain.model.auth.AuthType
import com.example.shikiflow.domain.model.user.CurrentUser
import com.example.shikiflow.domain.model.user.BaseUser
import com.example.shikiflow.domain.model.user.UserFollow
import com.example.shikiflow.presentation.common.DynamicTopAppBar
import com.example.shikiflow.presentation.common.image.BaseImage
import com.example.shikiflow.presentation.common.image.ImageType
import com.example.shikiflow.presentation.common.foregroundGradient
import com.example.shikiflow.presentation.common.mappers.UserMapper.displayValue
import com.example.shikiflow.presentation.common.mappers.UserMapper.iconResource
import com.example.shikiflow.presentation.common.toIcon

@Composable
fun ProfileAppBar(
    userData: BaseUser?,
    userFollow: UserFollow?,
    authType: AuthType?,
    scrollBehavior: TopAppBarScrollBehavior,
    statusBarsPadding: PaddingValues,
    navOptions: ProfileNavOptions,
    onToggleFollow: (Boolean, Boolean) -> Unit,
    modifier: Modifier = Modifier,
    backgroundColor: Color = MaterialTheme.colorScheme.background
) {
    DynamicTopAppBar(
        expandedHeight = 160.dp,
        collapsedHeight = 108.dp,
        scrollBehavior = scrollBehavior,
        modifier = modifier,
        backgroundColor = backgroundColor
    ) { offsetDp ->
        val maxOffsetDp = 52.dp
        val progress = (offsetDp / maxOffsetDp).coerceIn(0f, 1f)

        Box(modifier = Modifier.fillMaxSize()) {
            userData?.profileBannerUrl?.let { profileBanner ->
                BaseImage(
                    model = profileBanner,
                    contentScale = ContentScale.FillWidth,
                    imageType = ImageType.Screenshot(
                        width = Dp.Unspecified,
                        shape = RoundedCornerShape(0.dp)
                    ),
                    modifier = Modifier
                        .foregroundGradient(
                            gradientColors = listOf(
                                Color.Transparent,
                                backgroundColor
                            )
                        )
                )
            }

            userData?.let {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(
                            top = statusBarsPadding.calculateTopPadding(),
                            start = 12.dp,
                            end = 12.dp
                        ),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    UserComponent(
                        userData = userData,
                        isFollower = userFollow?.isFollower == true,
                        imageType = ImageType.Custom(
                            width = lerp(108.dp, 60.dp, progress),
                            aspectRatio = 1f,
                            shape = RoundedCornerShape(percent = 16)
                        ),
                        backgroundColor = backgroundColor,
                        isScrolled = scrollBehavior.state.collapsedFraction == 1f,
                        modifier = Modifier
                            .fillMaxHeight()
                            .weight(1f, fill = false)
                            .align(Alignment.Bottom)
                    )

                    if(userData is CurrentUser) {
                        Row(
                            modifier = Modifier.align(Alignment.Top),
                            horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.End)
                        ) {
                            if (authType == AuthType.ANILIST) {
                                IconButton(
                                    shape = RoundedCornerShape(percent = 32),
                                    onClick = { navOptions.navigateToNotifications() },
                                    colors = IconButtonDefaults.iconButtonColors(
                                        containerColor = backgroundColor.copy(alpha = 0.35f)
                                    )
                                ) {
                                    BadgedBox(
                                        badge = {
                                            userData.unreadNotificationsCount?.let { unreadCount ->
                                                if (unreadCount > 0) {
                                                    Badge(
                                                        containerColor = MaterialTheme.colorScheme.errorContainer,
                                                        contentColor = MaterialTheme.colorScheme.onErrorContainer
                                                    ) {
                                                        Text(
                                                            text = unreadCount.toString(),
                                                            style = MaterialTheme.typography.labelSmall
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Notifications,
                                            contentDescription = "Notifications"
                                        )
                                    }
                                }
                            }

                            IconButton(
                                shape = RoundedCornerShape(percent = 32),
                                onClick = { navOptions.navigateToSettings() },
                                colors = IconButtonDefaults.iconButtonColors(
                                    containerColor = backgroundColor.copy(alpha = 0.35f)
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Settings,
                                    contentDescription = "Settings"
                                )
                            }

                            IconButton(
                                shape = RoundedCornerShape(percent = 32),
                                onClick = { navOptions.navigateToAbout() },
                                colors = IconButtonDefaults.iconButtonColors(
                                    containerColor = backgroundColor.copy(alpha = 0.35f)
                                )
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = "About App"
                                )
                            }
                        }
                    } else {
                        AnimatedVisibility(
                            visible = userFollow != null && authType == AuthType.ANILIST,
                            enter = fadeIn() + slideInHorizontally(
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioNoBouncy,
                                    stiffness = Spring.StiffnessMediumLow
                                ),
                                initialOffsetX = { it / 2 }
                            ),
                            exit = fadeOut() + slideOutHorizontally(
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioNoBouncy,
                                    stiffness = Spring.StiffnessMediumLow
                                ),
                                targetOffsetX = { it / 2 }
                            ),
                            modifier = Modifier.align(Alignment.Bottom)
                        ) {
                            UserFollowComponent(
                                userFollow = userFollow!!,
                                onToggleFollow = onToggleFollow
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun UserComponent(
    userData: BaseUser,
    isFollower: Boolean,
    imageType: ImageType,
    backgroundColor: Color,
    isScrolled: Boolean,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.Start),
        verticalAlignment = Alignment.Bottom
    ) {
        BaseImage(
            model = userData.avatarUrl,
            contentDescription = "Avatar",
            imageType = imageType
        )

        Column(
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if(isFollower) {
                AnimatedVisibility(
                    visible = !isScrolled,
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    Text(
                        text = stringResource(R.string.profile_follows_you),
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = MaterialTheme.colorScheme.onTertiaryContainer
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier
                            .clip(RoundedCornerShape(percent = 16))
                            .background(MaterialTheme.colorScheme.tertiaryContainer)
                            .padding(horizontal = 6.dp, vertical = 4.dp)
                    )
                }
            }

            Text(
                text = userData.nickname,
                style = MaterialTheme.typography.bodyLarge.copy(
                    color = MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.SemiBold
                ),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier
                    .clip(RoundedCornerShape(percent = 24))
                    .background(backgroundColor.copy(alpha = 0.35f))
                    .padding(horizontal = 6.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
private fun UserFollowComponent(
    userFollow: UserFollow,
    onToggleFollow: (Boolean, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val rotationState by animateFloatAsState(
        targetValue = if (userFollow.isFollowing) 45f else 0f,
        animationSpec = MaterialTheme.motionScheme.defaultSpatialSpec()
    )

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.secondaryContainer)
            .clickable {
                val pair = when {
                    userFollow.isFollowRequested == true -> false to true
                    else -> userFollow.isFollowing to false
                }

                onToggleFollow(pair.first, pair.second)
            }
            .padding(horizontal = 8.dp, vertical = 4.dp)
            .animateContentSize(),
        horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.Start),
        verticalAlignment = Alignment.CenterVertically
    ) {
        userFollow.iconResource().toIcon(
            tint = MaterialTheme.colorScheme.onSecondaryContainer,
            modifier = Modifier
                .size(20.dp)
                .rotate(rotationState)
        )

        Text(
            text = stringResource(userFollow.displayValue()),
            style = MaterialTheme.typography.bodySmall.copy(
                textAlign = TextAlign.Center,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
        )
    }
}