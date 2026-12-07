package com.aetherbyte.kaban.feature.dashboard.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.aetherbyte.kaban.core.designsystem.components.KabanCard
import com.aetherbyte.kaban.core.designsystem.components.ShimmerBox
import com.aetherbyte.kaban.core.designsystem.theme.KabanTheme

@Composable
fun DashboardSkeleton(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(KabanTheme.spacing.l)
    ) {
        KabanCard(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(KabanTheme.spacing.l)) {
                ShimmerBox(modifier = Modifier.fillMaxWidth(0.4f).height(20.dp))
                Spacer(modifier = Modifier.height(KabanTheme.spacing.s))
                ShimmerBox(modifier = Modifier.fillMaxWidth(0.7f).height(36.dp))
                Spacer(modifier = Modifier.height(KabanTheme.spacing.s))
                ShimmerBox(modifier = Modifier.fillMaxWidth(0.5f).height(16.dp))
            }
        }
        Spacer(modifier = Modifier.height(KabanTheme.spacing.l))
        ShimmerBox(modifier = Modifier.fillMaxWidth().height(120.dp))
        Spacer(modifier = Modifier.height(KabanTheme.spacing.l))
        ShimmerBox(modifier = Modifier.fillMaxWidth().height(200.dp))
    }
}
