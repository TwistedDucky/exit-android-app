package com.exitcreations.exit.core.network

import org.junit.Assert.assertEquals
import org.junit.Test

class MediaUrlTest {
    @Test
    fun `normalize missing slash`() {
        val input = "http://192.168.0.10:9000tourism/thumbnails/abc.jpg"
        val expected = "http://192.168.0.10:9000/tourism/thumbnails/abc.jpg"
        assertEquals(expected, MediaUrl.normalize(input))
    }

    @Test
    fun `normalize already correct`() {
        val input = "http://192.168.0.10:9000/tourism/thumbnails/abc.jpg"
        val expected = "http://192.168.0.10:9000/tourism/thumbnails/abc.jpg"
        assertEquals(expected, MediaUrl.normalize(input))
    }
}
