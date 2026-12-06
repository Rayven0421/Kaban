package com.aetherbyte.kaban.domain.money

import com.aetherbyte.kaban.domain.model.TransactionType
import java.math.BigDecimal
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

object MoneyFormatter {
    private val symbols = DecimalFormatSymbols(Locale.US)

    fun format(amountMinor: Long, currency: CurrencyInfo): String {
        val major = toMajor(amountMinor, currency)
        val pattern = getPattern(currency.fractionDigits)
        val df = DecimalFormat(pattern, symbols)
        return "${currency.symbol}${df.format(major)}"
    }

    fun formatSigned(amountMinor: Long, type: TransactionType, currency: CurrencyInfo): String {
        val formattedAmount = format(amountMinor, currency)
        return when (type) {
            TransactionType.INCOME -> "+$formattedAmount"
            TransactionType.EXPENSE -> "−$formattedAmount"
            TransactionType.SAVINGS_DEPOSIT,
            TransactionType.SAVINGS_WITHDRAWAL -> formattedAmount
        }
    }

    fun formatCompact(amountMinor: Long, currency: CurrencyInfo): String {
        val major = toMajor(amountMinor, currency).toDouble()
        val absMajor = kotlin.math.abs(major)
        val sign = if (major < 0) "−" else ""

        val compactStr = when {
            absMajor >= 1_000_000.0 -> {
                val millions = absMajor / 1_000_000.0
                formatCompactNumber(millions) + "M"
            }
            absMajor >= 1_000.0 -> {
                val thousands = absMajor / 1_000.0
                formatCompactNumber(thousands) + "K"
            }
            else -> {
                val df = DecimalFormat(getPattern(currency.fractionDigits), symbols)
                df.format(absMajor)
            }
        }
        return "$sign${currency.symbol}$compactStr"
    }

    private fun formatCompactNumber(value: Double): String {
        val rounded = BigDecimal(value).setScale(1, RoundingMode.HALF_UP).toDouble()
        return if (rounded % 1.0 == 0.0) {
            rounded.toInt().toString()
        } else {
            rounded.toString()
        }
    }

    fun toInputText(amountMinor: Long, currency: CurrencyInfo): String {
        val major = toMajor(amountMinor, currency)
        val df = DecimalFormat("0." + "0".repeat(currency.fractionDigits), symbols).apply {
            if (currency.fractionDigits == 0) applyPattern("0")
        }
        return df.format(major)
    }

    private fun toMajor(amountMinor: Long, currency: CurrencyInfo): BigDecimal {
        return BigDecimal.valueOf(amountMinor)
            .movePointLeft(currency.fractionDigits)
    }

    private fun getPattern(fractionDigits: Int): String {
        return if (fractionDigits > 0) {
            "#,##0." + "0".repeat(fractionDigits)
        } else {
            "#,##0"
        }
    }
}
