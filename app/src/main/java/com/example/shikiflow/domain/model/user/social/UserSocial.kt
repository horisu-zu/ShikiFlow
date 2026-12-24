package com.example.shikiflow.domain.model.user.social

import com.example.shikiflow.domain.model.comment.Comment
import com.example.shikiflow.domain.model.thread.ThreadShort
import com.example.shikiflow.domain.model.user.UserRequest
import com.example.shikiflow.domain.model.user.UserShort
import com.example.shikiflow.domain.model.user.activity.MessageActivity

sealed interface UserSocial

data class Follower(
    val data: UserShort
): UserSocial

data class FollowRequest(
    val userRequest: UserRequest
): UserSocial

data class Thread(
    val data: ThreadShort
): UserSocial

data class ThreadComment(
    val thread: ThreadShort,
    val comment: Comment
): UserSocial

data class Message(
    val message: MessageActivity
): UserSocial