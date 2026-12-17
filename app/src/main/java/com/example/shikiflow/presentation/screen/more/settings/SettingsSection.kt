package com.example.shikiflow.presentation.screen.more.settings

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults.Track as SliderTrack
import androidx.compose.material3.SliderDefaults.Track as RangeSliderTrack
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.rememberRangeSliderState
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.shikiflow.R
import com.example.shikiflow.domain.model.auth.AuthType
import com.example.shikiflow.domain.model.user.UserShort
import com.example.shikiflow.presentation.common.image.BaseImage
import com.example.shikiflow.presentation.common.image.ImageType
import com.example.shikiflow.presentation.common.mappers.AuthTypeMapper.colors
import com.example.shikiflow.presentation.common.mappers.AuthTypeMapper.displayValue
import com.example.shikiflow.presentation.common.mappers.AuthTypeMapper.iconResource
import com.example.shikiflow.presentation.common.IconResource
import com.example.shikiflow.presentation.common.ignoreHorizontalParentPadding
import com.example.shikiflow.presentation.common.toIcon
import com.materialkolor.ktx.harmonize
import kotlin.math.roundToInt

@Composable
fun SettingsSection(
    modifier: Modifier = Modifier,
    title: String,
    items: List<SectionItem>
) {
    val horizontalPadding = 16.dp

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .border(
                width = 1.dp,
                color = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f),
                shape = RoundedCornerShape(12.dp)
            )
    ) {
        val itemModifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = horizontalPadding, vertical = 6.dp)

        Text(
            text = title,
            modifier = Modifier.padding(
                start = horizontalPadding,
                end = horizontalPadding,
                top = 8.dp,
                bottom = 4.dp
            ),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.secondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        items.forEach { item ->
            when(item) {
                is SectionItem.Default -> {
                    AnimatedVisibility(item.isVisible) {
                        TextItem(
                            title = item.title,
                            subtitle = item.displayValue,
                            trailingIcon = item.trailingIcon,
                            modifier = Modifier
                                .clickable { item.onClick() }
                                .then(itemModifier)
                        )
                    }
                }
                is SectionItem.User -> {
                    UserItem(
                        title = item.title,
                        displayValue = item.displayValue,
                        authType = item.authType,
                        imageUrl = item.imageUrl,
                        modifier = Modifier
                            .clickable { item.onClick() }
                            .then(itemModifier)
                    )
                }
                is SectionItem.Switch -> {
                    AnimatedVisibility(item.isVisible) {
                        SwitchItem(
                            title = item.title,
                            displayValue = item.displayValue,
                            isChecked = item.isChecked,
                            onClick = item.onClick,
                            modifier = Modifier
                                .clickable { item.onClick() }
                                .then(itemModifier)
                        )
                    }
                }
                is SectionItem.Slider -> {
                    AnimatedVisibility(item.isVisible) {
                        SliderItem(
                            title = item.title,
                            displayValue = item.displayValue,
                            value = item.value,
                            trackRange = item.trackRange,
                            onChange = item.onChange,
                            onChangeFinished = item.onChangeFinished,
                            modifier = itemModifier
                        )
                    }
                }
                is SectionItem.RangeSlider -> {
                    AnimatedVisibility(item.isVisible) {
                        RangeSliderItem(
                            title = item.title,
                            displayValue = item.displayValue,
                            values = item.values,
                            range = item.range,
                            steps = item.steps,
                            rangeDisplayValue = item.rangeDisplayValue,
                            onChange = item.onChange,
                            onChangeFinished = item.onChangeFinished,
                            modifier = itemModifier
                        )
                    }
                }
                is SectionItem.Mode -> {
                    AnimatedVisibility(item.isVisible) {
                        ModeItem(
                            title = item.title,
                            displayValue = item.displayValue,
                            entries = item.entries,
                            iconResources = item.iconResources,
                            weights = item.weights,
                            onClick = item.onClick,
                            modifier = itemModifier
                        )
                    }
                }
                is SectionItem.TrackerServices -> {
                    ServicesItem(
                        title = item.title,
                        currentAuthType = item.currentAuthType,
                        serviceUpdateState = item.serviceUpdateState,
                        connectedServicesMap = item.connectedServicesMap,
                        onServiceClick = item.onServiceClick,
                        onServiceUpdateToggle = item.onServiceUpdateToggle,
                        horizontalPadding = horizontalPadding,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(
                                start = horizontalPadding,
                                end = horizontalPadding,
                                top = 6.dp
                            )
                    )
                }
            }
        }
    }
}

@Composable
private fun TextItem(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    trailingIcon: IconResource? = null
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.Start),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.Top)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f)
                ),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }

        trailingIcon?.toIcon(
            modifier = Modifier.size(24.dp)
        )
    }
}

@Composable
private fun UserItem(
    title: String,
    displayValue: String,
    authType: AuthType?,
    imageUrl: String?,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        BaseImage(
            model = imageUrl,
            imageType = ImageType.Square(
                width = 40.dp,
                shape = RoundedCornerShape(percent = 24)
            )
        )

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = title,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = displayValue,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f)
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        authType?.let {
            val colors = authType.colors()

            authType.iconResource().toIcon(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(percent = 24))
                    .background(colors.first.harmonize(MaterialTheme.colorScheme.onBackground))
                    .padding(4.dp),
                tint = colors.second.harmonize(MaterialTheme.colorScheme.onBackground)
            )
        }
    }
}

@Composable
private fun SwitchItem(
    title: String,
    displayValue: String?,
    isChecked: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.Top)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            displayValue?.let {
                Text(
                    text = displayValue,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f)
                    ),
                    maxLines = 3,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        Switch(
            checked = isChecked,
            onCheckedChange = { onClick() }
        )
    }
}

@Composable
private fun SliderItem(
    title: String,
    displayValue: String,
    value: Float,
    trackRange: ClosedFloatingPointRange<Float>,
    onChange: (Float) -> Unit,
    onChangeFinished: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    val sliderState = rememberSliderState(
        value = value,
        trackRange = trackRange
    )

    LaunchedEffect(sliderState.value) {
        onChange(sliderState.value)
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.Top)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.Start),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )

            Text(
                text = value.roundToInt().toString(),
                style = MaterialTheme.typography.labelMedium.copy(
                    textAlign = TextAlign.Center,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                ),
                modifier = Modifier
                    .width(40.dp)
                    .background(
                        color = MaterialTheme.colorScheme.secondaryContainer,
                        shape = RoundedCornerShape(percent = 32)
                    )
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            )
        }

        Text(
            text = displayValue,
            style = MaterialTheme.typography.labelSmall.copy(
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f)
            ),
            maxLines = 2,
            overflow = TextOverflow.Ellipsis
        )

        Slider(
            state = sliderState,
            onValueChange = { newValue ->
                sliderState.value = newValue
            },
            onValueChangeFinished = onChangeFinished,
            track = { state ->
                SliderTrack(
                    sliderState = state,
                    thumbTrackGapSize = 4.dp,
                    modifier = Modifier.height(12.dp)
                )
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(24.dp)
        )
    }
}

@Composable
private fun RangeSliderItem(
    title: String,
    displayValue: String?,
    values: Pair<Float, Float>,
    range: ClosedFloatingPointRange<Float>,
    steps: Int,
    rangeDisplayValue: (Float) -> String,
    onChange: (Pair<Float, Float>) -> Unit,
    onChangeFinished: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    val sliderState = rememberRangeSliderState(
        startValue = values.first,
        endValue = values.second,
        trackRange = range,
        steps = steps
    )

    LaunchedEffect(sliderState.startValue, sliderState.endValue) {
        onChange(sliderState.startValue to sliderState.endValue)
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.Top)
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.Start),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(2.dp, Alignment.End),
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = rangeDisplayValue(sliderState.startValue),
                    style = MaterialTheme.typography.labelMedium.copy(
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    ),
                    modifier = Modifier
                        .width(56.dp)
                        .background(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(percent = 32)
                        )
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                )

                Text(
                    text = "..",
                    style = MaterialTheme.typography.labelMedium
                )

                Text(
                    text = rangeDisplayValue(sliderState.endValue),
                    style = MaterialTheme.typography.labelMedium.copy(
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSecondaryContainer
                    ),
                    modifier = Modifier
                        .width(56.dp)
                        .background(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(percent = 32)
                        )
                        .padding(horizontal = 8.dp, vertical = 6.dp)
                )
            }
        }

        displayValue?.let {
            Text(
                text = displayValue,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f)
                ),
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
            )
        }

        RangeSlider(
            state = sliderState,
            onValueChange = { newRange ->
                sliderState.startValue = newRange.start
                sliderState.endValue = newRange.endInclusive
            },
            track = { state ->
                RangeSliderTrack(
                    rangeSliderState = state,
                    thumbTrackGapSize = 6.dp,
                    drawTick = { _, _ -> /*removed steps indicator*/ },
                    modifier = Modifier.height(12.dp)
                )
            },
            onValueChangeFinished = onChangeFinished,
            modifier = Modifier.height(24.dp)
        )
    }
}

@Composable
private fun <T> ModeItem(
    title: String,
    displayValue: T,
    entries: List<T>,
    onClick: (Int) -> Unit,
    modifier: Modifier = Modifier,
    iconResources: List<IconResource> = emptyList(),
    weights: List<Float> = emptyList()
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp, Alignment.Top)
    ) {
        Text(
            text = title,
            modifier = Modifier.fillMaxWidth(),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            entries.forEachIndexed { index, entry ->
                val entryWeight = weights.getOrNull(index) ?: 1f

                ModeRowItem(
                    entry = entry.toString(),
                    isCurrentMode = displayValue == entry,
                    onClick = { onClick(index) },
                    modifier = Modifier.weight(entryWeight),
                    iconResource = iconResources.getOrNull(entries.indexOf(entry))
                )
            }
        }
    }
}

@Composable
private fun ModeRowItem(
    entry: String,
    isCurrentMode: Boolean,
    onClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    iconResource: IconResource? = null,
) {
    val color by animateColorAsState(
        targetValue = when(isCurrentMode) {
            true -> MaterialTheme.colorScheme.primary
            false -> MaterialTheme.colorScheme.background
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        )
    )

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable { onClick(entry) }
            .background(color = color)
            .then(
                other = if (!isCurrentMode) {
                    Modifier.border(
                        width = 1.dp,
                        color = MaterialTheme.colorScheme.outline,
                        shape = RoundedCornerShape(12.dp)
                    )
                } else Modifier
            )
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        iconResource?.let {
            iconResource.toIcon(
                modifier = Modifier.size(24.dp),
                tint = if(isCurrentMode) MaterialTheme.colorScheme.onPrimary
                    else MaterialTheme.colorScheme.onSurface
            )
        }
        Text(
            text = entry,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = if(isCurrentMode) MaterialTheme.colorScheme.onPrimary
                    else MaterialTheme.colorScheme.onSurface
            ),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ServicesItem(
    title: String,
    currentAuthType: AuthType?,
    serviceUpdateState: Boolean,
    connectedServicesMap: Map<AuthType, UserShort>,
    onServiceClick: (AuthType, Boolean) -> Unit,
    onServiceUpdateToggle: () -> Unit,
    horizontalPadding: Dp,
    modifier: Modifier = Modifier
) {
    val servicesMap = remember(connectedServicesMap) {
        connectedServicesMap.filter { it.key != currentAuthType }
    }

    Column(modifier = modifier) {
        Text(
            text = title,
            style = MaterialTheme.typography.bodyMedium
        )

        AuthType.entries
            .filter { it != currentAuthType }
            .forEach { authType ->
                TrackerServiceItem(
                    authType = authType,
                    user = servicesMap[authType],
                    onServiceClick = onServiceClick,
                    horizontalPadding = horizontalPadding,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

        AnimatedVisibility(
            visible = servicesMap.isNotEmpty(),
            enter = fadeIn(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            ) + expandVertically(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            ),
            exit = shrinkVertically(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow
                )
            )
        ) {
            TrackerSwitch(
                serviceUpdateState = serviceUpdateState,
                onServiceUpdateToggle = onServiceUpdateToggle,
                modifier = Modifier.padding(vertical = 8.dp)
            )
        }
    }
}

@Composable
private fun TrackerSwitch(
    serviceUpdateState: Boolean,
    onServiceUpdateToggle: () -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = stringResource(R.string.tracker_services_update_title),
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text = buildAnnotatedString {
                    withStyle(
                        style = SpanStyle(
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontWeight = FontWeight.SemiBold
                        )
                    ) {
                        append(stringResource(R.string.common_note))
                    }
                    append(": ")
                    append(stringResource(R.string.tracker_services_update_note))
                },
                style = MaterialTheme.typography.labelSmall.copy(
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.75f)
                ),
                maxLines = 5,
                overflow = TextOverflow.Ellipsis
            )
        }
        Switch(
            checked = serviceUpdateState,
            onCheckedChange = { onServiceUpdateToggle() }
        )
    }
}

@Composable
private fun TrackerServiceItem(
    authType: AuthType,
    user: UserShort?,
    onServiceClick: (AuthType, Boolean) -> Unit,
    horizontalPadding: Dp,
    modifier: Modifier = Modifier
) {
    val colors = authType.colors()

    Row(
        modifier = modifier
            .ignoreHorizontalParentPadding(horizontalPadding)
            .clickable { onServiceClick(authType, user != null) }
            .padding(horizontal = horizontalPadding),
        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.Start),
        verticalAlignment = Alignment.CenterVertically
    ) {
        authType.iconResource().toIcon(
            modifier = Modifier
                .padding(vertical = 8.dp)
                .size(30.dp)
                .clip(RoundedCornerShape(percent = 24))
                .background(colors.first.harmonize(MaterialTheme.colorScheme.onBackground))
                .padding(4.dp),
            tint = colors.second.harmonize(MaterialTheme.colorScheme.onBackground)
        )

        Text(
            text = stringResource(authType.displayValue()),
            style = MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )

        AnimatedContent(
            targetState = user,
            transitionSpec = {
                slideInVertically(
                    initialOffsetY = { height -> -height },
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                ) togetherWith fadeOut(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    )
                ) using SizeTransform(
                    clip = false,
                    sizeAnimationSpec = { _, _ -> snap() }
                )
            },
            modifier = Modifier.weight(1f)
        ) { targetUser ->
            if(targetUser != null) {
                TrackerUserItem(targetUser)
            }
        }
    }
}

@Composable
private fun TrackerUserItem(
    user: UserShort,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = user.nickname,
            style = MaterialTheme.typography.labelMedium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f, fill = false)
        )

        BaseImage(
            model = user.avatarUrl,
            imageType = ImageType.Square(
                width = 24.dp,
                shape = RoundedCornerShape(percent = 24)
            )
        )
    }
}
