package com.aetherbyte.kaban.feature.account

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.aetherbyte.kaban.R
import com.aetherbyte.kaban.core.designsystem.adaptive.rememberKabanLayout
import com.aetherbyte.kaban.core.designsystem.components.KabanCard
import com.aetherbyte.kaban.core.designsystem.components.KabanDestructiveButton
import com.aetherbyte.kaban.core.designsystem.components.KabanPrimaryButton
import com.aetherbyte.kaban.core.designsystem.components.KabanSecondaryButton
import com.aetherbyte.kaban.core.designsystem.components.KabanTextButton
import com.aetherbyte.kaban.core.designsystem.components.KabanTextField
import com.aetherbyte.kaban.core.designsystem.components.KabanTopBar
import com.aetherbyte.kaban.core.designsystem.components.SyncStatusChip
import com.aetherbyte.kaban.core.designsystem.theme.KabanTheme
import com.aetherbyte.kaban.data.cloud.UserAvatar
import com.aetherbyte.kaban.navigation.ContentContainer

@Composable
fun AccountScreen(
    onBack: () -> Unit,
    onNavigateToEmailAuth: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AccountViewModel = hiltViewModel(),
    welcomeViewModel: AuthWelcomeViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val welcomeUiState by welcomeViewModel.uiState.collectAsState()
    val context = LocalContext.current

    AccountContent(
        uiState = uiState,
        welcomeUiState = welcomeUiState,
        onSyncNowClick = viewModel::onSyncNowClick,
        onSignOutClick = viewModel::onSignOutClick,
        onConfirmSignOut = viewModel::onConfirmSignOut,
        onDismissSignOutDialog = viewModel::onDismissSignOutDialog,
        onDeleteAccountClick = viewModel::onDeleteAccountClick,
        onDeleteAccountTypedTextChange = viewModel::onDeleteAccountTypedTextChange,
        onConfirmDeleteAccount = viewModel::onConfirmDeleteAccount,
        onDismissDeleteAccountDialog = viewModel::onDismissDeleteAccountDialog,
        onEditNameClick = viewModel::onEditNameClick,
        onEditNameChange = viewModel::onEditNameChange,
        onSaveName = viewModel::onSaveName,
        onDismissEditNameDialog = viewModel::onDismissEditNameDialog,
        onGoogleClick = { welcomeViewModel.onGoogleClick(context) },
        onFacebookClick = { welcomeViewModel.onFacebookClick(context) },
        onEmailClick = { onNavigateToEmailAuth("sign_in") },
        onContinueWithoutAccount = welcomeViewModel::onContinueWithoutAccount,
        onBack = onBack,
        modifier = modifier,
    )
}

@Composable
fun AccountContent(
    uiState: AccountUiState,
    welcomeUiState: AuthWelcomeUiState,
    onSyncNowClick: () -> Unit,
    onSignOutClick: () -> Unit,
    onConfirmSignOut: (Boolean) -> Unit,
    onDismissSignOutDialog: () -> Unit,
    onDeleteAccountClick: () -> Unit,
    onDeleteAccountTypedTextChange: (String) -> Unit,
    onConfirmDeleteAccount: () -> Unit,
    onDismissDeleteAccountDialog: () -> Unit,
    onEditNameClick: () -> Unit,
    onEditNameChange: (String) -> Unit,
    onSaveName: () -> Unit,
    onDismissEditNameDialog: () -> Unit,
    onGoogleClick: () -> Unit,
    onFacebookClick: () -> Unit,
    onEmailClick: () -> Unit,
    onContinueWithoutAccount: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val layout = rememberKabanLayout()

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        if (uiState.isInitializing) {
            Column(modifier = Modifier.fillMaxSize()) {
                KabanTopBar(
                    title = stringResource(R.string.account_title),
                    onBack = onBack,
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }
        } else if (uiState.user == null) {
            // Signed out full screen login view
            Box(modifier = Modifier.fillMaxSize()) {
                AuthWelcomeContent(
                    uiState = welcomeUiState,
                    onGoogleClick = onGoogleClick,
                    onFacebookClick = onFacebookClick,
                    onEmailClick = onEmailClick,
                    onContinueWithoutAccount = onContinueWithoutAccount,
                    modifier = Modifier.fillMaxSize(),
                )
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .statusBarsPadding()
                        .padding(16.dp)
                        .align(Alignment.TopStart),
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = stringResource(R.string.action_back),
                        tint = MaterialTheme.colorScheme.onSurface,
                    )
                }
            }
        } else {
            Column(modifier = Modifier.fillMaxSize()) {
                KabanTopBar(
                    title = stringResource(R.string.account_title),
                    onBack = onBack,
                )

                // Signed in
                ContentContainer(
                    layout = layout,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .padding(KabanTheme.spacing.l),
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Spacer(modifier = Modifier.height(KabanTheme.spacing.s))

                        // User Profile Card
                        KabanCard(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(modifier = Modifier.fillMaxWidth()) {
                                IconButton(
                                    onClick = onEditNameClick,
                                    modifier = Modifier.align(Alignment.TopEnd),
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Edit,
                                        contentDescription = stringResource(R.string.account_edit_name_title),
                                        tint = MaterialTheme.colorScheme.primary,
                                    )
                                }

                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(KabanTheme.spacing.l),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    UserAvatar(
                                        photoUrl = uiState.user.photoUrl,
                                        name = uiState.displayName.ifBlank { uiState.user.email },
                                        size = 84.dp,
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .clickable(onClick = onEditNameClick),
                                    )

                                    Spacer(modifier = Modifier.height(KabanTheme.spacing.m))

                                    Text(
                                        text = uiState.displayName.ifBlank { stringResource(R.string.app_name) },
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        modifier = Modifier
                                            .clip(MaterialTheme.shapes.small)
                                            .clickable(onClick = onEditNameClick)
                                            .padding(horizontal = 8.dp, vertical = 2.dp),
                                    )

                                    if (!uiState.user.email.isNullOrBlank()) {
                                        Spacer(modifier = Modifier.height(KabanTheme.spacing.xs))
                                        Text(
                                            text = uiState.user.email,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(KabanTheme.spacing.m))

                                    val providerText = when {
                                        uiState.user.providerIds.contains("google.com") -> stringResource(R.string.account_signed_in_google)
                                        uiState.user.providerIds.contains("facebook.com") -> stringResource(R.string.account_signed_in_facebook)
                                        else -> stringResource(R.string.account_signed_in_email)
                                    }

                                    Surface(
                                        shape = MaterialTheme.shapes.small,
                                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f),
                                    ) {
                                        Text(
                                            text = providerText,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(KabanTheme.spacing.l))

                        // Cloud Sync Card
                        KabanCard(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(KabanTheme.spacing.l),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Text(
                                    text = stringResource(R.string.account_signed_out_note),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )

                                Spacer(modifier = Modifier.height(KabanTheme.spacing.m))

                                SyncStatusChip(
                                    status = uiState.syncStatus,
                                    onClick = onSyncNowClick,
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(KabanTheme.spacing.xl))

                        KabanSecondaryButton(
                            text = stringResource(R.string.account_sign_out_title),
                            onClick = onSignOutClick,
                            loading = uiState.isLoading,
                            modifier = Modifier.fillMaxWidth(),
                        )

                        Spacer(modifier = Modifier.height(KabanTheme.spacing.m))

                        KabanDestructiveButton(
                            text = stringResource(R.string.account_delete_title),
                            onClick = onDeleteAccountClick,
                            loading = uiState.isLoading,
                            modifier = Modifier.fillMaxWidth(),
                        )

                        Spacer(modifier = Modifier.height(KabanTheme.spacing.l))
                    }
                }
            }
        }
    }

    if (uiState.showSignOutDialog) {
        AlertDialog(
            onDismissRequest = onDismissSignOutDialog,
            title = {
                Text(
                    text = stringResource(R.string.account_sign_out_title),
                    style = MaterialTheme.typography.headlineSmall,
                )
            },
            text = {
                Column {
                    if (uiState.syncStatus.pendingCount > 0) {
                        Text(
                            text = stringResource(R.string.account_sign_out_pending_warning, uiState.syncStatus.pendingCount),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error,
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                    Text(
                        text = stringResource(R.string.account_sign_out_message),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    KabanSecondaryButton(
                        text = stringResource(R.string.account_sign_out_keep_data),
                        onClick = { onConfirmSignOut(false) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    KabanDestructiveButton(
                        text = stringResource(R.string.account_sign_out_remove_data),
                        onClick = { onConfirmSignOut(true) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {},
            dismissButton = {
                KabanTextButton(
                    text = stringResource(R.string.action_cancel),
                    onClick = onDismissSignOutDialog,
                )
            },
        )
    }

    if (uiState.showDeleteAccountDialog) {
        AlertDialog(
            onDismissRequest = onDismissDeleteAccountDialog,
            title = {
                Text(
                    text = stringResource(R.string.account_delete_title),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.error,
                )
            },
            text = {
                Column {
                    Text(
                        text = stringResource(R.string.account_delete_confirm_prompt),
                        style = MaterialTheme.typography.bodyMedium,
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = uiState.deleteAccountTypedText,
                        onValueChange = onDeleteAccountTypedTextChange,
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                KabanDestructiveButton(
                    text = stringResource(R.string.account_delete_title),
                    enabled = uiState.deleteAccountTypedText == "DELETE",
                    onClick = onConfirmDeleteAccount,
                )
            },
            dismissButton = {
                KabanTextButton(
                    text = stringResource(R.string.action_cancel),
                    onClick = onDismissDeleteAccountDialog,
                )
            },
        )
    }

    if (uiState.showEditNameDialog) {
        AlertDialog(
            onDismissRequest = onDismissEditNameDialog,
            title = {
                Text(
                    text = stringResource(R.string.account_edit_name_title),
                    style = MaterialTheme.typography.headlineSmall,
                )
            },
            text = {
                KabanTextField(
                    value = uiState.editNameValue,
                    onValueChange = onEditNameChange,
                    label = stringResource(R.string.auth_name),
                    maxLength = 60,
                )
            },
            confirmButton = {
                KabanPrimaryButton(
                    text = stringResource(R.string.action_save),
                    onClick = onSaveName,
                )
            },
            dismissButton = {
                KabanTextButton(
                    text = stringResource(R.string.action_cancel),
                    onClick = onDismissEditNameDialog,
                )
            },
        )
    }
}
