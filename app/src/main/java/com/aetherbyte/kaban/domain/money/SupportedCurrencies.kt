package com.aetherbyte.kaban.domain.money

object SupportedCurrencies {
    val PHP = CurrencyInfo("PHP", "₱", 2)
    val USD = CurrencyInfo("USD", "$", 2)
    val EUR = CurrencyInfo("EUR", "€", 2)
    val GBP = CurrencyInfo("GBP", "£", 2)
    val JPY = CurrencyInfo("JPY", "¥", 0)

    val all: List<CurrencyInfo> = listOf(PHP, USD, EUR, GBP, JPY)

    val default: CurrencyInfo = PHP

    fun byCode(code: String?): CurrencyInfo {
        return all.find { it.code.equals(code, ignoreCase = true) } ?: default
    }
}
