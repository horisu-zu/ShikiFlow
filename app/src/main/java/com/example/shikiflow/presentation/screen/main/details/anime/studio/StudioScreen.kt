package com.example.shikiflow.presentation.screen.main.details.anime.studio

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Done
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.lifecycle.viewmodel.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.paging.LoadState
import androidx.paging.compose.collectAsLazyPagingItems
import androidx.paging.compose.itemKey
import com.example.shikiflow.R
import com.example.shikiflow.domain.model.auth.AuthType
import com.example.shikiflow.presentation.common.ErrorItem
import com.example.shikiflow.presentation.common.ToggleFavoriteButton
import com.example.shikiflow.presentation.common.TextWithIcon
import com.example.shikiflow.presentation.common.TriFilterChip
import com.example.shikiflow.presentation.screen.browse.BrowseGridItem
import com.example.shikiflow.presentation.screen.browse.BrowseGridItemPlaceholder
import com.example.shikiflow.presentation.screen.main.LocalTitleTypeController
import com.example.shikiflow.presentation.viewmodel.anime.studio.StudioViewModel
import com.example.shikiflow.presentation.common.IconResource
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.debounce
import kotlin.time.Duration.Companion.milliseconds

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class,
    FlowPreview::class
)
@Composable
fun StudioScreen(
    id: Int,
    studioName: String,
    onNavigateBack: () -> Unit,
    onMediaNavigate: (Int) -> Unit,
    studioViewModel: StudioViewModel = hiltViewModel()
) {
    val uiState by studioViewModel.uiState.collectAsStateWithLifecycle()
    val authType by studioViewModel.authType.collectAsStateWithLifecycle()
    val preferredTitleType = LocalTitleTypeController.current

    LaunchedEffect(id) {
        studioViewModel.setStudioId(id)
    }

    val studioAnimeData = studioViewModel.studioTitles.collectAsLazyPagingItems()

    val textFieldState = rememberTextFieldState()
    val lazyGridState = rememberLazyGridState()
    val isAtTop by remember {
        derivedStateOf {
            lazyGridState.firstVisibleItemIndex == 0 &&
            lazyGridState.firstVisibleItemScrollOffset == 0
        }
    }
    val scrollBehavior = TopAppBarDefaults.enterAlwaysScrollBehavior(
        snapAnimationSpec = MaterialTheme.motionScheme.defaultSpatialSpec()
    )

    LaunchedEffect(textFieldState.text) {
        snapshotFlow { textFieldState.text }
            .debounce(500.milliseconds)
            .collect { query ->
                studioViewModel.setQuery(query.toString())
            }
    }

    Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Text(
                            text = studioName,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    //expandedHeight = 48.dp, //IconButton Size
                    navigationIcon = {
                        IconButton(
                            shape = RoundedCornerShape(percent = 24),
                            onClick = onNavigateBack
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Back"
                            )
                        }
                    },
                    actions = {
                        uiState.studio?.let { studio ->
                            if(studio.isFavorite != null && studio.favorites != null) {
                                ToggleFavoriteButton(
                                    favoritesCount = studio.favorites,
                                    isFavorite = studio.isFavorite,
                                    onToggle = {
                                        studioViewModel.toggleFavorite(studio.id, studio.isFavorite)
                                    }
                                )
                            }
                        }

                        if(uiState.errorMessage != null) {
                            IconButton(
                                shape = RoundedCornerShape(percent = 24),
                                onClick = {
                                    studioViewModel.onRefresh()

                                    if(studioAnimeData.loadState.hasError) {
                                        studioAnimeData.retry()
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = "Retry Studio"
                                )
                            }
                        }

                        authType?.let { authType ->
                            when(authType) {
                                AuthType.SHIKIMORI -> {
                                    FilterChip(
                                        selected = uiState.onUserList ?: false,
                                        label = {
                                            Text(
                                                text = stringResource(R.string.browse_on_my_list)
                                            )
                                        },
                                        onClick = {
                                            studioViewModel.onUserListSearchChange(
                                                value = !(uiState.onUserList ?: false)
                                            )
                                        },
                                        leadingIcon = if(uiState.onUserList ?: false) {
                                            {
                                                Icon(
                                                    imageVector = Icons.Filled.Done,
                                                    contentDescription = "Done icon",
                                                    modifier = Modifier.size(FilterChipDefaults.IconSize)
                                                )
                                            }
                                        } else { null }
                                    )
                                }
                                AuthType.ANILIST -> {
                                    TriFilterChip(
                                        text = stringResource(R.string.browse_on_my_list),
                                        value = uiState.onUserList,
                                        onValueChanged = { onList ->
                                            studioViewModel.onUserListSearchChange(onList)
                                        }
                                    )
                                }
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background,
                        scrolledContainerColor = if(isAtTop) MaterialTheme.colorScheme.background
                            else MaterialTheme.colorScheme.surfaceContainer
                    ),
                    scrollBehavior = scrollBehavior
                )

                authType?.let {
                    if(authType == AuthType.SHIKIMORI) {
                        SearchPanel(
                            textFieldState = textFieldState,
                            label = stringResource(R.string.browse_page_search),
                            modifier = Modifier
                                .background(
                                    color = if(isAtTop) MaterialTheme.colorScheme.background
                                        else MaterialTheme.colorScheme.surfaceContainer
                                )
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }

                HorizontalDivider()
            }
        }
    ) { paddingValues ->
        when (studioAnimeData.loadState.refresh) {
            is LoadState.Error -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    ErrorItem(
                        message = stringResource(id = R.string.common_error),
                        buttonLabel = stringResource(id = R.string.common_retry),
                        onButtonClick = {
                            studioAnimeData.retry()

                            if(uiState.errorMessage != null) {
                                studioViewModel.onRefresh()
                            }
                        }
                    )
                }
            }
            else -> {
                LazyVerticalGrid(
                    state = lazyGridState,
                    columns = GridCells.Adaptive(120.dp),
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = paddingValues.calculateTopPadding()),
                    contentPadding = PaddingValues(
                        start = 12.dp,
                        end = 12.dp,
                        top = 12.dp,
                        bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
                    ),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    studioAnimeData.apply {
                        if (loadState.refresh is LoadState.Loading) {
                            items(count = 24) {
                                BrowseGridItemPlaceholder()
                            }
                        } else if (loadState.refresh is LoadState.NotLoading) {
                            items(
                                count = studioAnimeData.itemCount,
                                key = studioAnimeData.itemKey { it.id }
                            ) { index ->
                                studioAnimeData[index]?.let { browseItem ->
                                    BrowseGridItem(
                                        browseItem = browseItem,
                                        titleType = preferredTitleType,
                                        onItemClick = { id, _ -> onMediaNavigate(id) }
                                    )
                                }
                            }
                        }

                        if (loadState.append is LoadState.Loading) {
                            item(span = { GridItemSpan(maxLineSpan) }) {
                                Box(
                                    modifier = Modifier.fillMaxSize(),
                                    contentAlignment = Alignment.Center
                                ) { CircularProgressIndicator() }
                            }
                        }
                        if (loadState.append is LoadState.Error) {
                            item(span = { GridItemSpan(maxLineSpan) }) {
                                ErrorItem(
                                    message = stringResource(R.string.common_error),
                                    showFace = false,
                                    buttonLabel = stringResource(R.string.common_retry),
                                    onButtonClick = { studioAnimeData.retry() }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SearchPanel(
    textFieldState: TextFieldState,
    label: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .padding(all = 8.dp)
    ) {
        BasicTextField(
            state = textFieldState,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 2.dp),
            textStyle = MaterialTheme.typography.bodyLarge.copy(
                color = MaterialTheme.colorScheme.onSurface
            ),
            lineLimits = TextFieldLineLimits.SingleLine,
            cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
            decorator = { innerTextField ->
                Box {
                    if (textFieldState.text.isEmpty()) {
                        TextWithIcon(
                            text = label,
                            iconResources = listOf(
                                IconResource.Vector(imageVector = Icons.Default.Search)
                            ),
                            placeIconAtTheBeginning = true,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    innerTextField()
                }
            }
        )
    }
}