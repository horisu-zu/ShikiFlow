package com.example.shikiflow.presentation.screen.more.profile.social

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.times
import com.example.shikiflow.R
import com.example.shikiflow.domain.model.user.UserRequest
import com.example.shikiflow.presentation.common.TextWithIcon
import com.example.shikiflow.presentation.common.image.BaseImage
import com.example.shikiflow.presentation.common.image.ImageType
import com.example.shikiflow.presentation.common.shimmerEffect
import com.example.shikiflow.presentation.common.IconResource
import com.example.shikiflow.utils.StringUtils.appendTemplate
import com.example.shikiflow.utils.StringUtils.link

@Composable
fun FollowRequestItem(
    user: UserRequest,
    onUserClick: () -> Unit,
    onRequestActionClick: (Int, Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    val linkStyle = SpanStyle(
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary
    )

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .padding(all = 8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.Start)
        ) {
            BaseImage(
                model = user.avatarUrl,
                onClick = { onUserClick() },
                imageType = ImageType.Square(
                    width = 36.dp,
                    shape = RoundedCornerShape(percent = 16)
                )
            )

            Text(
                text = buildAnnotatedString {
                    appendTemplate(
                        template = stringResource(R.string.notification_type_follow_request_text),
                        { link(user.nickname, linkStyle) {
                            onUserClick()
                        } }
                    )
                },
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.weight(1f)
            )
        }

        user.requestNote?.let { note ->
            Text(
                text = note,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.background)
                    .padding(all = 6.dp)
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(MaterialTheme.colorScheme.background)
                .padding(all = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.Start)
        ) {
            repeat(2) { index ->
                val action = when (index) {
                    0 -> true
                    else -> false
                }

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(32.dp)
                        .clip(RoundedCornerShape(percent = 16))
                        .background(MaterialTheme.colorScheme.surfaceContainerLow)
                        .clickable {
                            onRequestActionClick(user.id, action)
                        },
                    contentAlignment = Alignment.Center
                ) {
                    TextWithIcon(
                        text = when (action) {
                            true -> stringResource(R.string.common_accept)
                            false -> stringResource(R.string.common_decline)
                        },
                        iconResources = listOf(
                            when (action) {
                                true -> IconResource.Vector(Icons.Default.Check)
                                false -> IconResource.Vector(Icons.Default.Clear)
                            }
                        ),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            textAlign = TextAlign.Center
                        )
                    )
                }
            }
        }
    }
}

@Composable
fun FollowRequestItemPlaceholder(
    itemIndex: Int,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerLow)
            .padding(all = 8.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.Start)
        ) {
            Box(
                modifier = Modifier
                    .width(36.dp)
                    .aspectRatio(1f)
                    .clip(RoundedCornerShape(percent = 16))
                    .shimmerEffect()
            )

            FlowRow(
                maxLines = 2,
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.Start),
                verticalArrangement = Arrangement.spacedBy(4.dp),
                modifier = Modifier.weight(1f)
            ) {
                repeat(5) { index ->
                    val indexValue = index % 5 + 1
                    val itemWidth = when {
                        index == 0 -> 64.dp - itemIndex * 8.dp
                        indexValue <= 3 -> 80.dp - indexValue * 16.dp
                        else -> 16.dp + indexValue * 12.dp
                    }

                    Box(
                        modifier = Modifier
                            .width(itemWidth)
                            .height(MaterialTheme.typography.bodySmall.lineHeight.value.dp)
                            .clip(RoundedCornerShape(percent = 32))
                            .shimmerEffect()
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(8.dp))
                .background(MaterialTheme.colorScheme.background)
                .padding(all = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.Start)
        ) {
            repeat(2) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(32.dp)
                        .clip(RoundedCornerShape(percent = 16))
                        .shimmerEffect()
                )
            }
        }
    }
}