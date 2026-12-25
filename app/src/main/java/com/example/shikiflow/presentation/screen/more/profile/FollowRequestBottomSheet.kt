package com.example.shikiflow.presentation.screen.more.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.maxLengthReject
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SheetValue
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.shikiflow.R
import com.example.shikiflow.presentation.common.Button
import com.example.shikiflow.presentation.common.CustomTextField

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FollowRequestBottomSheet(
    userNickname: String,
    onDismiss: () -> Unit,
    onSubmit: (String) -> Unit
) {
    val textFieldState = rememberTextFieldState(
        initialText = ""
    )
    val sheetState = rememberBottomSheetState(
        initialValue = SheetValue.Hidden,
        enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded)
    )

    ModalBottomSheet(
        sheetState = sheetState,
        dragHandle = null,
        onDismissRequest = onDismiss
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(all = 12.dp)
                .imePadding()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.End),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = buildString {
                        append(textFieldState.text.length)
                        append("/")
                        append(12000)
                    },
                    style = MaterialTheme.typography.labelMedium
                )

                Button(
                    label = stringResource(R.string.comment_editor_publish),
                    style = MaterialTheme.typography.bodySmall,
                    enabled = true,
                    shape = RoundedCornerShape(percent = 24),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                    onClick = {
                        onSubmit(textFieldState.text.toString())
                    }
                )
            }

            CustomTextField(
                textFieldState = textFieldState,
                textStyle = MaterialTheme.typography.bodyMedium.copy(
                    color = MaterialTheme.colorScheme.onSurface
                ),
                placeholder = {
                    Text(
                        text = stringResource(R.string.profile_follow_request_note_placeholder, userNickname),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f)
                        )
                    )
                },
                lineLimits = TextFieldLineLimits.MultiLine(
                    minHeightInLines = 4,
                    maxHeightInLines = 8
                ),
                inputTransformation = InputTransformation.maxLengthReject(
                    maxLength = 12000
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp)
                    .verticalScroll(rememberScrollState())
                    .clip(RoundedCornerShape(size = 16.dp))
                    .background(MaterialTheme.colorScheme.background)
                    .padding(all = 12.dp)
            )
        }
    }
}