package com.aetherbyte.kaban.domain.money

import com.aetherbyte.kaban.core.common.ValidationError
import com.aetherbyte.kaban.domain.validation.ValidationLimits
import java.math.BigDecimal
import java.math.RoundingMode

sealed interface MoneyParseResult {
    data class Success(val amountMinor: Long) : MoneyParseResult
    data class Failure(val error: ValidationError) : MoneyParseResult
}

object MoneyParser {
    fun parse(text: String?, currency: CurrencyInfo): MoneyParseResult {
        if (text.isNullOrBlank()) {
            return MoneyParseResult.Failure(ValidationError.AMOUNT_REQUIRED)
        }
        val trimmed = text.trim()
        val normalized = trimmed.replace(",", "")
        val decimalCount = normalized.count { it == '.' }
        if (decimalCount > 1 || !normalized.all { it.isDigit() || it == '.' }) {
            return MoneyParseResult.Failure(ValidationError.AMOUNT_INVALID_FORMAT)
        }
        val bd = try {
            BigDecimal(normalized)
        } catch (e: NumberFormatException) {
            return MoneyParseResult.Failure(ValidationError.AMOUNT_INVALID_FORMAT)
        }

        if (bd <= BigDecimal.ZERO) {
            return MoneyParseResult.Failure(ValidationError.AMOUNT_NOT_POSITIVE)
        }

        val scale = bd.scale()
        if (scale > currency.fractionDigits) {
            val scaled = bd.setScale(currency.fractionDigits, RoundingMode.DOWN)
            val difference = bd.subtract(scaled)
            if (difference.compareTo(BigDecimal.ZERO) != 0) {
                return MoneyParseResult.Failure(ValidationError.AMOUNT_TOO_MANY_DECIMALS)
            }
        }

        val minorUnits = bd.movePointRight(currency.fractionDigits).setScale(0, RoundingMode.HALF_UP)
        val maxMinor = ValidationLimits.maxAmountMinor(currency)
        if (minorUnits > BigDecimal.valueOf(maxMinor) || minorUnits > BigDecimal.valueOf(Long.MAX_VALUE)) {
            return MoneyParseResult.Failure(ValidationError.AMOUNT_TOO_LARGE)
        }

        return MoneyParseResult.Success(minorUnits.toLong())
    }
}
