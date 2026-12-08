package com.example.shikiflow.domain.model.user

data class UserFollow(
    val isFollowing: Boolean,
    val isFollowRequested: Boolean? = null,
    val isFollower: Boolean? = null,
    val privacy: UserPrivacy? = null
)

enum class UserPrivacy {
    PUBLIC,
    SEMI_PUBLIC,
    PRIVATE,
    FOLLOWER_REQUESTS
}
