package com.exitcreations.exit.core.model

import org.junit.Assert.assertEquals
import org.junit.Test

class PhoneFormatterTest {

    @Test
    fun toApi_stripsCountryCodeAndFormatting() {
        assertEquals("9876543210", PhoneFormatter.toApi("+91 98765 43210"))
        assertEquals("9876543210", PhoneFormatter.toApi("+919876543210"))
        assertEquals("9876543210", PhoneFormatter.toApi("9876543210"))
        assertEquals("9876543210", PhoneFormatter.toApi("09876543210"))
    }

    @Test
    fun toDisplay_formatsTenDigits() {
        assertEquals("+91 98765 43210", PhoneFormatter.toDisplay("9876543210"))
        assertEquals("+91 98765 43210", PhoneFormatter.toDisplay("+919876543210"))
    }
}
