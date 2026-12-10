package com.aetherbyte.kaban.feature.settings

import androidx.biometric.BiometricManager
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Fingerprint
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.aetherbyte.kaban.R
import com.aetherbyte.kaban.core.designsystem.adaptive.rememberKabanLayout
import com.aetherbyte.kaban.core.designsystem.components.KabanPrimaryButton
import com.aetherbyte.kaban.core.designsystem.components.KabanTextButton
import com.aetherbyte.kaban.core.designsystem.components.KabanTextField
import com.aetherbyte.kaban.core.designsystem.components.KabanTopBar
import com.aetherbyte.kaban.core.designsystem.components.SegmentOption
import com.aetherbyte.kaban.core.designsystem.components.SegmentedTypeSelector
import com.aetherbyte.kaban.domain.model.ThemeMode
import com.aetherbyte.kaban.navigation.ContentContainer
import com.aetherbyte.kaban.navigation.LocalChromeBottomPadding

@Composable
fun SettingsScreen(
    uiState: SettingsUiState,
    onThemeSelected: (ThemeMode) -> Unit,
    onBiometricToggled: (Boolean) -> Unit,
    onNavigateToAccount: () -> Unit,
    onEditNameClick: () -> Unit,
    onEditNameChange: (String) -> Unit,
    onSaveName: () -> Unit,
    onDismissEditNameDialog: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val layout = rememberKabanLayout()
    val bottomPadding = LocalChromeBottomPadding.current
    val context = LocalContext.current

    val isBiometricSupported = remember(context) {
        val manager = BiometricManager.from(context)
        val result = manager.canAuthenticate(
            BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.BIOMETRIC_WEAK,
        )
        result == BiometricManager.BIOMETRIC_SUCCESS
    }

    Column(modifier = modifier.fillMaxSize()) {
        KabanTopBar(
            title = stringResource(R.string.settings_title),
            onBack = onBack,
        )
        ContentContainer(layout = layout) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .padding(bottom = bottomPadding),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Account & Cloud Sync Section
                SettingsCard(
                    title = stringResource(R.string.settings_account_title),
                    icon = Icons.Default.CloudSync,
                    onClick = onNavigateToAccount,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (uiState.signedInUserEmail != null) {
                                    uiState.signedInUserEmail
                                } else {
                                    stringResource(R.string.settings_account_desc_signed_out)
                                },
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                }

                // Your Name Section
                SettingsCard(
                    title = stringResource(R.string.settings_your_name),
                    icon = Icons.Default.Person,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Text(
                            text = uiState.displayName.ifBlank { stringResource(R.string.app_name) },
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium,
                            modifier = Modifier.weight(1f),
                        )
                        IconButton(onClick = onEditNameClick) {
                            Icon(
                                imageVector = Icons.Outlined.Edit,
                                contentDescription = stringResource(R.string.action_edit),
                                tint = MaterialTheme.colorScheme.primary,
                            )
                        }
                    }
                }

                // Appearance Section
                SettingsCard(
                    title = stringResource(R.string.settings_appearance),
                    icon = Icons.Outlined.Palette,
                ) {
                    val themeOptions = listOf(
                        SegmentOption(ThemeMode.SYSTEM, stringResource(R.string.settings_theme_system)),
                        SegmentOption(ThemeMode.LIGHT, stringResource(R.string.settings_theme_light)),
                        SegmentOption(ThemeMode.DARK, stringResource(R.string.settings_theme_dark)),
                    )
                    SegmentedTypeSelector(
                        options = themeOptions,
                        selected = uiState.themeMode,
                        onSelect = onThemeSelected,
                        modifier = Modifier.padding(top = 8.dp),
                    )
                }

                // Security Section
                SettingsCard(
                    title = stringResource(R.string.settings_security),
                    icon = Icons.Outlined.Fingerprint,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(R.string.settings_biometric_title),
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Medium,
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (isBiometricSupported) {
                                    stringResource(R.string.settings_biometric_desc)
                                } else {
                                    stringResource(R.string.settings_biometric_unavailable)
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Switch(
                            checked = uiState.biometricEnabled && isBiometricSupported,
                            onCheckedChange = onBiometricToggled,
                            enabled = isBiometricSupported,
                        )
                    }
                }

                // Currency Section
                SettingsCard(
                    title = stringResource(R.string.settings_currency),
                    icon = Icons.Outlined.Payments,
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = stringResource(
                                    R.string.settings_currency_format,
                                    uiState.currencyCode,
                                    uiState.currencySymbol,
                                ),
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Medium,
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = stringResource(R.string.settings_currency_note),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                        Surface(
                            shape = com.aetherbyte.kaban.core.designsystem.theme.PillShape,
                            color = MaterialTheme.colorScheme.primaryContainer,
                        ) {
                            Text(
                                text = uiState.currencySymbol,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp),
                            )
                        }
                    }
                }
            }
        }
    }

    if (uiState.showEditNameDialog) {
        AlertDialog(
            onDismissRequest = onDismissEditNameDialog,
            title = {
                Text(
                    text = stringResource(R.string.settings_your_name),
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

@Composable
private fun SettingsCard(
    title: String,
    icon: ImageVector,
    onClick: (() -> Unit)? = null,
    content: @Composable () -> Unit,
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .let { if (onClick != null) it.clickable(onClick = onClick) else it },
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 12.dp),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(22.dp),
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            content()
        }
    }
}
