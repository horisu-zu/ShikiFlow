package com.example.shikiflow.presentation.screen.more.notifications

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.times
import com.example.shikiflow.R
import com.example.shikiflow.domain.model.comment.EntityType
import com.example.shikiflow.domain.model.notification.ActivityNotification
import com.example.shikiflow.domain.model.notification.FollowingNotification
import com.example.shikiflow.domain.model.notification.FollowingRequestNotification
import com.example.shikiflow.domain.model.notification.MediaNotification
import com.example.shikiflow.domain.model.notification.Notification
import com.example.shikiflow.domain.model.notification.NotificationType
import com.example.shikiflow.domain.model.notification.SubmissionNotification
import com.example.shikiflow.domain.model.notification.ThreadCommentNotification
import com.example.shikiflow.domain.model.notification.ThreadNotification
import com.example.shikiflow.domain.model.tracks.MediaType
import com.example.shikiflow.domain.model.user.activity.ListNotificationActivity
import com.example.shikiflow.domain.model.user.activity.TextNotificationActivity
import com.example.shikiflow.presentation.common.ExpandableText
import com.example.shikiflow.presentation.common.TextWithIcon
import com.example.shikiflow.presentation.common.image.BaseImage
import com.example.shikiflow.presentation.common.image.ImageType
import com.example.shikiflow.presentation.common.mappers.ListActivityMapper.listActivityDescription
import com.example.shikiflow.presentation.common.mappers.ListActivityMapper.withStyledDigits
import com.example.shikiflow.presentation.common.mappers.NotificationMapper.annotatedText
import com.example.shikiflow.presentation.common.shimmerEffect
import com.example.shikiflow.presentation.screen.main.details.common.comment.CompactUserItem
import com.example.shikiflow.utils.Converter
import com.example.shikiflow.presentation.common.IconResource

@Composable
fun NotificationItem(
    notification: Notification,
    currentUserId: Int?,
    onEntityClick: (EntityType, Int) -> Unit,
    onRequestActionClick: (Int, Int, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    when (notification) {
        is FollowingNotification -> {
            FollowingNotificationItem(
                followingNotification = notification,
                onEntityClick = onEntityClick,
                modifier = modifier
            )
        }
        is FollowingRequestNotification -> {
            FollowRequestNotificationItem(
                followRequestNotification = notification,
                onEntityClick = onEntityClick,
                onRequestActionClick = onRequestActionClick,
                modifier = modifier
            )
        }
        is ActivityNotification -> {
            ActivityNotificationItem(
                activityNotification = notification,
                currentUserId = currentUserId,
                onEntityClick = onEntityClick,
                modifier = modifier
            )
        }
        is ThreadNotification -> {
            ThreadNotificationItem(
                threadNotification = notification,
                onEntityClick = onEntityClick,
                modifier = modifier
            )
        }
        is ThreadCommentNotification -> {
            ThreadCommentNotificationItem(
                threadCommentNotification = notification,
                onEntityClick = onEntityClick,
                modifier = modifier
            )
        }
        is SubmissionNotification -> {
            SubmissionNotificationItem(
                submissionNotification = notification,
                onEntityClick = onEntityClick,
                modifier = modifier
            )
        }
        is MediaNotification -> {
            MediaNotificationItem(
                mediaNotification = notification,
                onEntityClick = onEntityClick,
                modifier = modifier
            )
        }
        else -> {
            Row(
                modifier = modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerLow)
                    .padding(all = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.Start)
            ) {
                Text(
                    text = notification.annotatedText(onEntityClick = onEntityClick),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f)
                )

                Text(
                    text = Converter.formatInstant(instant = notification.createdAt),
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                    )
                )
            }
        }
    }
}

@Composable
fun NotificationItemPlaceholder(
    itemIndex: Int,
    modifier: Modifier = Modifier,
    maxValue: Int = 3
) {
    val indexValue = itemIndex % maxValue + 1

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .padding(all = 8.dp)
            .shimmerEffect(overContent = true),
        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.Start)
    ) {
        Box(
            modifier = Modifier
                .width(36.dp)
                .aspectRatio(2f / 2.85f)
                .background(
                    color = MaterialTheme.colorScheme.onSurface,
                    shape = RoundedCornerShape(percent = 16)
                )
        )

        FlowRow(
            maxLines = 4,
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.Start),
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.weight(1f)
        ) {
            repeat(4 + indexValue * 2) { index ->
                val indexValue = index % 8 + 1
                val itemWidth = when (indexValue <= 4) {
                    true -> 36.dp + indexValue * 12.dp
                    false -> 72.dp - indexValue * 6.dp
                }

                Box(
                    modifier = Modifier
                        .width(itemWidth)
                        .height(MaterialTheme.typography.bodySmall.lineHeight.value.dp)
                        .clip(RoundedCornerShape(percent = 32))
                        .background(MaterialTheme.colorScheme.onSurface)
                )
            }
        }

        Box(
            modifier = Modifier
                .width(40.dp)
                .background(
                    color = MaterialTheme.colorScheme.onSurface,
                    shape = RoundedCornerShape(percent = 32)
                )
        )
    }
}

@Composable
private fun FollowingNotificationItem(
    followingNotification: FollowingNotification,
    onEntityClick: (EntityType, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .padding(all = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.Start)
    ) {
        BaseImage(
            model = followingNotification.user.avatarUrl,
            onClick = { onEntityClick(EntityType.User(followingNotification.user), followingNotification.user.id) },
            imageType = ImageType.Poster(
                width = 36.dp,
                aspectRatio = 1f,
                shape = RoundedCornerShape(percent = 16)
            )
        )

        Text(
            text = followingNotification.annotatedText(onEntityClick = onEntityClick),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f)
        )

        Text(
            text = Converter.formatInstant(instant = followingNotification.createdAt),
            style = MaterialTheme.typography.labelSmall.copy(
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
            )
        )
    }
}

@Composable
private fun MediaNotificationItem(
    mediaNotification: MediaNotification,
    onEntityClick: (EntityType, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .padding(all = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.Start)
    ) {
        mediaNotification.coverImageUrl?.let { imageUrl ->
            BaseImage(
                model = imageUrl,
                imageType = ImageType.Poster(
                    width = 36.dp,
                    shape = RoundedCornerShape(percent = 16)
                ),
                onClick = {
                    onEntityClick(
                        when (mediaNotification.mediaType) {
                            MediaType.ANIME -> EntityType.Anime
                            MediaType.MANGA -> EntityType.Manga
                        },
                        mediaNotification.mediaId
                    )
                }
            )
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.Start)
            ) {
                Text(
                    text = mediaNotification.annotatedText(onEntityClick = onEntityClick),
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f)
                )

                Text(
                    text = Converter.formatInstant(instant = mediaNotification.createdAt),
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                    )
                )
            }

            mediaNotification.reason?.let { reason ->
                Text(
                    text = reason,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.background)
                        .padding(all = 6.dp)
                )
            }
        }
    }
}

@Composable
private fun ActivityNotificationItem(
    activityNotification: ActivityNotification,
    currentUserId: Int?,
    onEntityClick: (EntityType, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val resources = LocalResources.current

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .padding(all = 8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.Top)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.Start)
        ) {
            BaseImage(
                model = activityNotification.user?.avatarUrl,
                onClick = {
                    activityNotification.user?.let { user ->
                        onEntityClick(EntityType.User(user), user.id)
                    }
                },
                imageType = ImageType.Poster(
                    width = 36.dp,
                    aspectRatio = 1f,
                    shape = RoundedCornerShape(percent = 16)
                )
            )

            Text(
                text = activityNotification.annotatedText(onEntityClick = onEntityClick),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f)
            )

            Text(
                text = Converter.formatInstant(instant = activityNotification.createdAt),
                style = MaterialTheme.typography.labelSmall.copy(
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                )
            )
        }

        activityNotification.activity?.let { notificationActivity ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.background)
                    .clickable {
                        onEntityClick(EntityType.Activity(notificationActivity.type), notificationActivity.id)
                    }
                    .padding(all = 6.dp)
            ) {
                when (notificationActivity) {
                    is ListNotificationActivity -> {
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            notificationActivity.coverImageUrl?.let { coverImageUrl ->
                                BaseImage(
                                    model = coverImageUrl,
                                    imageType = ImageType.Poster(
                                        width = 36.dp,
                                        shape = RoundedCornerShape(percent = 16)
                                    )
                                )
                            }

                            Column(
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                notificationActivity.title?.let { mediaTitle ->
                                    Text(
                                        text = mediaTitle,
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }

                                Text(
                                    text = listActivityDescription(
                                        resources = resources,
                                        mediaType = notificationActivity.mediaType,
                                        status = notificationActivity.status,
                                        progress = notificationActivity.progress,
                                        progressVolumes = notificationActivity.progressVolumes,
                                        scoreChange = notificationActivity.scoreChange
                                    ).withStyledDigits(
                                        style = SpanStyle(
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    ),
                                    style = MaterialTheme.typography.labelMedium,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                    is TextNotificationActivity -> {
                        Column(
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            activityNotification.user?.let { sender ->
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.Start),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        CompactUserItem(
                                            userData = sender,
                                            modifier = Modifier.offset((-4).dp),
                                            onUserClick = {
                                                if (sender.id != currentUserId) {
                                                    onEntityClick(EntityType.User(sender), sender.id)
                                                }
                                            }
                                        )

                                        notificationActivity.recipient?.let { recipient ->
                                            Text(
                                                text = "→",
                                                style = MaterialTheme.typography.bodySmall.copy(
                                                    fontWeight = FontWeight.SemiBold
                                                )
                                            )

                                            CompactUserItem(
                                                userData = recipient,
                                                modifier = Modifier.offset((-4).dp),
                                                onUserClick = {
                                                    if (recipient.id != currentUserId) {
                                                        onEntityClick(EntityType.User(recipient), sender.id)
                                                    }
                                                }
                                            )
                                        }
                                    }
                                }
                            }

                            ExpandableText(
                                htmlText = notificationActivity.text,
                                style = MaterialTheme.typography.labelMedium,
                                collapsedMaxLines = 2,
                                onEntityClick = onEntityClick
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ThreadNotificationItem(
    threadNotification: ThreadNotification,
    onEntityClick: (EntityType, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .padding(all = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.Start)
    ) {
        BaseImage(
            model = threadNotification.user?.avatarUrl,
            onClick = {
                threadNotification.user?.let { user ->
                    onEntityClick(EntityType.User(user), user.id)
                }
            },
            imageType = ImageType.Poster(
                width = 36.dp,
                aspectRatio = 1f,
                shape = RoundedCornerShape(percent = 16)
            )
        )

        Text(
            text = threadNotification.annotatedText(onEntityClick = onEntityClick),
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.weight(1f)
        )

        Text(
            text = Converter.formatInstant(instant = threadNotification.createdAt),
            style = MaterialTheme.typography.labelSmall.copy(
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
            )
        )
    }
}

@Composable
private fun ThreadCommentNotificationItem(
    threadCommentNotification: ThreadCommentNotification,
    onEntityClick: (EntityType, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .padding(all = 8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.Top)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.Start)
        ) {
            BaseImage(
                model = threadCommentNotification.user?.avatarUrl,
                onClick = {
                    threadCommentNotification.user?.let { user ->
                        onEntityClick(EntityType.User(user), user.id)
                    }
                },
                imageType = ImageType.Poster(
                    width = 36.dp,
                    aspectRatio = 1f,
                    shape = RoundedCornerShape(percent = 16)
                )
            )

            Text(
                text = threadCommentNotification.annotatedText(onEntityClick = onEntityClick),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f)
            )

            Text(
                text = Converter.formatInstant(instant = threadCommentNotification.createdAt),
                style = MaterialTheme.typography.labelSmall.copy(
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                )
            )
        }

        ExpandableText(
            htmlText = threadCommentNotification.commentText,
            style = MaterialTheme.typography.bodySmall,
            collapsedMaxLines = 2,
            onEntityClick = onEntityClick,
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(MaterialTheme.colorScheme.background)
                .clickable {
                    onEntityClick(EntityType.CommentReply, threadCommentNotification.commentId)
                }
                .padding(all = 6.dp)
        )
    }
}

@Composable
private fun SubmissionNotificationItem(
    submissionNotification: SubmissionNotification,
    onEntityClick: (EntityType, Int) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .padding(all = 8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.Top)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.Start)
        ) {
            BaseImage(
                model = submissionNotification.imageUrl,
                onClick = {
                    val type = when (submissionNotification.type) {
                        NotificationType.MEDIA_SUBMISSION_UPDATE -> {
                            when (submissionNotification.mediaType) {
                                MediaType.ANIME -> EntityType.Anime
                                MediaType.MANGA -> EntityType.Manga
                                null -> null
                            }
                        }
                        NotificationType.STAFF_SUBMISSION_UPDATE -> EntityType.Staff
                        NotificationType.CHARACTER_SUBMISSION_UPDATE -> EntityType.Character
                        else -> null
                    }

                    type?.let {
                        onEntityClick(type, submissionNotification.contentId)
                    }
                },
                imageType = ImageType.Square(
                    width = 36.dp,
                    shape = RoundedCornerShape(percent = 16)
                )
            )

            Text(
                text = submissionNotification.annotatedText(onEntityClick = onEntityClick),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f)
            )

            Text(
                text = Converter.formatInstant(instant = submissionNotification.createdAt),
                style = MaterialTheme.typography.labelSmall.copy(
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                )
            )
        }

        submissionNotification.notes?.let { submissionNotes ->
            Text(
                text = submissionNotes,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.background)
                    .padding(all = 6.dp)
            )
        }
    }
}

@Composable
private fun FollowRequestNotificationItem(
    followRequestNotification: FollowingRequestNotification,
    onEntityClick: (EntityType, Int) -> Unit,
    onRequestActionClick: (Int, Int, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .padding(all = 8.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.Start)
        ) {
            BaseImage(
                model = followRequestNotification.user.avatarUrl,
                onClick = { onEntityClick(EntityType.User(followRequestNotification.user), followRequestNotification.user.id) },
                imageType = ImageType.Square(
                    width = 36.dp,
                    shape = RoundedCornerShape(percent = 16)
                )
            )

            Text(
                text = followRequestNotification.annotatedText(onEntityClick = onEntityClick),
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f)
            )

            Text(
                text = Converter.formatInstant(instant = followRequestNotification.createdAt),
                style = MaterialTheme.typography.labelSmall.copy(
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f)
                )
            )
        }

        AnimatedVisibility(
            visible = followRequestNotification.isPending
        ) {
            Column(
                modifier = Modifier
                    .padding(top = 4.dp)
                    .fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                followRequestNotification.note?.let { note ->
                    Text(
                        text = note,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.background)
                            .padding(all = 6.dp)
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.background)
                        .padding(all = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.Start)
                ) {
                    repeat(2) { index ->
                        val action = when (index) {
                            0 -> true
                            else -> false
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(32.dp)
                                .clip(RoundedCornerShape(percent = 16))
                                .background(MaterialTheme.colorScheme.surfaceContainerLow)
                                .clickable {
                                    onRequestActionClick(followRequestNotification.id, followRequestNotification.user.id, action)
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            TextWithIcon(
                                text = when (action) {
                                    true -> stringResource(R.string.common_accept)
                                    false -> stringResource(R.string.common_decline)
                                },
                                iconResources = listOf(
                                    when (action) {
                                        true -> IconResource.Vector(Icons.Default.Check)
                                        false -> IconResource.Vector(Icons.Default.Clear)
                                    }
                                ),
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    textAlign = TextAlign.Center
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}