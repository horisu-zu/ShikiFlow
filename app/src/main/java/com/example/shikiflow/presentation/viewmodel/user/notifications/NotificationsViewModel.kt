package com.example.shikiflow.presentation.viewmodel.user.notifications

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.shikiflow.domain.model.notification.FollowingRequestNotification
import com.example.shikiflow.domain.model.notification.NotificationType
import com.example.shikiflow.domain.repository.NotificationRepository
import com.example.shikiflow.domain.repository.SettingsRepository
import com.example.shikiflow.domain.repository.UserRepository
import com.example.shikiflow.presentation.screen.more.notifications.NotificationTypeGroup
import com.example.shikiflow.utils.result.DataResult
import com.example.shikiflow.utils.result.PagedResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.mapNotNull
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.time.Duration.Companion.milliseconds

private data class NotificationRequest(
    val typeGroup: NotificationTypeGroup,
    val page: Int,
    val hasNextPage: Boolean,
    val isRefreshing: Boolean
)

@OptIn(ExperimentalCoroutinesApi::class, FlowPreview::class)
@HiltViewModel
class NotificationsViewModel @Inject constructor(
    private val notificationRepository: NotificationRepository,
    private val userRepository: UserRepository,
    private val settingsRepository: SettingsRepository
): ViewModel(), NotificationsEvent {

    private val _uiState = MutableStateFlow(NotificationsUiState())
    val uiState = _uiState.asStateFlow()

    init {
        settingsRepository.userFlow
            .mapNotNull { it?.id }
            .distinctUntilChanged()
            .onEach { userid ->
                _uiState.update { state ->
                    state.copy(
                        currentUserId = userid
                    )
                }
            }.launchIn(viewModelScope)

        _uiState
            .mapNotNull { state ->
                val section = state.notificationGroups[state.currentGroup] ?: return@mapNotNull null

                NotificationRequest(
                    typeGroup = state.currentGroup,
                    page = section.page,
                    hasNextPage = section.hasNextPage,
                    isRefreshing = section.isRefreshing
                )
            }
            .filter { state -> state.hasNextPage }
            .distinctUntilChanged { old, new ->
                old.typeGroup == new.typeGroup && old.page == new.page && !new.isRefreshing
            }
            .debounce(100.milliseconds)
            .flatMapLatest { state ->
                notificationRepository.getPagedNotifications(
                    typeGroup = state.typeGroup,
                    page = state.page,
                    resetCount = state.typeGroup == NotificationTypeGroup.ALL
                ).map { result -> state.typeGroup to result }
            }
            .onEach { (typeGroup, result) ->
                updateSection(typeGroup) { section ->
                    when (result) {
                        is PagedResult.Loading -> {
                            section.copy(
                                isLoading = true,
                                errorMessage = null,
                                isRefreshing = false,
                                hasNextPage = false
                            )
                        }
                        is PagedResult.Success -> {
                            section.entries.addAll(result.list)

                            section.copy(
                                isLoading = false,
                                hasNextPage = result.hasNextPage
                            )
                        }
                        is PagedResult.Error -> {
                            section.copy(
                                isLoading = false,
                                errorMessage = result.message,
                                isRefreshing = false,
                                hasNextPage = false
                            )
                        }
                    }
                }
            }.launchIn(viewModelScope)
    }

    override fun retry() {
        updateSection { sectionState ->
            sectionState.copy(
                isRefreshing = true,
                hasNextPage = true
            )
        }
    }

    override fun refresh() {
        updateSection { sectionState ->
            sectionState.entries.clear()

            sectionState.copy(
                page = 1,
                isRefreshing = true,
                hasNextPage = true
            )
        }
    }

    override fun loadMore() {
        updateSection { section ->
            section.setPage(section.page + 1)
        }
    }

    override fun answerFollowRequest(
        notificationId: Int,
        userId: Int,
        action: Boolean
    ) {
        viewModelScope.launch {
            userRepository.answerFollowRequest(userId, action).let { result ->
                if (result is DataResult.Success) {
                    listOf(NotificationTypeGroup.ALL, NotificationTypeGroup.FOLLOWS).forEach { typeGroup ->
                        updateSection(typeGroup) { section ->
                            val index = section.entries.indexOfFirst { it.id == notificationId }

                            if (index != -1) {
                                val notification = section.entries[index] as FollowingRequestNotification

                                section.entries[index] = notification.copy(isPending = false)
                            }

                            section
                        }
                    }
                }
            }
        }
    }

    override fun setNotificationTypeGroup(typeGroup: NotificationTypeGroup) {
        _uiState.update { state ->
            state.copy(
                currentGroup = typeGroup
            )
        }
    }

    override fun resetUnreadCount() {
        viewModelScope.launch {
            settingsRepository.saveUnreadCount(0)
        }
    }

    private fun updateSection(
        notificationGroup: NotificationTypeGroup? = null,
        transform: (NotificationGroupUiState) -> NotificationGroupUiState
    ) = _uiState.update { state ->
        val typeGroup = notificationGroup ?: state.currentGroup
        val section = state.notificationGroups[typeGroup] ?: return@update state

        state.copy(notificationGroups = state.notificationGroups + (typeGroup to transform(section)))
    }
}