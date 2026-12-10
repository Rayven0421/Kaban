package com.aetherbyte.kaban.domain.validation

import com.aetherbyte.kaban.domain.money.CurrencyInfo
import java.math.BigDecimal

object ValidationLimits {
    const val MAX_AMOUNT_MAJOR: Long = 10_000_000L
    const val DESCRIPTION_MAX: Int = 200
    const val NOTE_MAX: Int = 1000
    const val CATEGORY_NAME_MAX: Int = 40
    const val GOAL_NAME_MAX: Int = 60
    const val GOAL_DESCRIPTION_MAX: Int = 200
    const val JOURNAL_TITLE_MAX: Int = 80
    const val JOURNAL_BODY_MAX: Int = 5000

    fun maxAmountMinor(currency: CurrencyInfo): Long {
        return BigDecimal.valueOf(MAX_AMOUNT_MAJOR)
            .multiply(BigDecimal.TEN.pow(currency.fractionDigits))
            .toLong()
    }
}
