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
}
