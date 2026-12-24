package com.example.shikiflow.presentation.common.mappers

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import com.example.shikiflow.R
import com.example.shikiflow.domain.model.user.BaseUser
import com.example.shikiflow.domain.model.user.CurrentUser
import com.example.shikiflow.domain.model.user.UserFollow
import com.example.shikiflow.domain.model.user.UserPrivacy
import com.example.shikiflow.domain.model.user.UserRequest
import com.example.shikiflow.domain.model.user.UserShort
import com.example.shikiflow.presentation.common.IconResource

object UserMapper {
    fun BaseUser.toUserShort(): UserShort {
        return when (this) {
            is CurrentUser -> UserShort(
                id = id,
                nickname = nickname,
                avatarUrl = avatarUrl,
                profileBannerUrl = profileBannerUrl
            )
            is UserRequest -> UserShort(
                id = id,
                nickname = nickname,
                avatarUrl = avatarUrl,
                profileBannerUrl = profileBannerUrl
            )
            is UserShort -> this
        }
    }

    fun UserFollow.displayValue(): Int {
        return when {
            isFollowing -> R.string.profile_unfollow
            privacy == UserPrivacy.FOLLOWER_REQUESTS && isFollowRequested == false -> R.string.profile_request_follow
            isFollowRequested == true -> R.string.profile_follow_requested
            else -> R.string.profile_follow
        }
    }

    fun UserFollow.iconResource(): IconResource {
        return when {
            isFollowRequested == true -> IconResource.Drawable(R.drawable.ic_clock)
            else -> IconResource.Vector(Icons.Default.Add)
        }
    }
}