package com.aetherbyte.kaban.feature.categories

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.aetherbyte.kaban.R
import com.aetherbyte.kaban.core.common.UiState
import com.aetherbyte.kaban.core.designsystem.adaptive.rememberKabanLayout
import com.aetherbyte.kaban.core.designsystem.asString
import com.aetherbyte.kaban.core.designsystem.components.*
import com.aetherbyte.kaban.domain.model.Category
import com.aetherbyte.kaban.domain.model.CategoryKind
import com.aetherbyte.kaban.navigation.ContentContainer
import com.aetherbyte.kaban.navigation.LocalChromeBottomPadding

@Composable
fun CategoriesScreen(
    uiState: UiState<CategoriesUiState>,
    onSelectKind: (CategoryKind) -> Unit,
    onAddCategory: (CategoryKind) -> Unit,
    onEditCategory: (String) -> Unit,
    onArchive: (Category) -> Unit,
    onDeleteRequested: (String) -> Unit,
    onDeleteConfirmed: (String, String?) -> Unit,
    onDeleteDismissed: () -> Unit,
    onRetry: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val layout = rememberKabanLayout()
    val bottomPadding = LocalChromeBottomPadding.current

    Column(modifier = modifier.fillMaxSize()) {
        KabanTopBar(
            title = stringResource(R.string.categories_title),
            onBack = onBack,
            actions = {
                IconButton(onClick = {
                    val kind = (uiState as? UiState.Content)?.data?.selectedKind ?: CategoryKind.EXPENSE
                    onAddCategory(kind)
                }) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = stringResource(R.string.categories_add)
                    )
                }
            }
        )

        ContentContainer(layout = layout) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = 12.dp)
            ) {
                when (uiState) {
                    is UiState.Loading -> {
                        CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                    }
                    is UiState.Error -> {
                        ErrorState(
                            message = uiState.message.asString(),
                            onRetry = onRetry,
                            modifier = Modifier.align(Alignment.Center)
                        )
                    }
                    is UiState.Empty, is UiState.Content -> {
                        val content = (uiState as? UiState.Content)?.data
                        val categories = content?.categories ?: emptyList()
                        val selectedKind = content?.selectedKind ?: CategoryKind.EXPENSE

                        Column(modifier = Modifier.fillMaxSize()) {
                            Box(modifier = Modifier.padding(bottom = 12.dp)) {
                                SegmentedTypeSelector(
                                    options = listOf(
                                        SegmentOption(CategoryKind.EXPENSE, stringResource(R.string.categories_expense)),
                                        SegmentOption(CategoryKind.INCOME, stringResource(R.string.categories_income))
                                    ),
                                    selected = selectedKind,
                                    onSelect = onSelectKind
                                )
                            }

                            if (categories.isEmpty()) {
                                EmptyState(
                                    icon = Icons.Outlined.Category,
                                    title = stringResource(R.string.categories_empty_title),
                                    message = stringResource(R.string.categories_empty_message),
                                    actionLabel = stringResource(R.string.categories_add),
                                    onAction = { onAddCategory(selectedKind) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f)
                                )
                            } else {
                                LazyColumn(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .weight(1f),
                                    contentPadding = PaddingValues(bottom = bottomPadding),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    items(categories, key = { it.id }) { category ->
                                        CategoryRow(
                                            category = category,
                                            onClick = { onEditCategory(category.id) },
                                            onArchive = { onArchive(category) },
                                            onDelete = { onDeleteRequested(category.id) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                val deleteReq = (uiState as? UiState.Content)?.data?.deleteRequest
                if (deleteReq != null) {
                    DeleteCategoryDialog(
                        deleteRequest = deleteReq,
                        onConfirm = onDeleteConfirmed,
                        onDismiss = onDeleteDismissed
                    )
                }
            }
        }
    }
}

@Composable
fun CategoryRow(
    category: Category,
    onClick: () -> Unit,
    onArchive: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 1.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                CategoryIcon(
                    iconKey = category.iconKey,
                    colorArgb = category.colorArgb,
                    iconColorArgb = category.iconColorArgb,
                    size = 40.dp
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = category.name,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f, fill = false),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (category.systemKey != null) {
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                    if (category.isArchived) {
                        Text(
                            text = stringResource(R.string.categories_archived),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (category.systemKey == null) {
                Box {
                    IconButton(onClick = { menuExpanded = true }) {
                        Icon(
                            imageVector = Icons.Default.MoreVert,
                            contentDescription = null
                        )
                    }
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = {
                                Text(
                                    if (category.isArchived) stringResource(R.string.categories_unarchive)
                                    else stringResource(R.string.categories_archive)
                                )
                            },
                            onClick = {
                                menuExpanded = false
                                onArchive()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.categories_delete)) },
                            onClick = {
                                menuExpanded = false
                                onDelete()
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DeleteCategoryDialog(
    deleteRequest: DeleteRequest,
    onConfirm: (String, String?) -> Unit,
    onDismiss: () -> Unit
) {
    when (deleteRequest) {
        is DeleteRequest.Simple -> {
            ConfirmDialog(
                title = stringResource(R.string.categories_delete),
                message = "Are you sure you want to delete \"${deleteRequest.category.name}\"?",
                confirmLabel = stringResource(R.string.categories_delete),
                destructive = true,
                onConfirm = { onConfirm(deleteRequest.category.id, null) },
                onDismiss = onDismiss
            )
        }
        is DeleteRequest.NeedsReassign -> {
            var selectedTargetId by remember { mutableStateOf(deleteRequest.targets.firstOrNull()?.id) }
            val usage = deleteRequest.usage

            val message = buildString {
                if (usage.transactionCount > 0) {
                    append(stringResource(R.string.categories_move_message, usage.transactionCount))
                }
                if (usage.budgetCount > 0) {
                    if (isNotEmpty()) append("\n")
                    append(stringResource(R.string.categories_budgets_deleted, usage.budgetCount))
                }
            }

            AlertDialog(
                onDismissRequest = onDismiss,
                shape = MaterialTheme.shapes.large,
                title = { Text(stringResource(R.string.categories_delete)) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(message, style = MaterialTheme.typography.bodyMedium)
                        if (usage.transactionCount > 0 && deleteRequest.targets.isNotEmpty()) {
                            var expanded by remember { mutableStateOf(false) }
                            val targetName = deleteRequest.targets.find { it.id == selectedTargetId }?.name ?: "Select target"
                            Box {
                                OutlinedButton(onClick = { expanded = true }) {
                                    Text(targetName)
                                }
                                DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
                                    deleteRequest.targets.forEach { target ->
                                        DropdownMenuItem(
                                            text = { Text(target.name) },
                                            onClick = {
                                                selectedTargetId = target.id
                                                expanded = false
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                },
                confirmButton = {
                    KabanPrimaryButton(
                        text = stringResource(R.string.categories_move_and_delete),
                        onClick = { onConfirm(deleteRequest.category.id, selectedTargetId) }
                    )
                },
                dismissButton = {
                    KabanSecondaryButton(
                        text = stringResource(R.string.action_cancel),
                        onClick = onDismiss
                    )
                }
            )
        }
    }
}
