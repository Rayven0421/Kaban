package com.aetherbyte.kaban.core.format

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class NameFormatterTest {

    @Test
    fun firstNameCases() {
        assertEquals("Alex", NameFormatter.firstName("Alex Reyes"))
        assertEquals("alex", NameFormatter.firstName("  alex  "))
        assertEquals("Mary", NameFormatter.firstName("Mary Jane Watson"))
        assertEquals("Madonna", NameFormatter.firstName("Madonna"))

        assertNull(NameFormatter.firstName(""))
        assertNull(NameFormatter.firstName("   "))
        assertNull(NameFormatter.firstName(null))
    }
}
