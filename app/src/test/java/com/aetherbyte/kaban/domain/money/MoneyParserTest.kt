package com.aetherbyte.kaban.domain.money

import com.aetherbyte.kaban.core.common.ValidationError
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MoneyParserTest {

    @Test
    fun parse_validAmount_returnsSuccess() {
        val result = MoneyParser.parse("150.50", SupportedCurrencies.PHP)
        assertTrue(result is MoneyParseResult.Success)
        assertEquals(15050L, (result as MoneyParseResult.Success).amountMinor)
    }

    @Test
    fun parse_blank_returnsRequiredError() {
        val result = MoneyParser.parse("   ", SupportedCurrencies.PHP)
        assertTrue(result is MoneyParseResult.Failure)
        assertEquals(ValidationError.AMOUNT_REQUIRED, (result as MoneyParseResult.Failure).error)
    }

    @Test
    fun parse_invalidFormat_returnsFormatError() {
        val result = MoneyParser.parse("150.50.00", SupportedCurrencies.PHP)
        assertTrue(result is MoneyParseResult.Failure)
        assertEquals(ValidationError.AMOUNT_INVALID_FORMAT, (result as MoneyParseResult.Failure).error)
    }

    @Test
    fun parse_zeroOrNegative_returnsNotPositiveError() {
        val result = MoneyParser.parse("0.00", SupportedCurrencies.PHP)
        assertTrue(result is MoneyParseResult.Failure)
        assertEquals(ValidationError.AMOUNT_NOT_POSITIVE, (result as MoneyParseResult.Failure).error)
    }

    @Test
    fun parse_tooManyDecimals_returnsTooManyDecimalsError() {
        val result = MoneyParser.parse("150.555", SupportedCurrencies.PHP)
        assertTrue(result is MoneyParseResult.Failure)
        assertEquals(ValidationError.AMOUNT_TOO_MANY_DECIMALS, (result as MoneyParseResult.Failure).error)
    }

    @Test
    fun parse_tooLarge_returnsTooLargeError() {
        val result = MoneyParser.parse("10000001.00", SupportedCurrencies.PHP)
        assertTrue(result is MoneyParseResult.Failure)
        assertEquals(ValidationError.AMOUNT_TOO_LARGE, (result as MoneyParseResult.Failure).error)
    }
}
