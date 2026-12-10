package com.aetherbyte.kaban.feature.journal

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.aetherbyte.kaban.R
import com.aetherbyte.kaban.core.common.ValidationField
import com.aetherbyte.kaban.core.common.toUiText
import com.aetherbyte.kaban.core.designsystem.adaptive.rememberKabanLayout
import com.aetherbyte.kaban.core.designsystem.asString
import com.aetherbyte.kaban.core.designsystem.components.KabanTopBar
import com.aetherbyte.kaban.navigation.ContentContainer
import com.aetherbyte.kaban.navigation.LocalChromeBottomPadding

@Composable
fun JournalEditorScreen(
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: JournalEditorViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val layout = rememberKabanLayout()
    val bottomPadding = LocalChromeBottomPadding.current

    LaunchedEffect(uiState.isSaved, uiState.isDeleted) {
        if (uiState.isSaved || uiState.isDeleted) {
            onBack()
        }
    }

    val titleError = uiState.issues.find { it.field == ValidationField.TITLE }?.error?.toUiText()
    val bodyError = uiState.issues.find { it.field == ValidationField.BODY }?.error?.toUiText()

    Column(modifier = modifier.fillMaxSize()) {
        KabanTopBar(
            title = if (uiState.entryId == null) stringResource(R.string.journal_editor_title_create) else stringResource(R.string.journal_editor_title_edit),
            onBack = onBack,
            actions = {
                if (uiState.entryId != null) {
                    IconButton(onClick = { viewModel.delete() }) {
                        Icon(imageVector = Icons.Default.Delete, contentDescription = null)
                    }
                }
            }
        )
        ContentContainer(layout = layout) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
                    .padding(bottom = bottomPadding)
            ) {
                OutlinedTextField(
                    value = uiState.title,
                    onValueChange = { viewModel.onTitleChanged(it) },
                    label = { Text(stringResource(R.string.journal_field_title)) },
                    isError = titleError != null,
                    supportingText = titleError?.let { { Text(it.asString()) } },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(16.dp))
                OutlinedTextField(
                    value = uiState.body,
                    onValueChange = { viewModel.onBodyChanged(it) },
                    label = { Text(stringResource(R.string.journal_field_body)) },
                    isError = bodyError != null,
                    supportingText = bodyError?.let { { Text(it.asString()) } },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp)
                )
                Spacer(modifier = Modifier.height(24.dp))
                FloatingActionButton(
                    onClick = { viewModel.save() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(imageVector = Icons.Default.Check, contentDescription = null)
                }
            }
        }
    }
}
