package com.example.shikiflow.presentation.viewmodel.user.notifications

import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.snapshots.SnapshotStateList
import com.example.shikiflow.domain.model.notification.Notification
import com.example.shikiflow.presentation.PagedUiState
import com.example.shikiflow.presentation.screen.more.notifications.NotificationTypeGroup

data class NotificationsUiState(
    val currentUserId: Int? = null,
    val currentGroup: NotificationTypeGroup = NotificationTypeGroup.ALL,
    val notificationGroups: Map<NotificationTypeGroup, NotificationGroupUiState> =
        NotificationTypeGroup.entries.associateWith { NotificationGroupUiState() }
)

data class NotificationGroupUiState(
    val entries: SnapshotStateList<Notification> = mutableStateListOf(),
    override val page: Int = 1,
    override val hasNextPage: Boolean = true,
    override val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    override val errorMessage: String? = null
): PagedUiState() {
    override fun setError(value: String?) = copy(errorMessage = value)
    override fun setLoading(value: Boolean) = copy(isLoading = value)
    override fun setPage(value: Int) = copy(page = value)
    override fun setHasNextPage(value: Boolean) = copy(hasNextPage = value)
}
