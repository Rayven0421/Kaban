package com.aetherbyte.kaban.core.designsystem.components

import org.junit.Assert.assertEquals
import org.junit.Test

class CalculatorTest {

    @Test
    fun evaluateMathExpression_addition() {
        assertEquals("75", evaluateMathExpression("50+25"))
        assertEquals("175.5", evaluateMathExpression("150.50 + 25"))
    }

    @Test
    fun evaluateMathExpression_subtraction() {
        assertEquals("75", evaluateMathExpression("100−25"))
    }

    @Test
    fun evaluateMathExpression_multiplication_and_division() {
        assertEquals("250", evaluateMathExpression("100 × 2.5"))
        assertEquals("25", evaluateMathExpression("100 ÷ 4"))
    }

    @Test
    fun evaluateMathExpression_emptyOrBlank_returnsEmpty() {
        assertEquals("", evaluateMathExpression(""))
        assertEquals("", evaluateMathExpression("   "))
    }

    @Test
    fun evaluateMathExpression_roundsDecimalsToMaxTwoPlaces() {
        assertEquals("3.33", evaluateMathExpression("10 ÷ 3"))
        assertEquals("33.33", evaluateMathExpression("100 ÷ 3"))
        assertEquals("1.67", evaluateMathExpression("10 ÷ 6"))
        assertEquals("0.3", evaluateMathExpression("0.1 + 0.2"))
    }

    @Test
    fun evaluateMathExpression_handlesTrailingOperatorsAndDots() {
        assertEquals("75", evaluateMathExpression("50+25+"))
        assertEquals("10", evaluateMathExpression("10."))
        assertEquals("100", evaluateMathExpression("100×"))
    }

    @Test
    fun appendDot_preventsMultipleDotsInOperand() {
        assertEquals("12.3", appendDot("12.3"))
        assertEquals("0.", appendDot(""))
        assertEquals("5+0.", appendDot("5+"))
        assertEquals("5+2.5", appendDot("5+2.5"))
    }

    @Test
    fun evaluateMathExpression_negativeNumbers() {
        assertEquals("3", evaluateMathExpression("−5+8"))
        assertEquals("3", evaluateMathExpression("-5+8"))
        assertEquals("2", evaluateMathExpression("-5+7"))
        assertEquals("-15", evaluateMathExpression("-5 × 3"))
        assertEquals("-50", evaluateMathExpression("10 × -5"))
        assertEquals("-5", evaluateMathExpression("10 − 15"))
    }

    @Test
    fun appendOperator_replacesPreviousOperator() {
        assertEquals("50×", appendOperator("50+", "×"))
        assertEquals("50÷", appendOperator("50×", "÷"))
        assertEquals("50+", appendOperator("50.", "+"))
        assertEquals("", appendOperator("", "×"))
        assertEquals("−", appendOperator("", "−"))
        assertEquals("10×−", appendOperator("10×", "−"))
    }

    @Test
    fun appendDigit_replacesLeadingZero() {
        assertEquals("5", appendDigit("0", "5"))
        assertEquals("10+5", appendDigit("10+0", "5"))
        assertEquals("0.5", appendDigit("0.", "5"))
    }
}
