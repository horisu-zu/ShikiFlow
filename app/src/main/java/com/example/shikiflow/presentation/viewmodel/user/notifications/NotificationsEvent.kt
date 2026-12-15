package com.example.shikiflow.presentation.viewmodel.user.notifications

import com.example.shikiflow.presentation.screen.more.notifications.NotificationTypeGroup

interface NotificationsEvent {
    fun retry()
    fun refresh()
    fun loadMore()
    fun replyToFollowRequest(notificationId: Int, userId: Int, action: Boolean)
    fun setNotificationTypeGroup(typeGroup: NotificationTypeGroup)
    fun resetUnreadCount()
}