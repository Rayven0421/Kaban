package com.aetherbyte.kaban.core.designsystem.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.aetherbyte.kaban.R
import com.aetherbyte.kaban.core.designsystem.theme.GoogleDarkBorder
import com.aetherbyte.kaban.core.designsystem.theme.GoogleDarkContainer
import com.aetherbyte.kaban.core.designsystem.theme.GoogleDarkLabel
import com.aetherbyte.kaban.core.designsystem.theme.GoogleLightBorder
import com.aetherbyte.kaban.core.designsystem.theme.GoogleLightContainer
import com.aetherbyte.kaban.core.designsystem.theme.GoogleLightLabel
import com.aetherbyte.kaban.core.designsystem.theme.PillShape

enum class SocialProvider {
    GOOGLE,
    FACEBOOK,
}

@Composable
fun SocialSignInButton(
    provider: SocialProvider,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    loading: Boolean = false,
    enabled: Boolean = true,
) {
    val isDark = isSystemInDarkTheme()
    val containerColor = if (isDark) GoogleDarkContainer else GoogleLightContainer
    val borderColor = if (isDark) GoogleDarkBorder else GoogleLightBorder
    val labelColor = if (isDark) GoogleDarkLabel else GoogleLightLabel

    val label = when (provider) {
        SocialProvider.GOOGLE -> stringResource(R.string.auth_continue_google)
        SocialProvider.FACEBOOK -> stringResource(R.string.auth_continue_facebook)
    }

    val logoRes = when (provider) {
        SocialProvider.GOOGLE -> R.drawable.ic_google_logo
        SocialProvider.FACEBOOK -> R.drawable.ic_facebook_logo
    }

    Button(
        onClick = onClick,
        enabled = enabled && !loading,
        shape = PillShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = labelColor,
            disabledContainerColor = containerColor.copy(alpha = 0.38f),
            disabledContentColor = labelColor.copy(alpha = 0.38f),
        ),
        border = BorderStroke(1.dp, if (enabled && !loading) borderColor else borderColor.copy(alpha = 0.38f)),
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = 400.dp)
            .height(48.dp)
            .testTag("social_button_${provider.name.lowercase()}")
            .semantics {
                contentDescription = label
            },
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
            modifier = Modifier.padding(horizontal = 16.dp),
        ) {
            if (loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = labelColor,
                )
            } else {
                Image(
                    painter = painterResource(logoRes),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = labelColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
