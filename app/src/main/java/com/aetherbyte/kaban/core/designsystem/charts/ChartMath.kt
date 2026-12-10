package com.aetherbyte.kaban.core.designsystem.charts

import kotlin.math.floor
import kotlin.math.log10
import kotlin.math.pow

object ChartMath {
    fun niceMax(maxValue: Long): Long {
        if (maxValue <= 0) return 1L
        val maxDouble = maxValue.toDouble()
        val magnitude = 10.0.pow(floor(log10(maxDouble)))
        val normalized = maxDouble / magnitude
        val niceNormalized = when {
            normalized <= 1.0 -> 1.0
            normalized <= 2.0 -> 2.0
            normalized <= 5.0 -> 5.0
            else -> 10.0
        }
        return (niceNormalized * magnitude).toLong()
    }

    fun axisTicks(max: Long): List<Long> {
        val nice = niceMax(max)
        return listOf(0L, nice / 2L, nice)
    }
}
