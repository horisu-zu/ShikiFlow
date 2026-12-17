package com.example.shikiflow.presentation.screen.browse.main

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SheetValue
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogWindowProvider
import com.example.shikiflow.R
import com.example.shikiflow.domain.model.sort.MediaSort
import com.example.shikiflow.presentation.common.mappers.SortMapper.displayValue
import com.example.shikiflow.domain.model.settings.BrowseUiMode
import com.example.shikiflow.presentation.common.mappers.SettingsMapper.displayValue
import com.example.shikiflow.presentation.common.mappers.SettingsMapper.iconResource
import com.example.shikiflow.presentation.common.toIcon
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BrowseMainBottomSheet(
    currentBrowseMode: BrowseUiMode,
    ongoingOrder: List<MediaSort>,
    currentOngoingMode: MediaSort,
    onDismiss: () -> Unit,
    onModeSelect: (BrowseUiMode) -> Unit,
    onSortSelect: (MediaSort) -> Unit
) {
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden
    )
    val scope = rememberCoroutineScope()

    ModalBottomSheet(
        sheetState = sheetState,
        onDismissRequest = onDismiss
    ) {
        (LocalView.current.parent as? DialogWindowProvider)?.window?.let { window ->
            LaunchedEffect(Unit) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    window.isNavigationBarContrastEnforced = false
                }
            }
        }
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(R.string.browse_mode_select),
                style = MaterialTheme.typography.titleLarge.copy(
                    fontWeight = FontWeight.SemiBold
                )
            )
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier.padding(horizontal = 24.dp)
            ) {
                BrowseUiMode.entries.forEachIndexed { index, browseEntry ->
                    SegmentedButton(
                        selected = browseEntry == currentBrowseMode,
                        onClick = {
                            if(browseEntry != currentBrowseMode) {
                                scope.launch { sheetState.hide() }.invokeOnCompletion {
                                    onModeSelect(browseEntry)
                                    onDismiss()
                                }
                            }
                        },
                        shape = SegmentedButtonDefaults.itemShape(
                            index = index,
                            count = BrowseUiMode.entries.size
                        ),
                        label = {
                            Text(
                                text = stringResource(browseEntry.displayValue()),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        },
                        icon = {
                            SegmentedButtonDefaults.Icon(
                                active = browseEntry == currentBrowseMode
                            ) {
                                browseEntry.iconResource().toIcon(
                                    tint = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    )
                }
            }
            Column(
                modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(horizontal = 4.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                ongoingOrder.forEach { option ->
                    Row(
                        modifier = Modifier.fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable {
                                if(option != currentOngoingMode) {
                                    onSortSelect(option)
                                    scope.launch { sheetState.hide() }.invokeOnCompletion {
                                        onDismiss()
                                    }
                                }
                            },
                        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.Start),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RadioButton(
                            selected = (option == currentOngoingMode),
                            onClick = { /**/ }
                        )
                        Text(
                            text = stringResource(id = option.displayValue()),
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }
    }
}