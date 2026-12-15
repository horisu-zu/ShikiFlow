package com.example.shikiflow.presentation.screen.main

import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.example.shikiflow.domain.model.track.UserRateStatus
import com.example.shikiflow.R
import com.example.shikiflow.data.mapper.local.TracksMapper.toUserRateData
import com.example.shikiflow.domain.model.media_details.MediaTitle.Companion.preferred
import com.example.shikiflow.domain.model.media_details.PreferredTitleType
import com.example.shikiflow.domain.model.track.media.MediaTrack
import com.example.shikiflow.domain.model.tracks.RateUpdateState
import com.example.shikiflow.presentation.common.ErrorItem
import com.example.shikiflow.presentation.common.PullToRefreshCustomBox
import com.example.shikiflow.presentation.common.UserRateBottomSheet
import com.example.shikiflow.presentation.common.image.BaseImage
import com.example.shikiflow.presentation.common.image.ImageType
import com.example.shikiflow.presentation.common.mappers.MediaFormatMapper.displayValue
import com.example.shikiflow.presentation.screen.browse.BrowseGridItemPlaceholder
import com.example.shikiflow.presentation.viewmodel.manga.tracks.MangaTracksViewModel
import com.example.shikiflow.utils.PagingUtils.fetched
import com.example.shikiflow.utils.PagingUtils.isLoading

@Composable
fun MangaTracksPage(
    userStatus: UserRateStatus,
    isCurrentPage: Boolean,
    isAppBarVisible: Boolean,
    onMangaClick: (Int) -> Unit,
    onIsAtTopChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    mangaTracksViewModel: MangaTracksViewModel = hiltViewModel()
) {
    val params by mangaTracksViewModel.params.collectAsStateWithLifecycle()
    val preferredTitleType = LocalTitleTypeController.current
    val mangaTrackItems = mangaTracksViewModel.mangaTracks[userStatus]?.collectAsLazyPagingItems()
        ?: return

    val lazyGridState = rememberLazyGridState()
    val isAtTop by remember {
        derivedStateOf {
            lazyGridState.firstVisibleItemIndex == 0 &&
            lazyGridState.firstVisibleItemScrollOffset == 0
        }
    }

    LaunchedEffect(isCurrentPage, isAtTop) {
        if(isCurrentPage) {
            onIsAtTopChange(isAtTop)
        }
    }

    var selectedItem by remember { mutableStateOf<MediaTrack?>(null) }

    when(mangaTrackItems.loadState.refresh) {
        is LoadState.Error -> {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                ErrorItem(
                    message = (mangaTrackItems.loadState.refresh as LoadState.Error)
                        .error.message ?: stringResource(R.string.mtp_loading_error),
                    buttonLabel = stringResource(R.string.common_retry),
                    onButtonClick = { mangaTrackItems.refresh() }
                )
            }
        }
        else -> {
            PullToRefreshCustomBox(
                isRefreshing = false,
                enabled = isAppBarVisible,
                onRefresh = { mangaTrackItems.refresh() },
                modifier = Modifier.fillMaxSize()
            ) {
                LazyVerticalGrid(
                    state = lazyGridState,
                    userScrollEnabled = mangaTrackItems.loadState.refresh !is LoadState.Loading,
                    columns = GridCells.Adaptive(120.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.Top),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = modifier.fillMaxSize()
                ) {
                    mangaTrackItems.apply {
                        if (mangaTrackItems.isLoading()) {
                            items(count = 12) {
                                BrowseGridItemPlaceholder()
                            }
                        } else if (mangaTrackItems.fetched()) {
                            items(
                                count = mangaTrackItems.itemCount,
                                key = mangaTrackItems.itemKey { it.track.id }
                            ) { index ->
                                val trackItem = mangaTrackItems[index] ?: return@items

                                MangaTrackItem(
                                    trackItem = trackItem,
                                    titleType = preferredTitleType,
                                    onClick = { id ->
                                        onMangaClick(id)
                                    },
                                    onLongClick = { selectedItem = trackItem },
                                    modifier = Modifier.animateItem()
                                )
                            }
                        }

                        if (loadState.append is LoadState.Loading) {
                            item(span = { GridItemSpan(maxLineSpan) }) {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) { CircularProgressIndicator() }
                            }
                        } else if (loadState.append is LoadState.Error) {
                            item(span = { GridItemSpan(maxLineSpan) }) {
                                ErrorItem(
                                    message = stringResource(R.string.mtp_loading_error),
                                    buttonLabel = stringResource(R.string.common_retry),
                                    showFace = false,
                                    onButtonClick = { mangaTrackItems.retry() }
                                )
                            }
                        }
                    }
                }
            }

            selectedItem?.let { item ->
                UserRateBottomSheet(
                    userRate = item.toUserRateData(),
                    preferredTitleType = preferredTitleType,
                    rateUpdateState = params.rateUpdateState,
                    scoreFormat = params.scoreFormat,
                    customLists = params.customLists,
                    onDismiss = {
                        if (params.rateUpdateState != RateUpdateState.LOADING) {
                            selectedItem = null
                        }
                    },
                    onSave = { saveUserRate ->
                        mangaTracksViewModel.saveUserRate(saveUserRate)
                    },
                    onDelete = { entryId ->
                        mangaTracksViewModel.deleteUserRate(
                            entryId = entryId,
                            mediaId = item.shortData.id,
                            malId = item.shortData.malId,
                            mediaType = item.shortData.mediaType
                        )
                    }
                )
            }
        }
    }
}

@Composable
fun MangaTrackItem(
    trackItem: MediaTrack,
    titleType: PreferredTitleType,
    onClick: (Int) -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val cornerShape = 12.dp
    val textHorizontalPadding = 2.dp

    Column(
        modifier = modifier.clip(
            shape = RoundedCornerShape(
                topStart = cornerShape,
                topEnd = cornerShape,
                bottomStart = 4.dp,
                bottomEnd = 4.dp
            )
        )
            .combinedClickable(
                onClick = { onClick(trackItem.shortData.id) },
                onLongClick = { onLongClick() }
            ),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        BaseImage(
            model = trackItem.shortData.poster?.originalUrl,
            contentScale = ContentScale.Crop,
            imageType = ImageType.Poster(
                width = Int.MAX_VALUE.dp,
                shape = RoundedCornerShape(cornerShape)
            )
        )

        Text(
            text = trackItem.shortData.title.preferred(titleType),
            style = MaterialTheme.typography.labelSmall,
            overflow = TextOverflow.Ellipsis,
            maxLines = 2,
            modifier = Modifier.padding(
                start = textHorizontalPadding,
                end = textHorizontalPadding,
                top = 4.dp
            )
        )

        Row(
            modifier = Modifier.padding(
                start = textHorizontalPadding,
                end = textHorizontalPadding,
                bottom = 2.dp
            ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val textStyle = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f)
            )

            trackItem.shortData.format?.let { mediaFormat ->
                Text(
                    text = stringResource(id = mediaFormat.displayValue()),
                    style = textStyle,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
            }

            trackItem.shortData.score
                ?.takeIf { it != 0.0f }
                ?.let { score ->
                    Text(
                        text = buildString {
                            if (trackItem.shortData.format != null) {
                                append(" • ")
                            }
                            append(stringResource(id = R.string.media_score, score))
                        },
                        style = textStyle
                    )
                }
        }
    }
}