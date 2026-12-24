package com.example.shikiflow.data.mapper.anilist

import com.apollographql.apollo.api.Optional
import com.example.graphql.anilist.UserStatsCategoriesQuery
import com.example.graphql.anilist.type.ActivityType as ALActivityType
import com.example.graphql.anilist.fragment.ALActivityReply
import com.example.graphql.anilist.fragment.ALCurrentUser
import com.example.graphql.anilist.fragment.ALFavoriteCharacterShort
import com.example.graphql.anilist.fragment.ALFavoriteMediaShort
import com.example.graphql.anilist.fragment.ALFavoriteStaffShort
import com.example.graphql.anilist.fragment.ALListActivity
import com.example.graphql.anilist.fragment.ALMediaFollowingUser
import com.example.graphql.anilist.fragment.ALMessageActivity
import com.example.graphql.anilist.fragment.ALNotificationActivity
import com.example.graphql.anilist.fragment.ALNotificationOption
import com.example.graphql.anilist.fragment.ALStudioShort
import com.example.graphql.anilist.fragment.ALTextActivity
import com.example.graphql.anilist.fragment.ALUserActivity
import com.example.graphql.anilist.fragment.ALUserGenres
import com.example.graphql.anilist.fragment.ALUserListStats
import com.example.graphql.anilist.fragment.ALUserRequest
import com.example.graphql.anilist.fragment.ALUserSettings
import com.example.graphql.anilist.fragment.ALUserShort
import com.example.graphql.anilist.fragment.ALUserStaff
import com.example.graphql.anilist.fragment.ALUserStudios
import com.example.graphql.anilist.fragment.ALUserTags
import com.example.graphql.anilist.fragment.ALUserVoiceActors
import com.example.graphql.anilist.type.MediaListStatus
import com.example.graphql.anilist.type.NotificationOptionInput
import com.example.graphql.anilist.type.UserPrivacy as ALUserPrivacy
import com.example.shikiflow.data.mapper.anilist.AnilistNotificationsMapper.toAnilistType
import com.example.shikiflow.data.mapper.anilist.AnilistNotificationsMapper.toDomainType
import com.example.shikiflow.data.mapper.anilist.AnilistStaffMapper.toDomain
import com.example.shikiflow.data.mapper.common.CountryOfOriginMapper.toCountryOfOrigin
import com.example.shikiflow.data.mapper.common.DateMapper.minutesToDays
import com.example.shikiflow.data.mapper.common.GenreMapper
import com.example.shikiflow.data.mapper.common.MediaFormatMapper.toDomain
import com.example.shikiflow.data.mapper.common.MediaTitleMapper.toDomainTitle
import com.example.shikiflow.data.mapper.common.MediaTypeMapper.toDomain
import com.example.shikiflow.data.mapper.common.RateStatusMapper.toDomain
import com.example.shikiflow.data.mapper.common.ScoreFormatMapper.toDomainFormat
import com.example.shikiflow.data.mapper.common.StudioMapper.toStudioShort
import com.example.shikiflow.data.mapper.common.TagMapper
import com.example.shikiflow.data.mapper.common.TitleTypeMapper.toDomainType
import com.example.shikiflow.domain.model.common.ScoreFormat
import com.example.shikiflow.domain.model.media_details.CountryOfOrigin
import com.example.shikiflow.domain.model.media_details.Genre
import com.example.shikiflow.domain.model.media_details.MediaTagEnum
import com.example.shikiflow.domain.model.media_details.PreferredTitleType
import com.example.shikiflow.domain.model.notification.NotificationType
import com.example.shikiflow.domain.model.track.MediaFormat
import com.example.shikiflow.domain.model.track.UserRateStatus
import com.example.shikiflow.domain.model.tracks.MediaType
import com.example.shikiflow.domain.model.user.CurrentUser
import com.example.shikiflow.domain.model.user.FavoriteCategory
import com.example.shikiflow.domain.model.user.stats.TypeStat
import com.example.shikiflow.domain.model.user.stats.OverviewStatType
import com.example.shikiflow.domain.model.user.stats.OverviewStats
import com.example.shikiflow.domain.model.user.stats.ShortOverviewStat
import com.example.shikiflow.domain.model.user.stats.StaffStat
import com.example.shikiflow.domain.model.user.stats.Stat
import com.example.shikiflow.domain.model.user.activity.ListActivity
import com.example.shikiflow.domain.model.user.activity.MessageActivity
import com.example.shikiflow.domain.model.user.activity.TextActivity
import com.example.shikiflow.domain.model.user.UserFavorite
import com.example.shikiflow.domain.model.user.UserPrivacy
import com.example.shikiflow.domain.model.user.UserRequest
import com.example.shikiflow.domain.model.user.UserSettings
import com.example.shikiflow.domain.model.user.UserShort
import com.example.shikiflow.domain.model.user.UserStatsCategories
import com.example.shikiflow.domain.model.user.activity.ActivityReply
import com.example.shikiflow.domain.model.user.activity.ActivityType
import com.example.shikiflow.domain.model.user.activity.ListNotificationActivity
import com.example.shikiflow.domain.model.user.activity.NotificationActivity
import com.example.shikiflow.domain.model.user.activity.TextNotificationActivity
import com.example.shikiflow.domain.model.user.activity.UserActivity
import com.example.shikiflow.domain.model.user.social.SocialCategory
import com.example.shikiflow.domain.model.user.stats.StudioStat
import kotlin.time.Instant

object AnilistUserMapper {
    fun ALCurrentUser.toDomainUser(): CurrentUser {
        return CurrentUser(
            id = id,
            nickname = name,
            avatarUrl = avatar?.large ?: "",
            profileBannerUrl = bannerImage,
            scoreFormat = mediaListOptions?.scoreFormat?.toDomainFormat() ?: ScoreFormat.POINT_10,
            customLists = buildMap {
                mediaListOptions?.animeList?.customLists?.mapNotNull { it }?.let { animeLists ->
                    put(MediaType.ANIME, animeLists)
                }
                mediaListOptions?.mangaList?.customLists?.mapNotNull { it }?.let { mangaLists ->
                    put(MediaType.MANGA, mangaLists)
                }
            },
            notificationPreferences = options?.notificationOptions
                ?.mapNotNull { it?.aLNotificationOption }
                ?.toDomainOptions() ?: emptyMap(),
            unreadNotificationsCount = unreadNotificationCount
        )
    }

    fun ALUserShort.toDomainUser(): UserShort {
        return UserShort(
            id = id,
            nickname = name,
            avatarUrl = avatar?.large ?: "",
            profileBannerUrl = bannerImage
        )
    }

    fun ALUserRequest.toUserRequest(): UserRequest {
        return UserRequest(
            id = id,
            nickname = name,
            avatarUrl = avatar?.large ?: "",
            profileBannerUrl = bannerImage,
            requestNote = followRequestNote
        )
    }

    fun ALUserPrivacy.toDomainPrivacy(): UserPrivacy {
        return when (this) {
            ALUserPrivacy.SEMI_PUBLIC -> UserPrivacy.SEMI_PUBLIC
            ALUserPrivacy.PRIVATE -> UserPrivacy.PRIVATE
            ALUserPrivacy.FOLLOWER_REQUESTS -> UserPrivacy.FOLLOWER_REQUESTS
            else -> UserPrivacy.PUBLIC
        }
    }

    fun ALMediaFollowingUser.toDomain(): UserShort {
        return UserShort(
            id = id,
            nickname = name,
            avatarUrl = avatar?.large ?: "",
            profileBannerUrl = bannerImage
        )
    }

    fun ALUserActivity.toDomainActivity(): UserActivity? {
        return onListActivity?.aLListActivity?.toDomain()
            ?: onTextActivity?.aLTextActivity?.toDomain()
            ?: onMessageActivity?.aLMessageActivity?.toDomain()
    }

    fun ALNotificationActivity.toNotificationActivity(): NotificationActivity? {
        return onListActivity?.let { listActivity ->
            ListNotificationActivity(
                id = listActivity.id,
                mediaType = listActivity.media?.type?.toDomain() ?: when (listActivity.type) {
                    ALActivityType.ANIME_LIST -> MediaType.ANIME
                    ALActivityType.MANGA_LIST -> MediaType.MANGA
                    else -> null
                } ?: MediaType.ANIME,
                title = listActivity.media?.title?.userPreferred,
                coverImageUrl = listActivity.media?.coverImage?.large,
                status = listActivity.status.toUserRateStatus(),
                progress = listActivity.progress?.toProgress() ?: emptyList()
            )
        } ?: onTextActivity?.let { textActivity ->
            TextNotificationActivity(
                id = textActivity.id,
                type = ActivityType.TEXT,
                text = textActivity.text.orEmpty()
            )
        } ?: onMessageActivity?.let { messageActivity ->
            TextNotificationActivity(
                id = messageActivity.id,
                type = ActivityType.MESSAGE,
                text = messageActivity.message.orEmpty(),
                recipient = messageActivity.recipient?.aLUserShort?.toDomainUser()
            )
        }
    }

    fun ALListActivity.toDomain(): ListActivity {
        return ListActivity(
            id = id,
            userId = userId ?: 0,
            mediaId = media?.id ?: 0,
            mediaType = media?.type?.toDomain() ?: MediaType.ANIME,
            title = media?.title?.mediaTitle.toDomainTitle(),
            coverImage = media?.coverImage?.extraLarge.orEmpty(),
            status = status.toUserRateStatus(),
            progress = progress?.toProgress() ?: emptyList(),
            createdAt = Instant.fromEpochSeconds(createdAt.toLong()),
            likeCount = likeCount,
            replyCount = replyCount,
            isLiked = isLiked
        )
    }

    private fun String?.toUserRateStatus(): UserRateStatus {
        return when(this) {
            "plans to watch", "plans to read" -> UserRateStatus.PLANNED
            "watched episode", "read chapter" -> UserRateStatus.WATCHING
            "completed" -> UserRateStatus.COMPLETED
            "rewatched episode", "reread chapter" -> UserRateStatus.REWATCHING
            "paused watching", "paused reading" -> UserRateStatus.PAUSED
            "dropped" -> UserRateStatus.DROPPED
            else -> UserRateStatus.UNKNOWN
        }
    }

    private fun String.toProgress(): List<Int> {
        return split("-")
            .mapNotNull { number ->
                number.trim().toIntOrNull()
            }
    }

    fun ALTextActivity.toDomain(): TextActivity {
        return TextActivity(
            id = id,
            text = text ?: "",
            markdownText = markdownText ?: "",
            user = user?.aLUserShort?.toDomainUser(),
            createdAt = Instant.fromEpochSeconds(createdAt.toLong()),
            likeCount = likeCount,
            replyCount = replyCount,
            isLiked = isLiked
        )
    }

    fun ALMessageActivity.toDomain(): MessageActivity {
        return MessageActivity(
            id = id,
            text = message ?: "",
            markdownText = markdownText ?: "",
            messenger = messenger?.aLUserShort?.toDomainUser(),
            recipient = recipient?.aLUserShort?.toDomainUser(),
            createdAt = Instant.fromEpochSeconds(createdAt.toLong()),
            likeCount = likeCount,
            replyCount = replyCount,
            isLiked = isLiked
        )
    }

    fun ALActivityReply.toDomainReply(): ActivityReply? {
        return user?.aLUserShort?.let { alUser ->
            ActivityReply(
                id = id,
                body = text ?: "",
                markdownBody = markdownText ?: "",
                createdAt = Instant.fromEpochSeconds(createdAt.toLong()),
                sender = alUser.toDomainUser(),
                likeCount = likeCount,
                isLiked = isLiked ?: false
            )
        }
    }

    fun ALFavoriteMediaShort.toUserFavorite(favoriteCategory: FavoriteCategory) = UserFavorite(
        id = id,
        name = title?.mediaTitle.toDomainTitle(),
        imageUrl = coverImage?.extraLarge ?: "",
        favoriteCategory = favoriteCategory
    )

    fun ALFavoriteCharacterShort.toUserFavorite() = UserFavorite(
        id = id,
        name = (name?.full ?: "").toDomainTitle(english = name?.full, russian = null, native = name?.native),
        imageUrl = image?.large ?: "",
        favoriteCategory = FavoriteCategory.CHARACTER
    )

    fun ALFavoriteStaffShort.toUserFavorite() = UserFavorite(
        id = id,
        name = (name?.full ?: "").toDomainTitle(english = name?.full, russian = null, native = name?.native),
        imageUrl = image?.large ?: "",
        favoriteCategory = FavoriteCategory.STAFF
    )

    fun ALStudioShort.toUserFavorite() = UserFavorite(
        id = id,
        name = name.toDomainTitle(english = name, russian = null, native = null),
        imageUrl = null,
        favoriteCategory = FavoriteCategory.STUDIO
    )

    fun UserStatsCategoriesQuery.Data.toDomain(): UserStatsCategories {
        val mediaTypes = buildList {
            User?.statistics?.anime?.count?.let { userCount ->
                if(userCount > 0) {
                    add(MediaType.ANIME)
                }
            }
            User?.statistics?.manga?.count?.let { userCount ->
                if(userCount > 0) {
                    add(MediaType.MANGA)
                }
            }
        }

        val favoriteCategories = mapOf(
            FavoriteCategory.ANIME to (User?.favourites?.anime?.pageInfo?.aLPageInfoShort?.total ?: 0),
            FavoriteCategory.MANGA to (User?.favourites?.manga?.pageInfo?.aLPageInfoShort?.total ?: 0),
            FavoriteCategory.CHARACTER to (User?.favourites?.characters?.pageInfo?.aLPageInfoShort?.total ?: 0),
            FavoriteCategory.STAFF to (User?.favourites?.staff?.pageInfo?.aLPageInfoShort?.total ?: 0),
            FavoriteCategory.STUDIO to (User?.favourites?.studios?.pageInfo?.aLPageInfoShort?.total ?: 0)
        )
            .filter { it.value > 0 }
            .keys
            .toList()

        val socialCategories = mapOf(
            SocialCategory.FOLLOWINGS to (followingsPage?.following?.size ?: 0),
            SocialCategory.FOLLOWERS to (followersPage?.followers?.size ?: 0),
            SocialCategory.MUTUAL_FOLLOWERS to (mutualFollowersPage?.mutualFollowers?.size ?: 0),
            SocialCategory.FOLLOW_REQUESTS to (followRequestsPage?.followRequests?.size ?: 0),
            SocialCategory.THREADS to (threadsPage?.threads?.size ?: 0),
            SocialCategory.THREAD_COMMENTS to (commentsPage?.threadComments?.size ?: 0),
            SocialCategory.MESSAGES to (messagesPage?.messages?.size ?: 0)
        )
            .filter { it.value > 0 }
            .keys
            .toList()

        return UserStatsCategories(
            scoreMediaTypes = mediaTypes,
            favoriteCategories = favoriteCategories,
            socialCategories = socialCategories
        )
    }

    fun ALUserListStats.toOverviewStats(mediaType: MediaType): OverviewStats {
        return OverviewStats(
            shortStats = toShortStats(mediaType),
            scoreStatsTitles = toScoreStatsTitles(),
            scoreStatsTime = toScoreStatsTime(mediaType),
            statusesStats = toStatusesStats(),
            lengthStatsTitles = toLengthStatsTitles(),
            lengthStatsTime = toLengthStatsTime(mediaType),
            lengthStatsScore = toLengthStatsScore(),
            formatStats = toFormatStats(),
            countryStats = toCountryStats(),
            releaseYearStatsTitles = toReleaseYearStatsCount(),
            releaseYearStatsTime = toReleaseYearStatsTime(mediaType),
            releaseYearStatsScore = toReleaseYearStatsScore(),
            startYearStatsTitles = toStartYearStatsCount(),
            startYearStatsTime = toStartYearStatsTime(mediaType),
            startYearStatsScore = toStartYearStatsScore()
        )
    }

    fun ALUserListStats.toShortStats(mediaType: MediaType): List<ShortOverviewStat> {
        val plannedStatus = statuses?.find { it?.status == MediaListStatus.PLANNING }

        return listOf(
            ShortOverviewStat(count.toString(), statType = OverviewStatType.TITLE),
            ShortOverviewStat(
                count = when(mediaType) {
                    MediaType.ANIME -> episodesWatched.toString()
                    MediaType.MANGA -> chaptersRead.toString()
                },
                statType = OverviewStatType.EPISODE
            ),
            ShortOverviewStat(
                count = when(mediaType) {
                    MediaType.ANIME -> "%.2f".format(minutesWatched.minutesToDays())
                    MediaType.MANGA -> volumesRead.toString()
                },
                statType = OverviewStatType.TIME
            ),
            ShortOverviewStat(
                count = when(mediaType) {
                    MediaType.ANIME -> {
                        if(plannedStatus?.minutesWatched != null) {
                            "%.2f".format(plannedStatus.minutesWatched.minutesToDays())
                        } else {
                            0f.toString()
                        }
                    }
                    MediaType.MANGA -> {
                        (plannedStatus?.chaptersRead ?: 0f).toString()
                    }
                },
                statType = OverviewStatType.PLANNED
            ),
            ShortOverviewStat(
                count = meanScore.toString(),
                statType = OverviewStatType.MEAN_SCORE
            ),
            ShortOverviewStat(
                count = standardDeviation.toString(),
                statType = OverviewStatType.STANDARD_DEVIATION
            )
        )
    }

    fun ALUserListStats.toScoreStatsTitles(): List<Stat<Int>> {
        return scores?.mapNotNull { score ->
            Stat(
                type = score?.score ?: 0,
                value = score?.count?.toFloat() ?: 0f
            )
        }?.sortedBy { it.type } ?: emptyList()
    }

    fun ALUserListStats.toScoreStatsTime(mediaType: MediaType): List<Stat<Int>> {
        return scores?.mapNotNull { score ->
            Stat(
                type = score?.score ?: 0,
                value = when(mediaType) {
                    MediaType.ANIME -> score?.minutesWatched?.div(60)
                    MediaType.MANGA -> score?.chaptersRead
                }?.toFloat() ?: 0f
            )
        }?.sortedBy { it.type } ?: emptyList()
    }

    fun ALUserListStats.toStatusesStats(): List<Stat<UserRateStatus>> {
        return statuses?.mapNotNull { status ->
            Stat(
                type = status?.status?.toDomain() ?: UserRateStatus.UNKNOWN,
                value = status?.count?.toFloat() ?: 0f
            )
        }?.sortedBy { UserRateStatus.entries.indexOf(it.type) } ?: emptyList()
    }

    fun ALUserListStats.toLengthStatsTitles(): List<Stat<String>> {
        return lengths?.mapNotNull { length ->
            Stat(
                type = length?.length ?: "",
                value = length?.count?.toFloat() ?: 0f
            )
        }?.sortedBy { length ->
            length.type.trimEnd('+').split("-").first().toIntOrNull() ?: 0
        } ?: emptyList()
    }

    fun ALUserListStats.toLengthStatsTime(mediaType: MediaType): List<Stat<String>> {
        return lengths?.mapNotNull { length ->
            Stat(
                type = length?.length ?: "",
                value = when(mediaType) {
                    MediaType.ANIME -> length?.minutesWatched?.div(60)
                    MediaType.MANGA -> length?.chaptersRead
                }?.toFloat() ?: 0f
            )
        }?.sortedBy { length ->
            length.type.trimEnd('+').split("-").first().toIntOrNull() ?: 0
        } ?: emptyList()
    }

    fun ALUserListStats.toLengthStatsScore(): List<Stat<String>> {
        return lengths?.mapNotNull { length ->
            Stat(
                type = length?.length ?: "",
                value = length?.meanScore?.toFloat() ?: 0f
            )
        }?.sortedBy { length ->
            length.type.trimEnd('+').split("-").first().toIntOrNull() ?: 0
        } ?: emptyList()
    }

    fun ALUserListStats.toFormatStats(): List<Stat<MediaFormat>> {
        return formats?.mapNotNull { format ->
            Stat(
                type = format?.format?.toDomain() ?: MediaFormat.UNKNOWN,
                value = format?.count?.toFloat() ?: 0f
            )
        }?.sortedBy { format ->
            format.type.ordinal
        } ?: emptyList()
    }

    fun ALUserListStats.toCountryStats(): List<Stat<CountryOfOrigin>> {
        return countries?.mapNotNull { country ->
            Stat(
                type = country?.country?.toCountryOfOrigin() ?: CountryOfOrigin.JAPAN,
                value = country?.count?.toFloat() ?: 0f
            )
        }?.sortedBy { format ->
            format.type.ordinal
        } ?: emptyList()
    }

    fun ALUserListStats.toReleaseYearStatsCount(): List<Stat<Int>> {
        return releaseYears?.mapNotNull { releaseYear ->
            Stat(
                type = releaseYear?.releaseYear ?: 0,
                value = releaseYear?.count?.toFloat() ?: 0f
            )
        }?.sortedBy { stat ->
            stat.type
        } ?: emptyList()
    }

    fun ALUserListStats.toReleaseYearStatsTime(mediaType: MediaType): List<Stat<Int>> {
        return releaseYears?.mapNotNull { releaseYear ->
            Stat(
                type = releaseYear?.releaseYear ?: 0,
                value = when(mediaType) {
                    MediaType.ANIME -> releaseYear?.minutesWatched?.div(60)
                    MediaType.MANGA -> releaseYear?.chaptersRead
                }?.toFloat() ?: 0f
            )
        }?.sortedBy { stat ->
            stat.type
        } ?: emptyList()
    }

    fun ALUserListStats.toReleaseYearStatsScore(): List<Stat<Int>> {
        return releaseYears?.mapNotNull { releaseYear ->
            Stat(
                type = releaseYear?.releaseYear ?: 0,
                value = releaseYear?.meanScore?.toFloat() ?: 0f
            )
        }?.sortedBy { stat ->
            stat.type
        } ?: emptyList()
    }

    fun ALUserListStats.toStartYearStatsCount(): List<Stat<Int>> {
        return startYears?.mapNotNull { startYear ->
            Stat(
                type = startYear?.startYear ?: 0,
                value = startYear?.count?.toFloat() ?: 0f
            )
        }?.sortedBy { stat ->
            stat.type
        } ?: emptyList()
    }

    fun ALUserListStats.toStartYearStatsTime(mediaType: MediaType): List<Stat<Int>> {
        return startYears?.mapNotNull { startYear ->
            Stat(
                type = startYear?.startYear ?: 0,
                value = when(mediaType) {
                    MediaType.ANIME -> startYear?.minutesWatched?.div(60)
                    MediaType.MANGA -> startYear?.chaptersRead
                }?.toFloat() ?: 0f
            )
        }?.sortedBy { stat ->
            stat.type
        } ?: emptyList()
    }

    fun ALUserListStats.toStartYearStatsScore(): List<Stat<Int>> {
        return startYears?.mapNotNull { startYear ->
            Stat(
                type = startYear?.startYear ?: 0,
                value = startYear?.meanScore?.toFloat() ?: 0f
            )
        }?.sortedBy { stat ->
            stat.type
        } ?: emptyList()
    }

    fun ALUserGenres.toGenreStats(): List<TypeStat<Genre>> {
        return genres?.mapNotNull { genreStat ->
            GenreMapper.fromString(genreStat?.genre ?: "")?.let { genre ->
                TypeStat(
                    type = genre,
                    count = genreStat?.count ?: 0,
                    meanScore = genreStat?.meanScore?.toFloat() ?: 0f,
                    timeWatched = genreStat?.minutesWatched?.minutesToDays() ?: 0f,
                    chaptersRead = genreStat?.chaptersRead ?: 0
                )
            }
        } ?: emptyList()
    }

    fun ALUserTags.toTagsStats(): List<TypeStat<MediaTagEnum>> {
        return tags?.mapNotNull { tagStat ->
            TagMapper.fromString(tagStat?.tag?.name ?: "")?.let { tag ->
                TypeStat(
                    type = tag,
                    count = tagStat?.count ?: 0,
                    meanScore = tagStat?.meanScore?.toFloat() ?: 0f,
                    timeWatched = tagStat?.minutesWatched?.minutesToDays() ?: 0f,
                    chaptersRead = tagStat?.chaptersRead ?: 0
                )
            }
        } ?: emptyList()
    }

    fun ALUserStaff.toStaffStats(): List<StaffStat> {
        return staff?.mapNotNull { staffStat ->
            staffStat?.staff?.aLStaffShort?.let { staffShort ->
                StaffStat(
                    staffShort = staffShort.toDomain(),
                    count = staffStat.count,
                    meanScore = staffStat.meanScore.toFloat(),
                    timeWatched = staffStat.minutesWatched.minutesToDays(),
                    chaptersRead = staffStat.chaptersRead
                )
            }
        } ?: emptyList()
    }

    fun ALUserVoiceActors.toStaffStats(): List<StaffStat> {
        return voiceActors?.mapNotNull { vaStat ->
            vaStat?.voiceActor?.aLStaffShort?.let { staffShort ->
                StaffStat(
                    staffShort = staffShort.toDomain(),
                    count = vaStat.count,
                    meanScore = vaStat.meanScore.toFloat(),
                    timeWatched = vaStat.minutesWatched.minutesToDays(),
                    chaptersRead = vaStat.chaptersRead
                )
            }
        } ?: emptyList()
    }

    fun ALUserStudios.toStudiosStats(): List<StudioStat> {
        return studios?.mapNotNull { studioStat ->
            studioStat?.studio?.aLStudioShort?.let { studio ->
                StudioStat(
                    studioShort = studio.toStudioShort(),
                    count = studioStat.count,
                    meanScore = studioStat.meanScore.toFloat(),
                    timeWatched = studioStat.minutesWatched.minutesToDays(),
                    chaptersRead = 0
                )
            }
        } ?: emptyList()
    }

    fun ALUserSettings.toUserSettings(): UserSettings {
        return UserSettings(
            showAdultContent = false,
            preferredTitleType = options?.titleLanguage?.toDomainType() ?: PreferredTitleType.ROMAJI,
            scoreFormat = mediaListOptions?.scoreFormat?.toDomainFormat() ?: ScoreFormat.POINT_10,
            notificationPreferences = options?.notificationOptions
                ?.mapNotNull { it?.aLNotificationOption }
                ?.toDomainOptions() ?: emptyMap()
        )
    }

    fun Map<NotificationType, Boolean>.toAnilistPreferences(): List<NotificationOptionInput> =
        map { (type, enabled) ->
            NotificationOptionInput(
                type = Optional.present(type.toAnilistType()),
                enabled = Optional.present(enabled)
            )
        }

    private fun List<ALNotificationOption>.toDomainOptions(): Map<NotificationType, Boolean> =
        mapNotNull { option ->
            val type = option.type ?: return@mapNotNull null
            val enabled = option.enabled ?: return@mapNotNull null

            type.toDomainType() to enabled
        }.toMap()
}