package com.example.shikiflow.presentation.screen.more.settings

import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogWindowProvider
import com.example.shikiflow.R
import com.example.shikiflow.domain.model.tracks.MediaType
import com.example.shikiflow.presentation.common.ConnectedButtonGroup
import com.example.shikiflow.presentation.common.CustomDialog
import com.example.shikiflow.presentation.common.CustomTextField
import com.example.shikiflow.presentation.common.TextWithIcon
import com.example.shikiflow.presentation.common.mappers.MediaTypeMapper.toTabRowItem
import com.example.shikiflow.presentation.common.IconResource
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState
import java.util.UUID

data class CustomList(
    val id: UUID = UUID.randomUUID(),
    val listName: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomListsBottomSheet(
    customMediaLists: Map<MediaType, List<CustomList>>,
    onSave: (Map<MediaType, List<String>>) -> Unit,
    onDismiss: () -> Unit,
    onDeleteCustomList: (MediaType, String) -> Unit
) {
    val hapticFeedback = LocalHapticFeedback.current
    val lazyListState = rememberLazyListState()
    var currentMediaType by remember { mutableStateOf(MediaType.ANIME) }
    var lists by remember(customMediaLists) { mutableStateOf(customMediaLists) }
    val selectedCustomList = remember { mutableStateOf<String?>(null) }

    fun updateCurrentList(transform: (List<CustomList>) -> List<CustomList>) {
        lists = lists + (currentMediaType to transform(lists[currentMediaType].orEmpty()))
    }

    val hasChanges by remember(customMediaLists) {
        derivedStateOf {
            lists.mapValues {
                [_, value] -> value.filter { it.listName.isNotBlank() }
            } != customMediaLists
        }
    }
    val nameChangeEnabled by remember(customMediaLists) {
        derivedStateOf {
            customMediaLists.all { [type, original] ->
                val originalIds = original.map { it.id }
                val currentIds = lists[type].orEmpty().map { it.id }

                originalIds.filter { it in currentIds } == currentIds.filter { it in originalIds }
            }
        }
    }
    val orderChangeEnabled by remember(customMediaLists) {
        derivedStateOf {
            lists.all { [type, items] ->
                val originalNames = customMediaLists[type].orEmpty().associate { it.id to it.listName }

                items.all { originalNames[it.id] == it.listName }
            }
        }
    }

    val reorderableState = rememberReorderableLazyListState(lazyListState) { from, to ->
        updateCurrentList { list ->
            val fromIndex = list.indexOfFirst { it.id == from.key }
            val toIndex = list.indexOfFirst { it.id == to.key }

            when (fromIndex == 1 || toIndex == -1) {
                true -> list
                false -> list.toMutableList().apply { add(toIndex, removeAt(fromIndex)) }
            }
        }

        hapticFeedback.performHapticFeedback(HapticFeedbackType.SegmentFrequentTick)
    }

    selectedCustomList.value?.let { customList ->
        CustomDialog(
            onDismissRequest = { selectedCustomList.value = null },
            text = stringResource(R.string.settings_custom_lists_delete_label, customList),
            confirmButtonText = stringResource(R.string.common_confirm),
            onConfirm = { onDeleteCustomList(currentMediaType, customList) }
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss
    ) {
        (LocalView.current.parent as? DialogWindowProvider)?.window?.let { window ->
            LaunchedEffect(Unit) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    window.isNavigationBarContrastEnforced = false
                }
            }
        }

        LazyColumn(
            state = lazyListState,
            modifier = Modifier
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .animateContentSize()
        ) {
            item {
                ConnectedButtonGroup(
                    items = MediaType.entries.map { type ->
                        type.toTabRowItem()
                    },
                    selectedIndex = currentMediaType.ordinal,
                    onItemSelection = { index ->
                        currentMediaType = MediaType.entries[index]
                    },
                    showText = true,
                    textStyle = MaterialTheme.typography.bodyLarge
                )
            }

            items(
                items = lists[currentMediaType].orEmpty(),
                key = { item -> item.id }
            ) { item ->
                ReorderableItem(
                    state = reorderableState,
                    key = item.id
                ) {
                    val dragHandleModifier = Modifier
                        .draggableHandle(
                            enabled = orderChangeEnabled,
                            onDragStarted = {
                                hapticFeedback.performHapticFeedback(HapticFeedbackType.GestureThresholdActivate)
                            },
                            onDragStopped = {
                                hapticFeedback.performHapticFeedback(HapticFeedbackType.GestureEnd)
                            }
                        )

                    CustomListItem(
                        listName = item.listName,
                        nameChangeEnabled = nameChangeEnabled,
                        orderChangeEnabled = orderChangeEnabled,
                        onChange = { newName ->
                            updateCurrentList { list ->
                                list.map { if (it.id == item.id) it.copy(listName = newName) else it }
                            }
                        },
                        onDelete = {
                            when (customMediaLists[currentMediaType]?.contains(item) == true) {
                                true -> {
                                    selectedCustomList.value = item.listName
                                }
                                false -> {
                                    updateCurrentList { list ->
                                        list.filterNot { it.id == item.id }
                                    }
                                }
                            }
                        },
                        dragHandleModifier = dragHandleModifier,
                        modifier = Modifier
                            .padding(top = 8.dp)
                            .fillMaxWidth()
                            .animateItem()
                    )
                }
            }

            item {
                TextWithIcon(
                    text = stringResource(R.string.common_add),
                    iconResources = listOf(IconResource.Vector(imageVector = Icons.Default.Add)),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        textAlign = TextAlign.Center
                    ),
                    modifier = Modifier
                        .padding(top = 8.dp)
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(percent = 24))
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                        .clickable {
                            updateCurrentList { it + CustomList(listName = "") }
                        }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                )
            }

            item {
                AnimatedVisibility(
                    visible = hasChanges
                ) {
                    Row(
                        modifier = Modifier
                            .padding(top = 8.dp)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.End),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            shape = RoundedCornerShape(percent = 24),
                            onClick = { lists = customMediaLists },
                            colors = IconButtonDefaults.iconButtonColors(
                                containerColor = MaterialTheme.colorScheme.errorContainer,
                                contentColor = MaterialTheme.colorScheme.onErrorContainer
                            )
                        ) {
                            Icon(
                                imageVector = Icons.Default.Clear,
                                contentDescription = "Discard Changes"
                            )
                        }

                        IconButton(
                            shape = RoundedCornerShape(percent = 24),
                            onClick = {
                                onSave(
                                    lists.mapValues { [_, value] ->
                                        value.map { list -> list.listName }
                                            .filter { it.isNotBlank() }
                                    }
                                )
                            },
                            colors = IconButtonDefaults.iconButtonColors(
                                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                                contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        ) {
                            Icon(
                                painter = painterResource(R.drawable.ic_save),
                                contentDescription = "Save Changes"
                            )
                        }
                    }
                }
            }

            item {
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
                        append(stringResource(R.string.settings_custom_lists_note))
                    },
                    style = MaterialTheme.typography.bodySmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                    ),
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        }
    }
}

@Composable
private fun CustomListItem(
    listName: String,
    nameChangeEnabled: Boolean,
    orderChangeEnabled: Boolean,
    onChange: (String) -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier,
    dragHandleModifier: Modifier
) {
    val textFieldState = rememberTextFieldState(
        initialText = listName
    )
    val orderIconColor by animateColorAsState(
        targetValue = when(orderChangeEnabled) {
            true -> MaterialTheme.colorScheme.surfaceContainerHigh
            false -> MaterialTheme.colorScheme.surfaceContainer
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        )
    )
    val textFieldContainerColor by animateColorAsState(
        targetValue = when(nameChangeEnabled) {
            true -> MaterialTheme.colorScheme.surfaceContainerHigh
            false -> MaterialTheme.colorScheme.surfaceContainer
        },
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMediumLow
        )
    )

    LaunchedEffect(textFieldState.text) {
        onChange(textFieldState.text.toString())
    }

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.Start),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(percent = 24))
                .background(orderIconColor)
                .then(dragHandleModifier),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.List,
                contentDescription = null,
                modifier = Modifier.size(24.dp)
            )
        }

        CustomTextField(
            textFieldState = textFieldState,
            enabled = nameChangeEnabled,
            textStyle = MaterialTheme.typography.bodyMedium.copy(
                color = MaterialTheme.colorScheme.onSurface
            ),
            placeholder = {
                Text(
                    text = stringResource(R.string.settings_custom_lists_placeholder),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = MaterialTheme.colorScheme.onSurface
                    )
                )
            },
            modifier = Modifier
                .weight(1f)
                .background(
                    color = textFieldContainerColor,
                    shape = RoundedCornerShape(percent = 24)
                )
                .padding(horizontal = 12.dp, vertical = 8.dp)
        )

        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(RoundedCornerShape(percent = 24))
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                .clickable(onClick = onDelete),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = "Delete Custom List",
                modifier = Modifier.size(20.dp)
            )
        }
    }
}