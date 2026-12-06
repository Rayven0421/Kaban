package com.aetherbyte.kaban.core.designsystem.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.progressBarRangeInfo
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.aetherbyte.kaban.core.designsystem.theme.KabanTheme
import com.aetherbyte.kaban.core.designsystem.theme.PillShape
import kotlin.math.min

enum class MeterState {
    NORMAL,
    WARNING,
    OVER,
    SAVINGS,
    COMPLETE
}

fun meterStateFor(fractionUsed: Double): MeterState {
    return when {
        fractionUsed > 1.0 -> MeterState.OVER
        fractionUsed >= 0.8 -> MeterState.WARNING
        else -> MeterState.NORMAL
    }
}

@Composable
fun BudgetMeter(
    fractionUsed: Double,
    elapsedFraction: Double?,
    state: MeterState,
    description: String,
    modifier: Modifier = Modifier
) {
    val targetFill = min(fractionUsed, 1.0).toFloat()
    val isInspection = LocalInspectionMode.current
    val animatedFill = if (isInspection) {
        targetFill
    } else {
        val anim by animateFloatAsState(
            targetValue = targetFill,
            animationSpec = tween(durationMillis = 400),
            label = "BudgetMeterFill"
        )
        anim
    }

    val fillColor = when (state) {
        MeterState.NORMAL -> MaterialTheme.colorScheme.primary
        MeterState.WARNING -> KabanTheme.colors.warning
        MeterState.OVER -> MaterialTheme.colorScheme.error
        MeterState.SAVINGS,
        MeterState.COMPLETE -> KabanTheme.colors.savings
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(12.dp)
            .clip(PillShape)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .semantics {
                contentDescription = description
                progressBarRangeInfo = ProgressBarRangeInfo(fractionUsed.toFloat(), 0f..2f)
            }
    ) {
        // Fill bar
        Box(
            modifier = Modifier
                .fillMaxWidth(animatedFill)
                .fillMaxHeight()
                .clip(PillShape)
                .background(fillColor)
        )

        // Pace tick if elapsedFraction != null
        if (elapsedFraction != null) {
            val tickPosition = min(elapsedFraction, 1.0).toFloat()
            Box(
                modifier = Modifier
                    .fillMaxWidth(tickPosition)
                    .fillMaxHeight()
            ) {
                Box(
                    modifier = Modifier
                        .align(Alignment.CenterEnd)
                        .width(2.dp)
                        .height(20.dp)
                        .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                )
            }
        }
    }
}
