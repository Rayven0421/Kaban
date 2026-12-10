package com.aetherbyte.kaban.feature.account

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Error
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.aetherbyte.kaban.R
import com.aetherbyte.kaban.core.designsystem.adaptive.rememberKabanLayout
import com.aetherbyte.kaban.core.designsystem.asString
import com.aetherbyte.kaban.core.designsystem.components.KabanPrimaryButton
import com.aetherbyte.kaban.core.designsystem.components.KabanTextButton
import com.aetherbyte.kaban.core.designsystem.components.KabanTextField
import com.aetherbyte.kaban.core.designsystem.components.KabanTopBar
import com.aetherbyte.kaban.core.designsystem.components.PasswordField
import com.aetherbyte.kaban.core.designsystem.components.SegmentOption
import com.aetherbyte.kaban.core.designsystem.components.SegmentedTypeSelector
import com.aetherbyte.kaban.core.designsystem.components.SocialProvider
import com.aetherbyte.kaban.core.designsystem.components.SocialSignInButton
import com.aetherbyte.kaban.core.designsystem.theme.KabanTheme
import com.aetherbyte.kaban.navigation.ContentContainer

@Composable
fun EmailAuthScreen(
    onBack: () -> Unit,
    onSuccess: () -> Unit,
    onGoogleClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EmailAuthViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(uiState.isSuccess) {
        if (uiState.isSuccess) {
            onSuccess()
        }
    }

    EmailAuthContent(
        uiState = uiState,
        onTabSelect = viewModel::onTabSelect,
        onNameChange = viewModel::onNameChange,
        onEmailChange = viewModel::onEmailChange,
        onPasswordChange = viewModel::onPasswordChange,
        onSubmit = viewModel::onSubmit,
        onGoogleClick = onGoogleClick,
        onForgotPasswordClick = viewModel::onForgotPasswordClick,
        onSendResetLink = viewModel::onSendResetLink,
        onForgotPasswordEmailChange = viewModel::onForgotPasswordEmailChange,
        onDismissForgotPasswordDialog = viewModel::onDismissForgotPasswordDialog,
        onDismissError = viewModel::onDismissError,
        onBack = onBack,
        modifier = modifier,
    )
}

@Composable
fun EmailAuthContent(
    uiState: EmailAuthUiState,
    onTabSelect: (EmailAuthTab) -> Unit,
    onNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onSubmit: () -> Unit,
    onGoogleClick: () -> Unit,
    onForgotPasswordClick: () -> Unit,
    onSendResetLink: () -> Unit,
    onForgotPasswordEmailChange: (String) -> Unit,
    onDismissForgotPasswordDialog: () -> Unit,
    onDismissError: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val layout = rememberKabanLayout()

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            KabanTopBar(
                title = if (uiState.selectedTab == EmailAuthTab.SIGN_IN) {
                    stringResource(R.string.auth_tab_sign_in)
                } else {
                    stringResource(R.string.auth_tab_register)
                },
                onBack = onBack,
            )

            ContentContainer(
                layout = layout,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = KabanTheme.spacing.l),
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    SegmentedTypeSelector(
                        options = listOf(
                            SegmentOption(EmailAuthTab.SIGN_IN, stringResource(R.string.auth_tab_sign_in)),
                            SegmentOption(EmailAuthTab.REGISTER, stringResource(R.string.auth_tab_register)),
                        ),
                        selected = uiState.selectedTab,
                        onSelect = onTabSelect,
                    )

                    Spacer(modifier = Modifier.height(KabanTheme.spacing.xl))

                    if (uiState.generalError != null) {
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = KabanTheme.spacing.m),
                        ) {
                            Column(modifier = Modifier.padding(KabanTheme.spacing.m)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.Error,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.error,
                                    )
                                    Spacer(modifier = Modifier.width(KabanTheme.spacing.s))
                                    Text(
                                        text = uiState.generalError.asString(),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onErrorContainer,
                                    )
                                }
                            }
                        }
                    }

                    if (uiState.selectedTab == EmailAuthTab.REGISTER) {
                        KabanTextField(
                            value = uiState.name,
                            onValueChange = onNameChange,
                            label = stringResource(R.string.auth_name),
                            error = uiState.nameError,
                            maxLength = 60,
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Spacer(modifier = Modifier.height(KabanTheme.spacing.m))
                    }

                    KabanTextField(
                        value = uiState.email,
                        onValueChange = onEmailChange,
                        label = stringResource(R.string.auth_email),
                        error = uiState.emailError,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Spacer(modifier = Modifier.height(KabanTheme.spacing.m))

                    PasswordField(
                        value = uiState.password,
                        onValueChange = onPasswordChange,
                        label = stringResource(R.string.auth_password),
                        error = uiState.passwordError,
                        imeAction = ImeAction.Done,
                        keyboardActions = KeyboardActions(onDone = { onSubmit() }),
                        modifier = Modifier.fillMaxWidth(),
                    )

                    if (uiState.selectedTab == EmailAuthTab.SIGN_IN) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End,
                        ) {
                            KabanTextButton(
                                text = stringResource(R.string.auth_forgot),
                                onClick = onForgotPasswordClick,
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(KabanTheme.spacing.l))

                    KabanPrimaryButton(
                        text = if (uiState.selectedTab == EmailAuthTab.SIGN_IN) {
                            stringResource(R.string.auth_submit_sign_in)
                        } else {
                            stringResource(R.string.auth_submit_register)
                        },
                        onClick = onSubmit,
                        loading = uiState.isLoading,
                        modifier = Modifier.fillMaxWidth(),
                    )

                    Spacer(modifier = Modifier.height(KabanTheme.spacing.xl))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        HorizontalDivider(modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.outline)
                        Text(
                            text = stringResource(R.string.auth_or),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = KabanTheme.spacing.m),
                        )
                        HorizontalDivider(modifier = Modifier.weight(1f), color = MaterialTheme.colorScheme.outline)
                    }

                    Spacer(modifier = Modifier.height(KabanTheme.spacing.xl))

                    SocialSignInButton(
                        provider = SocialProvider.GOOGLE,
                        onClick = onGoogleClick,
                        loading = uiState.isLoading,
                    )
                }
            }
        }
    }

    if (uiState.showForgotPasswordDialog) {
        AlertDialog(
            onDismissRequest = onDismissForgotPasswordDialog,
            shape = MaterialTheme.shapes.large,
            modifier = Modifier.widthIn(max = 560.dp),
            title = {
                Text(
                    text = stringResource(R.string.auth_forgot_title),
                    style = MaterialTheme.typography.headlineSmall,
                )
            },
            text = {
                Column {
                    KabanTextField(
                        value = uiState.forgotPasswordEmail,
                        onValueChange = onForgotPasswordEmailChange,
                        label = stringResource(R.string.auth_email),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            },
            confirmButton = {
                KabanPrimaryButton(
                    text = stringResource(R.string.auth_send_reset),
                    onClick = onSendResetLink,
                )
            },
            dismissButton = {
                KabanTextButton(
                    text = stringResource(R.string.action_cancel),
                    onClick = onDismissForgotPasswordDialog,
                )
            },
        )
    }
}
