package com.example.shikiflow.presentation.viewmodel.user.profile

import androidx.lifecycle.viewModelScope
import com.example.shikiflow.domain.model.user.BaseUser
import com.example.shikiflow.domain.repository.SettingsRepository
import com.example.shikiflow.domain.repository.UserRepository
import com.example.shikiflow.presentation.UiStateViewModel
import com.example.shikiflow.utils.result.DataResult
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val userRepository: UserRepository,
    settingsRepository: SettingsRepository
) : UiStateViewModel<ProfileUiState>() {

    override val initialState: ProfileUiState = ProfileUiState()

    init {
        mutableUiState
            .filter { state ->
                state.user != null
            }
            .distinctUntilChanged { old, new ->
                old.user?.id == new.user?.id && !new.isRefreshingStats
            }
            .flatMapLatest { state ->
                userRepository.getUserStatsCategories(
                    userId = state.user!!.id,
                    isRefresh = state.isRefreshingStats
                )
            }
            .onEach { result ->
                mutableUiState.update { state ->
                    when(result) {
                        DataResult.Loading -> {
                            state.copy(
                                isLoading = true,
                                isRefreshingStats = false,
                                errorMessage = null
                            )
                        }
                        is DataResult.Success -> {
                            state.copy(
                                userStatsCategories = result.data,
                                isLoading = false
                            )
                        }
                        is DataResult.Error -> {
                            state.copy(
                                errorMessage = result.message,
                                isLoading = false
                            )
                        }
                    }
                }
            }.launchIn(viewModelScope)

        mutableUiState
            .filter { state ->
                state.currentUser != null && state.authType != null &&
                state.user?.id == state.currentUser.id
            }
            .distinctUntilChanged { old, new ->
                old.user?.id == new.user?.id && !new.isRefreshingProfile
            }
            .flatMapLatest { state ->
                userRepository.fetchCurrentUser(state.authType!!)
            }
            .onEach { result ->
                mutableUiState.update { state ->
                    when (result) {
                        is DataResult.Loading -> {
                            state.copy(isRefreshingProfile = false)
                        }
                        is DataResult.Success -> {
                            settingsRepository.saveUserData(result.data, state.authType!!)

                            state
                        }
                        else -> state
                    }
                }
            }.launchIn(viewModelScope)

        mutableUiState
            .filter { state ->
                state.user != null && state.userFollow?.isFollowing == null && state.user != state.currentUser
            }
            .distinctUntilChangedBy { state -> state.user?.id }
            .onEach { state ->
                userRepository.getFollow(state.user?.id!!).let { result ->
                    if (result is DataResult.Success) {
                        mutableUiState.update { state ->
                            state.copy(
                                userFollow = result.data
                            )
                        }
                    }
                }
            }.launchIn(viewModelScope)

        settingsRepository.userFlow
            .filterNotNull()
            .distinctUntilChanged()
            .onEach { user ->
                mutableUiState.update { state ->
                    state.copy(
                        currentUser = user
                    )
                }
            }.launchIn(viewModelScope)

        settingsRepository.authTypeFlow
            .filterNotNull()
            .distinctUntilChanged()
            .onEach { authType ->
                mutableUiState.update { state ->
                    state.copy(
                        authType = authType,
                        selectedTabIndex = 0
                    )
                }
            }.launchIn(viewModelScope)
    }

    fun setUser(user: BaseUser) {
        mutableUiState.update { state ->
            state.copy(user = user)
        }
    }

    fun setTab(tabIndex: Int) {
        mutableUiState.update { state ->
            state.copy(selectedTabIndex = tabIndex)
        }
    }

    fun onRefresh() {
        mutableUiState.update { state ->
            state.copy(
                isRefreshingProfile = true,
                isRefreshingStats = true
            )
        }
    }

    fun toggleFollow(
        userId: Int,
        note: String?,
        isFollowing: Boolean,
        isFollowRequested: Boolean
    ) {
        viewModelScope.launch {
            userRepository.toggleFollow(
                userId = userId,
                note = note,
                isFollowing = isFollowing,
                isFollowRequested = isFollowRequested
            ).let { result ->
                if(result is DataResult.Success) {
                    mutableUiState.update { state ->
                        state.copy(
                            userFollow = state.userFollow?.copy(
                                isFollowing = result.data.isFollowing,
                                isFollowRequested = result.data.isFollowRequested
                            )
                        )
                    }
                }
            }
        }
    }
}