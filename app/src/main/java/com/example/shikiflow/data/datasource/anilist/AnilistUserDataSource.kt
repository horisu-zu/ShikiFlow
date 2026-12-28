package com.example.shikiflow.data.datasource.anilist

import androidx.paging.Pager
import androidx.paging.PagingConfig
import androidx.paging.PagingData
import com.apollographql.apollo.ApolloClient
import com.apollographql.apollo.api.Optional
import com.apollographql.cache.normalized.FetchPolicy
import com.apollographql.cache.normalized.fetchPolicy
import com.example.graphql.anilist.ApproveFollowRequestMutation
import com.example.graphql.anilist.CancelFollowRequestMutation
import com.example.graphql.anilist.CurrentUserQuery
import com.example.graphql.anilist.DeclineFollowRequestMutation
import com.example.graphql.anilist.DeleteCustomListMutation
import com.example.graphql.anilist.ShortUserRateQuery
import com.example.graphql.anilist.ToggleFavoriteMutation
import com.example.graphql.anilist.ToggleFollowMutation
import com.example.graphql.anilist.UpdateCustomListsMutation
import com.example.graphql.anilist.UpdateFavoritesOrderMutation
import com.example.graphql.anilist.UpdateUserMutation
import com.example.graphql.anilist.UserActivitiesQuery
import com.example.graphql.anilist.UserFavoriteAnimeQuery
import com.example.graphql.anilist.UserFavoriteCharactersQuery
import com.example.graphql.anilist.UserFavoriteMangaQuery
import com.example.graphql.anilist.UserFavoriteStaffQuery
import com.example.graphql.anilist.UserFavoriteStudiosQuery
import com.example.graphql.anilist.UserFollowQuery
import com.example.graphql.anilist.UserFollowRequestsQuery
import com.example.graphql.anilist.UserFollowersQuery
import com.example.graphql.anilist.UserFollowingsQuery
import com.example.graphql.anilist.UserGenresQuery
import com.example.graphql.anilist.UserMessagesQuery
import com.example.graphql.anilist.UserMutualFollowersQuery
import com.example.graphql.anilist.UserSearchQuery
import com.example.graphql.anilist.UserStaffQuery
import com.example.graphql.anilist.UserStatsCategoriesQuery
import com.example.graphql.anilist.UserStatsQuery
import com.example.graphql.anilist.UserStudiosQuery
import com.example.graphql.anilist.UserTagsQuery
import com.example.graphql.anilist.UserThreadCommentsQuery
import com.example.graphql.anilist.UserThreadsQuery
import com.example.graphql.anilist.UserVoiceActorsQuery
import com.example.shikiflow.data.datasource.UserDataSource
import com.example.shikiflow.data.local.source.GenericPagingSource
import com.example.shikiflow.data.mapper.anilist.AnilistRateMapper.toShortUserMediaRate
import com.example.shikiflow.data.mapper.anilist.AnilistThreadsMapper.toDomain
import com.example.shikiflow.data.mapper.anilist.AnilistThreadsMapper.toDomainThread
import com.example.shikiflow.data.mapper.anilist.AnilistUserMapper.toAnilistPreferences
import com.example.shikiflow.data.mapper.anilist.AnilistUserMapper.toDomain
import com.example.shikiflow.data.mapper.anilist.AnilistUserMapper.toDomainActivity
import com.example.shikiflow.data.mapper.anilist.AnilistUserMapper.toDomainPrivacy
import com.example.shikiflow.data.mapper.anilist.AnilistUserMapper.toDomainUser
import com.example.shikiflow.data.mapper.anilist.AnilistUserMapper.toGenreStats
import com.example.shikiflow.data.mapper.anilist.AnilistUserMapper.toOverviewStats
import com.example.shikiflow.data.mapper.anilist.AnilistUserMapper.toStaffStats
import com.example.shikiflow.data.mapper.anilist.AnilistUserMapper.toStudiosStats
import com.example.shikiflow.data.mapper.anilist.AnilistUserMapper.toTagsStats
import com.example.shikiflow.data.mapper.anilist.AnilistUserMapper.toUserFavorite
import com.example.shikiflow.data.mapper.anilist.AnilistUserMapper.toUserRequest
import com.example.shikiflow.data.mapper.anilist.AnilistUserMapper.toUserSettings
import com.example.shikiflow.data.mapper.common.MediaTypeMapper.toAnilistType
import com.example.shikiflow.data.mapper.common.ScoreFormatMapper.toAnilistFormat
import com.example.shikiflow.data.mapper.common.TitleTypeMapper.toAnilistType
import com.example.shikiflow.di.annotations.AnilistApollo
import com.example.shikiflow.domain.model.browse.Browse
import com.example.shikiflow.domain.model.common.ScoreFormat
import com.example.shikiflow.domain.model.media_details.Genre
import com.example.shikiflow.domain.model.media_details.MediaTagEnum
import com.example.shikiflow.domain.model.media_details.PreferredTitleType
import com.example.shikiflow.domain.model.notification.NotificationType
import com.example.shikiflow.domain.model.staff.StaffKind
import com.example.shikiflow.domain.model.user.FavoriteCategory
import com.example.shikiflow.domain.model.tracks.MediaType
import com.example.shikiflow.domain.model.user.UserFavorite
import com.example.shikiflow.domain.model.user.stats.OverviewStats
import com.example.shikiflow.domain.model.tracks.ShortUserMediaRate
import com.example.shikiflow.domain.model.user.CurrentUser
import com.example.shikiflow.domain.model.user.activity.UserActivity
import com.example.shikiflow.domain.model.user.UserFollow
import com.example.shikiflow.domain.model.user.UserSettings
import com.example.shikiflow.domain.model.user.stats.TypeStat
import com.example.shikiflow.domain.model.user.stats.MediaTypeStats
import com.example.shikiflow.domain.model.user.stats.StaffStat
import com.example.shikiflow.domain.model.user.UserStatsCategories
import com.example.shikiflow.domain.model.user.social.FollowRequest
import com.example.shikiflow.domain.model.user.social.Follower
import com.example.shikiflow.domain.model.user.social.Message
import com.example.shikiflow.domain.model.user.social.SocialCategory
import com.example.shikiflow.domain.model.user.social.Thread
import com.example.shikiflow.domain.model.user.social.UserSocial
import com.example.shikiflow.domain.model.user.stats.StudioStat
import com.example.shikiflow.domain.repository.BaseNetworkRepository
import com.example.shikiflow.utils.result.DataResult
import com.example.shikiflow.utils.result.PagedResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import javax.inject.Inject
import kotlin.let

class AnilistUserDataSource @Inject constructor(
    @param:AnilistApollo private val apolloClient: ApolloClient
): UserDataSource, BaseNetworkRepository() {

    override fun fetchCurrentUser(): Flow<DataResult<CurrentUser>> {
        return apolloClient.query(CurrentUserQuery())
            .fetchPolicy(FetchPolicy.NetworkFirst)
            .toFlow()
            .asDataResult { data ->
                data.Viewer?.aLCurrentUser?.toDomainUser()
                    ?: throw IllegalStateException("No user data returned")
            }
    }

    override fun getUserActivity(
        userId: Int,
        page: Int,
        limit: Int
    ): Flow<PagedResult<UserActivity>> {
        val historyQuery = UserActivitiesQuery(
            page = Optional.presentIfNotNull(page),
            limit = Optional.presentIfNotNull(limit),
            userId = Optional.present(userId)
        )

        val response = apolloClient.query(historyQuery)
            .fetchPolicy(FetchPolicy.NetworkFirst)
            .toFlow()

        return response.asPagedResult( page = {it.Page?.pageInfo?.commonPage} ) { data ->
            data.Page?.activities?.let { activities ->
                activities.mapNotNull { activity ->
                    activity?.aLUserActivity?.toDomainActivity()
                }
            } ?: emptyList()
        }
    }

    override suspend fun getUserStatsCategories(
        userId: Int,
        isRefresh: Boolean
    ): Flow<DataResult<UserStatsCategories>> {
        val userStatsCategoriesQuery = UserStatsCategoriesQuery(userId)

        val response = apolloClient.query(userStatsCategoriesQuery)
            .fetchPolicy(
                fetchPolicy = when (isRefresh) {
                    true -> FetchPolicy.NetworkFirst
                    false -> FetchPolicy.CacheFirst
                }
            )
            .toFlow()
            .asDataResult { response ->
                response.toDomain()
            }

        return response
    }

    override fun getUserRates(
        userId: Int
    ): Flow<DataResult<MediaTypeStats<OverviewStats>>> {
        val ratesQuery = UserStatsQuery(userId)

        val response = apolloClient.query(ratesQuery)
            .toFlow()
            .asDataResult { data ->
                val userStats = data.User?.statistics ?:
                    throw IllegalStateException("No user statistics data returned")

                MediaTypeStats(
                    animeStats = userStats.anime?.aLUserListStats?.toOverviewStats(MediaType.ANIME),
                    mangaStats = userStats.manga?.aLUserListStats?.toOverviewStats(MediaType.MANGA)
                )
            }

        return response
    }

    override fun getUserGenres(
        userId: Int
    ): Flow<DataResult<MediaTypeStats<List<TypeStat<Genre>>>>> {
        val genresQuery = UserGenresQuery(userId)

        val response = apolloClient.query(genresQuery)
            .toFlow()
            .asDataResult { data ->
                val userGenres = data.User?.statistics ?:
                    throw IllegalStateException("No user statistics data returned")

                MediaTypeStats(
                    animeStats = userGenres.anime?.aLUserGenres?.toGenreStats(),
                    mangaStats = userGenres.manga?.aLUserGenres?.toGenreStats()
                )
            }

        return response
    }

    override fun getUserTags(userId: Int): Flow<DataResult<MediaTypeStats<List<TypeStat<MediaTagEnum>>>>> {
        val tagsQuery = UserTagsQuery(userId)

        val response = apolloClient.query(tagsQuery)
            .toFlow()
            .asDataResult { data ->
                val userGenres = data.User?.statistics ?:
                    throw IllegalStateException("No user statistics data returned")

                MediaTypeStats(
                    animeStats = userGenres.anime?.aLUserTags?.toTagsStats(),
                    mangaStats = userGenres.manga?.aLUserTags?.toTagsStats()
                )
            }

        return response
    }

    override fun getUserStaff(userId: Int): Flow<DataResult<MediaTypeStats<List<StaffStat>>>> {
        val staffQuery = UserStaffQuery(userId)

        val response = apolloClient.query(staffQuery)
            .toFlow()
            .asDataResult { data ->
                val userGenres = data.User?.statistics ?:
                    throw IllegalStateException("No user statistics data returned")

                MediaTypeStats(
                    animeStats = userGenres.anime?.aLUserStaff?.toStaffStats(),
                    mangaStats = userGenres.manga?.aLUserStaff?.toStaffStats()
                )
            }

        return response
    }

    override fun getUserVoiceActors(userId: Int): Flow<DataResult<List<StaffStat>>> {
        val voiceActorsQuery = UserVoiceActorsQuery(userId)

        val response = apolloClient.query(voiceActorsQuery)
            .toFlow()
            .asDataResult { data ->
                val userGenres = data.User?.statistics ?:
                    throw IllegalStateException("No user statistics data returned")

                userGenres.anime?.aLUserVoiceActors?.toStaffStats() ?: emptyList()
            }

        return response
    }

    override fun getUserStudios(userId: Int): Flow<DataResult<List<StudioStat>>> {
        val studiosQuery = UserStudiosQuery(userId)

        val response = apolloClient.query(studiosQuery)
            .toFlow()
            .asDataResult { data ->
                val userGenres = data.User?.statistics ?:
                    throw IllegalStateException("No user statistics data returned")

                userGenres.anime?.aLUserStudios?.toStudiosStats() ?: emptyList()
            }

        return response
    }

    override fun getUserFavorites(
        userId: Int,
        favoriteCategory: FavoriteCategory
    ): Flow<PagingData<UserFavorite>> {
        return Pager(
            config = PagingConfig(
                pageSize = 21,
                enablePlaceholders = true,
                prefetchDistance = 12,
                initialLoadSize = 21
            ),
            pagingSourceFactory = {
                GenericPagingSource(
                    method = { page, limit ->
                        when(favoriteCategory) {
                            FavoriteCategory.ANIME -> loadFavoriteAnime(userId, page, limit)
                            FavoriteCategory.MANGA -> loadFavoriteManga(userId, page, limit)
                            FavoriteCategory.CHARACTER -> loadFavoriteCharacters(userId, page, limit)
                            FavoriteCategory.STAFF -> loadFavoriteStaff(userId, page, limit)
                            else -> loadFavoriteStudios(userId, page, limit)
                        }
                    }
                )
            }
        ).flow
    }

    override fun getFavorites(
        userId: Int,
        favoriteCategory: FavoriteCategory
    ): Flow<DataResult<List<UserFavorite>>> {
        TODO("No need to implement")
    }

    private suspend fun loadFavoriteAnime(
        userId: Int,
        page: Int,
        size: Int
    ): Result<List<UserFavorite>> {
        val response = apolloClient.query(UserFavoriteAnimeQuery(page, size, userId))
            .fetchPolicy(FetchPolicy.NetworkFirst)
            .execute()

        return response.toResult().map { data ->
            data.User
                ?.favourites
                ?.anime
                ?.nodes
                ?.mapNotNull { favoriteMedia ->
                    favoriteMedia?.aLFavoriteMediaShort?.toUserFavorite(FavoriteCategory.ANIME)
                } ?: emptyList()
        }
    }

    private suspend fun loadFavoriteManga(
        userId: Int,
        page: Int,
        size: Int
    ): Result<List<UserFavorite>> {
        val response = apolloClient.query(UserFavoriteMangaQuery(page, size, userId))
            .fetchPolicy(FetchPolicy.NetworkFirst)
            .execute()

        return response.toResult().map { data ->
            data.User
                ?.favourites
                ?.manga
                ?.nodes
                ?.mapNotNull { favoriteMedia ->
                    favoriteMedia?.aLFavoriteMediaShort?.toUserFavorite(FavoriteCategory.MANGA)
                } ?: emptyList()
        }
    }

    private suspend fun loadFavoriteCharacters(
        userId: Int,
        page: Int,
        size: Int
    ): Result<List<UserFavorite>> {
        val response = apolloClient.query(UserFavoriteCharactersQuery(page, size, userId))
            .fetchPolicy(FetchPolicy.NetworkFirst)
            .execute()

        return response.toResult().map { data ->
            data.User
                ?.favourites
                ?.characters
                ?.nodes
                ?.mapNotNull { favoriteCharacter ->
                    favoriteCharacter?.aLFavoriteCharacterShort?.toUserFavorite()
                } ?: emptyList()
        }
    }

    private suspend fun loadFavoriteStaff(
        userId: Int,
        page: Int,
        size: Int
    ): Result<List<UserFavorite>> {
        val response = apolloClient.query(UserFavoriteStaffQuery(page, size, userId))
            .fetchPolicy(FetchPolicy.NetworkFirst)
            .execute()

        return response.toResult().map { data ->
            data.User
                ?.favourites
                ?.staff
                ?.nodes
                ?.mapNotNull { favoriteStaff ->
                    favoriteStaff?.aLFavoriteStaffShort?.toUserFavorite()
                } ?: emptyList()
        }
    }

    private suspend fun loadFavoriteStudios(
        userId: Int,
        page: Int,
        size: Int
    ): Result<List<UserFavorite>> {
        val response = apolloClient.query(UserFavoriteStudiosQuery(page, size, userId))
            .fetchPolicy(FetchPolicy.NetworkFirst)
            .execute()

        return response.toResult().map { data ->
            data.User
                ?.favourites
                ?.studios
                ?.nodes
                ?.mapNotNull { favoriteStudio ->
                    favoriteStudio?.aLStudioShort?.toUserFavorite()
                } ?: emptyList()
        }
    }

    override fun getUserSocial(
        userId: Int,
        socialCategory: SocialCategory,
        page: Int,
        limit: Int
    ): Flow<PagedResult<UserSocial>> = flow {
        emit(PagedResult.Loading)

        val result = when (socialCategory) {
            SocialCategory.FOLLOWINGS -> getUserFollowings(userId, page, limit)
            SocialCategory.FOLLOWERS -> getUserFollowers(userId, page, limit)
            SocialCategory.MUTUAL_FOLLOWERS -> getUserMutualFollowers(userId, page, limit)
            SocialCategory.FOLLOW_REQUESTS -> getUserFollowRequests(page, limit)
            SocialCategory.THREADS -> getUserThreads(userId, page, limit)
            SocialCategory.THREAD_COMMENTS -> getUserThreadComments(userId, page, limit)
            SocialCategory.MESSAGES -> getUserMessages(userId, page, limit)
        }

        result.fold(
            onSuccess = { data ->
                emit(PagedResult.Success(
                    list = data,
                    currentPage = page,
                    hasNextPage = data.size == limit
                ))
            },
            onFailure = { throwable ->
                emit(PagedResult.Error(throwable.message ?: "Unknown Error"))
            }
        )
    }

    private suspend fun getUserFollowings(
        userId: Int,
        page: Int,
        limit: Int
    ): Result<List<UserSocial>> {
        val followingsQuery = UserFollowingsQuery(page, limit, userId)

        val response = apolloClient.query(followingsQuery)
            .fetchPolicy(FetchPolicy.NetworkFirst)
            .execute()

        return response.toResult().map { data ->
            data.Page
                ?.following
                ?.let { list ->
                    list.mapNotNull { user ->
                        user?.aLUserShort?.let { alUser ->
                            Follower(alUser.toDomainUser())
                        }
                    }
                } ?: emptyList()
        }
    }

    private suspend fun getUserFollowers(
        userId: Int,
        page: Int,
        limit: Int
    ): Result<List<UserSocial>> {
        val followersQuery = UserFollowersQuery(page, limit, userId)

        val response = apolloClient.query(followersQuery)
            .fetchPolicy(FetchPolicy.NetworkFirst)
            .execute()

        return response.toResult().map { data ->
            data.Page
                ?.followers
                ?.let { list ->
                    list.mapNotNull { user ->
                        user?.aLUserShort?.let { alUser ->
                            Follower(alUser.toDomainUser())
                        }
                    }
                } ?: emptyList()
        }
    }

    private suspend fun getUserMutualFollowers(
        userId: Int,
        page: Int,
        limit: Int
    ): Result<List<Follower>> {
        val mutualFollowersQuery = UserMutualFollowersQuery(page, limit, userId)

        val response = apolloClient.query(mutualFollowersQuery)
            .fetchPolicy(FetchPolicy.NetworkFirst)
            .execute()

        return response.toResult().map { data ->
            data.Page
                ?.mutualFollowers
                ?.let { list ->
                    list.mapNotNull { user ->
                        user?.aLUserShort?.let { alUser ->
                            Follower(alUser.toDomainUser())
                        }
                    }
                } ?: emptyList()
        }
    }

    private suspend fun getUserFollowRequests(
        page: Int,
        limit: Int
    ): Result<List<FollowRequest>> {
        val followRequestsQuery = UserFollowRequestsQuery(page, limit)

        val response = apolloClient.query(followRequestsQuery)
            .fetchPolicy(FetchPolicy.NetworkFirst)
            .execute()

        return response.toResult().map { data ->
            data.Page
                ?.followRequests
                ?.let { list ->
                    list.mapNotNull { user ->
                        user?.aLUserRequest?.let { alUser ->
                            FollowRequest(
                                userRequest = alUser.toUserRequest()
                            )
                        }
                    }
                } ?: emptyList()
        }
    }

    private suspend fun getUserThreads(
        userId: Int,
        page: Int,
        limit: Int
    ): Result<List<UserSocial>> {
        val threadsQuery = UserThreadsQuery(page, limit, userId)

        val response = apolloClient.query(threadsQuery)
            .fetchPolicy(FetchPolicy.NetworkFirst)
            .execute()

        return response.toResult().map { data ->
            data.Page
                ?.threads
                ?.let { list ->
                    list.mapNotNull { thread ->
                        thread?.aLThreadShort?.let { alThread ->
                            Thread(alThread.toDomainThread())
                        }
                    }
                } ?: emptyList()
        }
    }

    private suspend fun getUserThreadComments(
        userId: Int,
        page: Int,
        limit: Int
    ): Result<List<UserSocial>> {
        val threadCommentsQuery = UserThreadCommentsQuery(page, limit, userId)

        val response = apolloClient.query(threadCommentsQuery)
            .fetchPolicy(FetchPolicy.NetworkFirst)
            .execute()

        return response.toResult().map { data ->
            data.Page
                ?.threadComments
                ?.let { list ->
                    list.mapNotNull { threadComment ->
                        threadComment?.aLThreadCommentWithHeader?.toDomain()
                    }
                } ?: emptyList()
        }
    }

    private suspend fun getUserMessages(
        userId: Int,
        page: Int,
        limit: Int
    ): Result<List<Message>> {
        val messagesQuery = UserMessagesQuery(page, limit, userId)

        val response = apolloClient.query(messagesQuery)
            .fetchPolicy(FetchPolicy.NetworkFirst)
            .execute()

        return response.toResult().map { data ->
            data.Page
                ?.activities
                ?.let { list ->
                    list.mapNotNull { activity ->
                        activity?.onMessageActivity?.aLMessageActivity?.let { aLMessageActivity ->
                            Message(
                                message = aLMessageActivity.toDomain()
                            )
                        }
                    }
                } ?: emptyList()
        }
    }

    override suspend fun getMediaRates(userId: Int, mediaType: MediaType): List<ShortUserMediaRate> {
        val ratesQuery = ShortUserRateQuery(userId, mediaType.toAnilistType())

        val response = apolloClient.query(ratesQuery).execute()

        val result = response.data
            ?.MediaListCollection
            ?.lists
            ?.flatMap { listEntry ->
                listEntry?.entries?.mapNotNull { entry ->
                    entry?.aLRateEntryShort?.toShortUserMediaRate()
                } ?: emptyList()
            } ?: throw IllegalStateException("No data returned from Short User Rate Query")

        return result
    }

    override suspend fun getUsersByNickname(
        page: Int,
        limit: Int,
        nickname: String
    ): Result<List<Browse.User>> {
        if(nickname.isBlank()) return Result.success(emptyList())

        val query = UserSearchQuery(
            page = Optional.presentIfNotNull(page),
            limit = Optional.presentIfNotNull(limit),
            search = Optional.presentIfNotNull(nickname)
        )

        val response = apolloClient.query(query).execute()

        return response.toResult().map { data ->
            data.Page?.users
                ?.mapNotNull { user ->
                    user?.aLUserShort?.let { alUser ->
                        Browse.User(
                            data = alUser.toDomainUser()
                        )
                    }
                } ?: emptyList()
        }
    }

    override suspend fun getFollow(userId: Int): DataResult<UserFollow> {
        return try {
            val query = UserFollowQuery(userId)

            val response = apolloClient.query(query)
                .fetchPolicy(FetchPolicy.NetworkFirst)
                .execute()
                .asDataResult { data ->
                    UserFollow(
                        isFollowing = data.User?.isFollowing ?: false,
                        isFollowRequested = data.User?.isFollowRequested,
                        isFollower = data.User?.isFollower,
                        privacy = data.User?.privacy?.toDomainPrivacy()
                    )
                }

            return response
        } catch (e: Exception) {
            DataResult.Error(e.message ?: "Unknown Error")
        }
    }

    override suspend fun replyToFollowRequest(
        userId: Int,
        action: Boolean
    ): DataResult<Unit> {
        val followRequestMutation = when (action) {
            true -> ApproveFollowRequestMutation(userId)
            false -> DeclineFollowRequestMutation(userId)
        }

        val response = apolloClient.mutation(followRequestMutation)
            .execute()
            .asDataResult { Unit }

        return response
    }

    override suspend fun toggleFavorite(
        animeId: Int?,
        mangaId: Int?,
        characterId: Int?,
        staffId: Int?,
        staffKind: StaffKind?,
        studioId: Int?,
        isFavorite: Boolean
    ): DataResult<Unit> {
        val toggleFavoriteMutation = ToggleFavoriteMutation(
            animeId = Optional.presentIfNotNull(animeId),
            mangaId = Optional.presentIfNotNull(mangaId),
            characterId = Optional.presentIfNotNull(characterId),
            staffId = Optional.presentIfNotNull(staffId),
            studioId = Optional.presentIfNotNull(studioId)
        )

        val response = apolloClient.mutation(toggleFavoriteMutation)
            .execute()
            .asDataResult { Unit }

        return response
    }

    override suspend fun changeFavoritesOrder(
        ids: List<Int>,
        category: FavoriteCategory
    ): DataResult<Unit> {
        val order = List(ids.size) { index -> index }

        val updateOrderMutation = UpdateFavoritesOrderMutation(
            animeIds = Optional.presentIfNotNull(if (category == FavoriteCategory.ANIME) ids else null),
            mangaIds = Optional.presentIfNotNull(if (category == FavoriteCategory.MANGA) ids else null),
            characterIds = Optional.presentIfNotNull(if (category == FavoriteCategory.CHARACTER) ids else null),
            staffIds = Optional.presentIfNotNull(if (category == FavoriteCategory.STAFF) ids else null),
            studioIds = Optional.presentIfNotNull(if (category == FavoriteCategory.STUDIO) ids else null),
            animeOrder = Optional.presentIfNotNull(if (category == FavoriteCategory.ANIME) order else null),
            mangaOrder = Optional.presentIfNotNull(if (category == FavoriteCategory.MANGA) order else null),
            characterOrder = Optional.presentIfNotNull(if (category == FavoriteCategory.CHARACTER) order else null),
            staffOrder = Optional.presentIfNotNull(if (category == FavoriteCategory.STAFF) order else null),
            studioOrder = Optional.presentIfNotNull(if (category == FavoriteCategory.STUDIO) order else null)
        )

        val response = apolloClient.mutation(updateOrderMutation)
            .execute()
            .asDataResult { Unit }

        return response
    }

    override suspend fun toggleFollow(
        userId: Int,
        note: String?,
        isFollowing: Boolean,
        isFollowRequested: Boolean
    ): DataResult<UserFollow> {
        when {
            isFollowRequested -> {
                val cancelRequestMutation = CancelFollowRequestMutation(userId = userId)

                val response = apolloClient.mutation(cancelRequestMutation)
                    .execute()
                    .asDataResult { data ->
                        UserFollow(
                            isFollowing = data.CancelFollowRequest?.isFollowing ?: false,
                            isFollowRequested = data.CancelFollowRequest?.isFollowRequested
                        )
                    }

                return response
            }
            else -> {
                val toggleFollowMutation = ToggleFollowMutation(
                    userId = userId,
                    note = Optional.presentIfNotNull(note.takeIf { !it.isNullOrBlank() })
                )

                val response = apolloClient.mutation(toggleFollowMutation)
                    .execute()
                    .asDataResult { data ->
                        UserFollow(
                            isFollowing = data.ToggleFollow?.isFollowing ?: false,
                            isFollowRequested = data.ToggleFollow?.isFollowRequested
                        )
                    }

                return response
            }
        }
    }

    override suspend fun setUserSettings(
        preferredTitleType: PreferredTitleType?,
        scoreFormat: ScoreFormat?,
        notificationPreferences: Map<NotificationType, Boolean>?
    ): DataResult<UserSettings> {
        val userSettingsMutation = UpdateUserMutation(
            titleLanguage = Optional.presentIfNotNull(preferredTitleType?.toAnilistType()),
            scoreFormat = Optional.presentIfNotNull(scoreFormat?.toAnilistFormat()),
            notificationPreferences = Optional.presentIfNotNull(
                value = notificationPreferences?.toAnilistPreferences()
            )
        )

        val response = apolloClient.mutation(userSettingsMutation)
            .execute()
            .asDataResult { data ->
                data.UpdateUser?.aLUserSettings?.toUserSettings()
                    ?: error("Error updating User Settings")
            }

        return response
    }

    override suspend fun updateCustomLists(
        customLists: Map<MediaType, List<String>>
    ): DataResult<Map<MediaType, List<String>>> {
        val customListsMutation = UpdateCustomListsMutation(
            animeCustomLists = Optional.presentIfNotNull(customLists[MediaType.ANIME]),
            mangaCustomLists = Optional.presentIfNotNull(customLists[MediaType.MANGA])
        )

        val response = apolloClient.mutation(customListsMutation)
            .execute()
            .asDataResult { data ->
                val listOptions = data.UpdateUser?.mediaListOptions
                    ?: error("Error updating Custom Lists")

                buildMap {
                    listOptions.animeList?.customLists?.mapNotNull { it }?.let { animeLists ->
                        put(MediaType.ANIME, animeLists)
                    }
                    listOptions.mangaList?.customLists?.mapNotNull { it }?.let { mangaLists ->
                        put(MediaType.MANGA, mangaLists)
                    }
                }
            }

        return response
    }

    override suspend fun deleteCustomList(
        mediaType: MediaType,
        listName: String
    ): DataResult<Boolean> {
        val deleteCustomListMutation = DeleteCustomListMutation(
            customList = listName,
            mediaType = mediaType.toAnilistType()
        )

        val response = apolloClient.mutation(deleteCustomListMutation)
            .execute()
            .asDataResult { data ->
                data.DeleteCustomList?.deleted ?: error("Error deleting Custom List")
            }

        return response
    }
}