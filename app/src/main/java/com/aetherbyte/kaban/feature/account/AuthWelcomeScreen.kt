package com.aetherbyte.kaban.feature.account

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Error
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.Image
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.aetherbyte.kaban.R
import com.aetherbyte.kaban.core.common.FeatureFlags
import com.aetherbyte.kaban.core.common.UiText
import com.aetherbyte.kaban.core.designsystem.adaptive.LayoutHeight
import com.aetherbyte.kaban.core.designsystem.adaptive.rememberKabanLayout
import com.aetherbyte.kaban.core.designsystem.asString
import com.aetherbyte.kaban.core.designsystem.components.KabanPrimaryButton
import com.aetherbyte.kaban.core.designsystem.components.KabanTextButton
import com.aetherbyte.kaban.core.designsystem.components.SocialProvider
import com.aetherbyte.kaban.core.designsystem.components.SocialSignInButton
import com.aetherbyte.kaban.core.designsystem.theme.KabanTheme

@Composable
fun AuthWelcomeScreen(
    onNavigateToEmailAuth: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: AuthWelcomeViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    AuthWelcomeContent(
        uiState = uiState,
        onGoogleClick = { viewModel.onGoogleClick(context) },
        onFacebookClick = { viewModel.onFacebookClick(context) },
        onEmailClick = { onNavigateToEmailAuth("sign_in") },
        onContinueWithoutAccount = viewModel::onContinueWithoutAccount,
        modifier = modifier,
    )
}

@Composable
fun AuthWelcomeContent(
    uiState: AuthWelcomeUiState,
    onGoogleClick: () -> Unit,
    onFacebookClick: () -> Unit,
    onEmailClick: () -> Unit,
    onContinueWithoutAccount: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val layout = rememberKabanLayout()
    val scrollState = rememberScrollState()

    Surface(
        modifier = modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background,
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(KabanTheme.spacing.l),
            contentAlignment = Alignment.Center,
        ) {
            val contentColumn = @Composable { modifierInner: Modifier ->
                Column(
                    modifier = modifierInner
                        .verticalScroll(scrollState)
                        .widthIn(max = 400.dp)
                        .padding(vertical = KabanTheme.spacing.xl),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center,
                ) {
                    // Brand block with soft heroGlow radial
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.size(96.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(96.dp)
                                .background(KabanTheme.colors.heroGlow, shape = MaterialTheme.shapes.extraLarge),
                        )
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .clip(MaterialTheme.shapes.large),
                            contentAlignment = Alignment.Center,
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_launcher_background),
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize(),
                            )
                            Image(
                                painter = painterResource(id = R.drawable.ic_launcher_foreground),
                                contentDescription = null,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(KabanTheme.spacing.m))

                    Text(
                        text = stringResource(R.string.app_name),
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )

                    Spacer(modifier = Modifier.height(KabanTheme.spacing.xs))

                    Text(
                        text = stringResource(R.string.auth_welcome_tagline),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )

                    Spacer(modifier = Modifier.height(KabanTheme.spacing.xl))

                    // Value line
                    Text(
                        text = stringResource(R.string.auth_welcome_value),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )

                    Spacer(modifier = Modifier.height(KabanTheme.spacing.xl))

                    if (!uiState.cloudAvailable) {
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = KabanTheme.spacing.m),
                        ) {
                            Row(
                                modifier = Modifier.padding(KabanTheme.spacing.m),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Error,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error,
                                )
                                Spacer(modifier = Modifier.width(KabanTheme.spacing.s))
                                Text(
                                    text = stringResource(R.string.auth_unavailable),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                )
                            }
                        }
                    }

                    if (uiState.error != null) {
                        Surface(
                            color = MaterialTheme.colorScheme.errorContainer,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = KabanTheme.spacing.m),
                        ) {
                            Row(
                                modifier = Modifier.padding(KabanTheme.spacing.m),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Error,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error,
                                )
                                Spacer(modifier = Modifier.width(KabanTheme.spacing.s))
                                Text(
                                    text = uiState.error.asString(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                )
                            }
                        }
                    }

                    // Buttons (12 dp gaps)
                    SocialSignInButton(
                        provider = SocialProvider.GOOGLE,
                        onClick = onGoogleClick,
                        loading = uiState.isLoading,
                        enabled = uiState.cloudAvailable,
                    )

                    if (FeatureFlags.FACEBOOK_LOGIN) {
                        Spacer(modifier = Modifier.height(12.dp))
                        SocialSignInButton(
                            provider = SocialProvider.FACEBOOK,
                            onClick = onFacebookClick,
                            loading = uiState.isLoading,
                            enabled = uiState.cloudAvailable,
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    KabanPrimaryButton(
                        text = stringResource(R.string.auth_continue_email),
                        onClick = onEmailClick,
                        loading = uiState.isLoading,
                    )

                    Spacer(modifier = Modifier.height(KabanTheme.spacing.l))

                    // Divider with "or"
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

                    Spacer(modifier = Modifier.height(KabanTheme.spacing.l))

                    // Skip
                    KabanTextButton(
                        text = stringResource(R.string.auth_continue_without),
                        onClick = onContinueWithoutAccount,
                    )

                    Spacer(modifier = Modifier.height(KabanTheme.spacing.l))

                    // Footnote
                    Text(
                        text = stringResource(R.string.auth_footnote),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                }
            }

            if (layout.widthClass == com.aetherbyte.kaban.core.designsystem.adaptive.LayoutWidth.COMPACT ||
                layout.heightClass == LayoutHeight.COMPACT
            ) {
                contentColumn(Modifier.fillMaxSize())
            } else {
                Surface(
                    modifier = Modifier
                        .widthIn(max = 480.dp)
                        .clip(MaterialTheme.shapes.extraLarge),
                    color = MaterialTheme.colorScheme.surface,
                    shape = MaterialTheme.shapes.extraLarge,
                    tonalElevation = 2.dp,
                ) {
                    contentColumn(Modifier.padding(32.dp))
                }
            }
        }
    }
}
