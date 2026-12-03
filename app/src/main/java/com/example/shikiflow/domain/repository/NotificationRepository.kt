package com.example.shikiflow.domain.repository

import com.example.shikiflow.domain.model.notification.Notification
import com.example.shikiflow.presentation.screen.more.notifications.NotificationTypeGroup
import com.example.shikiflow.utils.result.DataResult
import com.example.shikiflow.utils.result.PagedResult
import kotlinx.coroutines.flow.Flow

interface NotificationRepository {
    suspend fun getUnreadNotificationsCount(): DataResult<Int>

    suspend fun getNotifications(
        page: Int,
        perPage: Int = 24,
        typeGroup: NotificationTypeGroup,
        resetCount: Boolean
    ): Result<List<Notification>>

    fun getPagedNotifications(
        typeGroup: NotificationTypeGroup,
        page: Int,
        limit: Int = 24,
        resetCount: Boolean
    ): Flow<PagedResult<Notification>>
}