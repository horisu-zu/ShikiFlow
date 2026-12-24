package com.example.shikiflow.domain.model.notification

import com.example.shikiflow.domain.model.tracks.MediaType
import com.example.shikiflow.domain.model.user.UserShort
import com.example.shikiflow.domain.model.user.activity.NotificationActivity
import kotlin.time.Instant

sealed interface Notification {
    val id: Int
    val createdAt: Instant
    val type: NotificationType
}

sealed interface MediaNotification : Notification {
    override val id: Int
    override val createdAt: Instant
    override val type: NotificationType
    val mediaId: Int
    val mediaTitle: String
    val coverImageUrl: String?
    val mediaType: MediaType
    val reason: String?
}

data class FollowingNotification(
    override val id: Int,
    override val createdAt: Instant,
    override val type: NotificationType,
    val user: UserShort
): Notification

data class BaseMediaNotification(
    override val id: Int,
    override val createdAt: Instant,
    override val type: NotificationType,
    override val mediaTitle: String,
    override val mediaId: Int,
    override val coverImageUrl: String?,
    override val mediaType: MediaType,
    override val reason: String?
): MediaNotification

data class MediaMergeNotification(
    override val id: Int,
    override val createdAt: Instant,
    override val type: NotificationType = NotificationType.MEDIA_MERGE,
    override val mediaTitle: String,
    override val mediaId: Int,
    override val coverImageUrl: String?,
    override val mediaType: MediaType,
    val mergedMediaTitles: List<String>,
    override val reason: String?
): MediaNotification

data class MediaDeletionNotification(
    override val id: Int,
    override val createdAt: Instant,
    override val type: NotificationType = NotificationType.MEDIA_DELETION,
    val deletedMediaTitle: String
): Notification

data class ActivityNotification(
    override val id: Int,
    override val createdAt: Instant,
    override val type: NotificationType,
    val user: UserShort?,
    val activity: NotificationActivity?
): Notification

data class ThreadNotification(
    override val id: Int,
    override val createdAt: Instant,
    override val type: NotificationType,
    val user: UserShort?,
    val threadId: Int,
    val threadTitle: String?
): Notification

data class ThreadCommentNotification(
    override val id: Int,
    override val createdAt: Instant,
    override val type: NotificationType,
    val user: UserShort?,
    val threadId: Int,
    val threadTitle: String?,
    val commentId: Int,
    val commentText: String
): Notification

data class SubmissionNotification(
    override val id: Int,
    override val createdAt: Instant,
    override val type: NotificationType,
    val imageUrl: String?,
    val text: String,
    val submissionStatus: SubmissionStatus,
    val notes: String?,
    val contentId: Int,
    val mediaType: MediaType? = null
): Notification

data class FollowingRequestNotification(
    override val id: Int,
    override val createdAt: Instant,
    override val type: NotificationType,
    val isPending: Boolean,
    val note: String?,
    val user: UserShort
): Notification