package com.aetherbyte.kaban.domain.money

data class CurrencyInfo(
    val code: String,
    val symbol: String,
    val fractionDigits: Int
)
