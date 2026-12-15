package com.example.shikiflow.presentation.screen.browse

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.shikiflow.R
import com.example.shikiflow.domain.model.browse.BrowseMedia
import com.example.shikiflow.domain.model.media_details.MediaTitle.Companion.preferred
import com.example.shikiflow.domain.model.media_details.PreferredTitleType
import com.example.shikiflow.domain.model.tracks.MediaType
import com.example.shikiflow.presentation.common.BrowseCoverItem
import com.example.shikiflow.presentation.common.mappers.MediaFormatMapper.displayValue
import com.example.shikiflow.presentation.common.shimmerEffect

@Composable
fun BrowseGridItem(
    browseItem: BrowseMedia,
    titleType: PreferredTitleType,
    onItemClick: (Int, MediaType) -> Unit,
    modifier: Modifier = Modifier
) {
    val cornerShape = 12.dp
    val textHorizontalPadding = 2.dp

    Column(
        modifier = modifier
            .clip(
                shape = RoundedCornerShape(
                    topStart = cornerShape,
                    topEnd = cornerShape,
                    bottomStart = 4.dp,
                    bottomEnd = 4.dp
                )
            )
            .clickable{ onItemClick(browseItem.id, browseItem.mediaType) }
    ) {
        BrowseCoverItem(
            posterUrl = browseItem.posterUrl,
            mediaType = browseItem.mediaType,
            userRateStatus = browseItem.userRateStatus,
            coverWidth = Int.MAX_VALUE.dp,
            cornerShape = cornerShape
        )

        Text(
            text = browseItem.title.preferred(titleType),
            style = MaterialTheme.typography.labelSmall,
            overflow = TextOverflow.Ellipsis,
            maxLines = 2,
            modifier = Modifier.padding(
                top = 4.dp,
                start = textHorizontalPadding,
                end = textHorizontalPadding
            )
        )

        Row(
            modifier = Modifier.padding(
                bottom = 2.dp,
                start = textHorizontalPadding,
                end = textHorizontalPadding
            ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val textStyle = MaterialTheme.typography.labelSmall.copy(
                fontSize = 10.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f)
            )

            browseItem.mediaFormat?.let { mediaFormat ->
                Text(
                    text = stringResource(id = mediaFormat.displayValue()),
                    style = textStyle,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
            }

            browseItem.score
                ?.takeIf { it != 0.0f }
                ?.let { score ->
                    Text(
                        text = buildString {
                            if (browseItem.mediaFormat != null) {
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

@Composable
fun BrowseGridItemPlaceholder(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .shimmerEffect(overContent = true),
        verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.Top)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(2f / 2.85f)
                .clip(RoundedCornerShape(12.dp))
                .background(MaterialTheme.colorScheme.onSurface)
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(MaterialTheme.typography.labelSmall.lineHeight.value.dp)
                .clip(RoundedCornerShape(percent = 32))
                .background(MaterialTheme.colorScheme.onSurface)
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.Start),
            verticalAlignment = Alignment.CenterVertically
        ) {
            repeat(times = 2) { index ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(MaterialTheme.typography.labelSmall.lineHeight.value.dp)
                        .clip(RoundedCornerShape(percent = 32))
                        .background(MaterialTheme.colorScheme.onSurface)
                )

                if(index != 1) {
                    Text(
                        text = " • ",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
            }
        }
    }
}