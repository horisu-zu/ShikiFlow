package com.example.shikiflow.presentation.screen.browse.main

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Done
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.shikiflow.R
import com.example.shikiflow.domain.model.auth.AuthType
import com.example.shikiflow.domain.model.media_details.AgeRating
import com.example.shikiflow.domain.model.media_details.MediaSeason
import com.example.shikiflow.domain.model.media_details.MediaSeasonEnum
import com.example.shikiflow.domain.model.media_details.MediaStatus
import com.example.shikiflow.domain.model.search.MediaBrowseOptions
import com.example.shikiflow.domain.model.search.MediaBrowseOptions.Companion.isEmpty
import com.example.shikiflow.domain.model.sort.MediaSort
import com.example.shikiflow.domain.model.sort.Sort
import com.example.shikiflow.domain.model.sort.SortDirection
import com.example.shikiflow.domain.model.track.MediaFormat
import com.example.shikiflow.domain.model.tracks.MediaType
import com.example.shikiflow.presentation.common.ChipWithMenu
import com.example.shikiflow.presentation.common.SnapFlingLazyRow
import com.example.shikiflow.presentation.common.ignoreHorizontalParentPadding
import com.example.shikiflow.presentation.common.mappers.AgeRatingMapper.displayValue
import com.example.shikiflow.presentation.common.mappers.GenreMapper.displayValue
import com.example.shikiflow.presentation.common.mappers.MediaFormatMapper.displayValue
import com.example.shikiflow.presentation.common.mappers.MediaStatusMapper.displayValue
import com.example.shikiflow.presentation.common.mappers.MediaTypeMapper.displayValue
import com.example.shikiflow.presentation.common.mappers.SeasonMapper.displayValue
import com.example.shikiflow.presentation.common.mappers.SeasonMapper.iconResource
import com.example.shikiflow.presentation.common.mappers.SortMapper.displayValue
import com.example.shikiflow.presentation.common.mappers.TagMapper.displayValue
import com.example.shikiflow.presentation.viewmodel.browse.search.BrowseSearchEvent
import com.example.shikiflow.utils.DateUtils
import com.example.shikiflow.presentation.common.toIcon

@Composable
fun BrowseSearchFilters(
    horizontalPadding: Dp,
    authType: AuthType,
    searchOptions: MediaBrowseOptions,
    showFilters: Boolean,
    event: BrowseSearchEvent
) {
    val showGenreBottomSheet = remember { mutableStateOf(false) }
    val showClearButton = remember(searchOptions) {
        !searchOptions.isEmpty()
    }

    Column {
        AnimatedVisibility(
            visible = showFilters,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            Column(
                modifier = Modifier.padding(bottom = 12.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(bottom = 12.dp)
                ) {
                    MediaType.entries.forEach { item ->
                        FilterChip(
                            selected = searchOptions.mediaType == item,
                            onClick = {
                                event.updateSearchOptions(
                                    searchOptions.copy(
                                        mediaType = item,
                                        format = null,
                                        status = if(
                                            searchOptions.status?.mediaType?.contains(item) == true &&
                                            authType to item !in searchOptions.status.exclusions
                                            ) {
                                                searchOptions.status
                                            } else null
                                    )
                                )
                            },
                            label = { Text(stringResource(item.displayValue())) },
                            leadingIcon = if (searchOptions.mediaType == item) {
                                {
                                    Icon(
                                        imageVector = Icons.Default.Done,
                                        contentDescription = null
                                    )
                                }
                            } else { null },
                            modifier = Modifier.height(32.dp)
                        )
                    }
                }

                SnapFlingLazyRow(
                    modifier = Modifier
                        .ignoreHorizontalParentPadding(horizontalPadding)
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    contentPadding = PaddingValues(horizontal = horizontalPadding),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    item {
                        ChipWithMenu(
                            title = {
                                Text(
                                    text = stringResource(R.string.common_default)
                                )
                            },
                            values = listOf(
                                MediaSort.Common.entries,
                                when (authType) {
                                    AuthType.SHIKIMORI -> MediaSort.Shikimori.entries
                                    AuthType.ANILIST -> MediaSort.Anilist.entries
                                }
                            ).flatten(),
                            selectedValue = searchOptions.sort?.type,
                            onValueSelected = { sortType ->
                                event.updateSearchOptions(
                                    searchOptions.copy(
                                        sort = if (sortType == searchOptions.sort?.type) null
                                            else Sort(
                                                type = sortType,
                                                direction = searchOptions.sort?.direction
                                                    ?: SortDirection.DESCENDING
                                            )
                                    )
                                )
                            },
                            itemLabel = { stringResource(it.displayValue()) },
                            leadingIcon = {
                                Icon(
                                    painter = painterResource(id = R.drawable.ic_sort_descending),
                                    contentDescription = null,
                                    tint = if (searchOptions.sort?.type != null) LocalContentColor.current
                                        else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        )
                    }

                    if (authType == AuthType.ANILIST) {
                        item {
                            AnimatedVisibility(
                                visible = searchOptions.sort?.type != null,
                                enter = fadeIn() + expandHorizontally(),
                                exit = fadeOut() + shrinkHorizontally()
                            ) {
                                ChipWithMenu(
                                    title = {
                                        Text(
                                            text = stringResource(R.string.browse_search_label_sort_by)
                                        )
                                    },
                                    values = SortDirection.entries,
                                    selectedValue = searchOptions.sort?.direction,
                                    onValueSelected = { direction ->
                                        event.updateSearchOptions(
                                            searchOptions.copy(
                                                sort = searchOptions.sort?.copy(
                                                    direction = direction
                                                )
                                            )
                                        )
                                    },
                                    itemLabel = { stringResource(it.displayValue()) }
                                )
                            }
                        }
                    }
                }

                SnapFlingLazyRow(
                    modifier = Modifier
                        .ignoreHorizontalParentPadding(horizontalPadding)
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    contentPadding = PaddingValues(horizontal = horizontalPadding),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    item {
                        ChipWithMenu(
                            title = {
                                Text(
                                    text = stringResource(R.string.browse_search_label_format)
                                )
                            },
                            values = MediaFormat.entries.filter { formatEntry ->
                                formatEntry.mediaType == searchOptions.mediaType
                            }.filter { formatEntry ->
                                authType in formatEntry.supportedBy
                            },
                            selectedValue = searchOptions.format,
                            onValueSelected = { format ->
                                event.updateSearchOptions(
                                    searchOptions.copy(
                                        format = if (searchOptions.format == format) null
                                            else format
                                    )
                                )
                            },
                            itemLabel = { stringResource(it.displayValue()) }
                        )
                    }

                    item {
                        ChipWithMenu(
                            title = {
                                Text(
                                    text = stringResource(R.string.browse_search_label_status)
                                )
                            },
                            values = MediaStatus.entries.filter { statusEntry ->
                                authType to searchOptions.mediaType !in statusEntry.exclusions
                            }.filter { status ->
                                searchOptions.mediaType in status.mediaType
                            },
                            selectedValue = searchOptions.status,
                            onValueSelected = { status ->
                                event.updateSearchOptions(
                                    searchOptions.copy(
                                        status = if (searchOptions.status == status) null
                                            else status
                                    )
                                )
                            },
                            itemLabel = { stringResource(it.displayValue()) }
                        )
                    }
                    item {
                        AnimatedVisibility(
                            visible = authType == AuthType.SHIKIMORI && searchOptions.mediaType == MediaType.ANIME,
                            enter = fadeIn() + expandHorizontally(),
                            exit = fadeOut() + shrinkHorizontally()
                        ) {
                            ChipWithMenu(
                                title = {
                                    Text(
                                        text = stringResource(R.string.browse_search_label_age_rating)
                                    )
                                },
                                values = AgeRating.entries,
                                selectedValue = searchOptions.ageRating,
                                onValueSelected = { ageRating ->
                                    event.updateSearchOptions(
                                        searchOptions.copy(
                                            ageRating = if (searchOptions.ageRating == ageRating) null
                                                else ageRating
                                        )
                                    )
                                },
                                itemLabel = { stringResource(it.displayValue()) }
                            )
                        }
                    }
                }

                AnimatedVisibility(
                    visible = searchOptions.mediaType == MediaType.ANIME,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(bottom = 12.dp)
                    ) {
                        AnimatedVisibility(
                            visible = authType == AuthType.ANILIST || searchOptions.season?.year != null,
                            enter = fadeIn() + expandHorizontally(),
                            exit = fadeOut() + shrinkHorizontally()
                        ) {
                            ChipWithMenu(
                                title = {
                                    Text(
                                        text = stringResource(R.string.browse_search_label_season)
                                    )
                                },
                                values = MediaSeasonEnum.entries,
                                selectedValue = searchOptions.season?.seasonEnum,
                                onValueSelected = { season ->
                                    event.updateSearchOptions(
                                        searchOptions.copy(
                                            season = MediaSeason(
                                                seasonEnum = if (searchOptions.season?.seasonEnum == season) null
                                                    else season,
                                                year = searchOptions.season?.year
                                            )
                                        )
                                    )
                                },
                                itemLabel = { stringResource(it.displayValue()) },
                                itemLeadingIcon = { season ->
                                    season.iconResource()
                                        .toIcon(
                                            modifier = Modifier.size(20.dp)
                                        )
                                },
                                leadingIcon = if (searchOptions.season?.seasonEnum != null) {
                                    {
                                        searchOptions.season.seasonEnum
                                            .iconResource()
                                            .toIcon(
                                                modifier = Modifier.size(20.dp)
                                            )
                                    }
                                } else { null },
                                modifier = Modifier.padding(end = 8.dp)
                            )
                        }

                        ChipWithMenu(
                            title = {
                                Text(
                                    text = stringResource(R.string.browse_search_label_season_year)
                                )
                            },
                            values = DateUtils.seasonYears(),
                            selectedValue = searchOptions.season?.year,
                            onValueSelected = { year ->
                                val selectedYear = searchOptions.season?.year == year

                                event.updateSearchOptions(
                                    searchOptions.copy(
                                        season = MediaSeason(
                                            seasonEnum = if (selectedYear && authType == AuthType.SHIKIMORI) null
                                                else searchOptions.season?.seasonEnum,
                                            year = if (selectedYear) null
                                                else year
                                        )
                                    )
                                )
                            },
                            itemLabel = { it.toString() }
                        )
                    }
                }

                SnapFlingLazyRow(
                    modifier = Modifier
                        .ignoreHorizontalParentPadding(horizontalPadding)
                        .fillMaxWidth(),
                    contentPadding = PaddingValues(horizontal = horizontalPadding),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.Start),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    items(
                        items = searchOptions.genres,
                        key = { genre -> "genre_${genre.name}" }
                    ) { selectedGenre ->
                        FilterChip(
                            selected = true,
                            onClick = {
                                event.updateSearchOptions(
                                    searchOptions.copy(
                                        genres = searchOptions.genres - selectedGenre
                                    )
                                )
                            },
                            label = {
                                Text(
                                    stringResource(selectedGenre.displayValue())
                                )
                            },
                            modifier = Modifier
                                .height(32.dp)
                                .animateItem()
                        )
                    }

                    items(
                        items = searchOptions.tags,
                        key = { tag -> "tag_${tag.name}" }
                    ) { selectedTag ->
                        FilterChip(
                            selected = true,
                            onClick = {
                                event.updateSearchOptions(
                                    browseOptions = searchOptions.copy(
                                        tags = searchOptions.tags - selectedTag
                                    )
                                )
                            },
                            label = {
                                Text(
                                    stringResource(selectedTag.displayValue())
                                )
                            },
                            modifier = Modifier
                                .height(32.dp)
                                .animateItem()
                        )
                    }

                    item(key = "add_genre") {
                        FilterChip(
                            selected = false,
                            onClick = { showGenreBottomSheet.value = true },
                            label = { Text(stringResource(R.string.browse_search_filters_add_genre)) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    tint = MaterialTheme.colorScheme.onSurface,
                                    contentDescription = null
                                )
                            },
                            modifier = Modifier
                                .height(32.dp)
                                .animateItem()
                        )
                    }
                }
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.Start)
        ) {
            TextButton(
                shape = RoundedCornerShape(percent = 32),
                onClick = { event.changeFiltersVisibility() }
            ) {
                Text(
                    text = if(showFilters) stringResource(R.string.browse_search_hide_filters)
                        else stringResource(R.string.browse_search_show_filters),
                    style = LocalTextStyle.current.copy(
                        color = MaterialTheme.colorScheme.primary
                    )
                )
            }

            AnimatedVisibility(
                visible = showClearButton,
                enter = fadeIn() + expandHorizontally(),
                exit = fadeOut() + shrinkHorizontally()
            ) {
                TextButton(
                    shape = RoundedCornerShape(percent = 32),
                    onClick = { event.clearFilters() }
                ) {
                    Text(
                        text = stringResource(R.string.browse_search_clear_filters),
                        style = LocalTextStyle.current.copy(
                            color = MaterialTheme.colorScheme.error
                        )
                    )
                }
            }
        }

        if(showGenreBottomSheet.value) {
            GenreBottomSheet(
                authType = authType,
                searchOptions = searchOptions,
                onOptionsChanged = { browseOptions ->
                    event.updateSearchOptions(browseOptions)
                },
                onDismiss = { showGenreBottomSheet.value = false }
            )
        }
    }
}