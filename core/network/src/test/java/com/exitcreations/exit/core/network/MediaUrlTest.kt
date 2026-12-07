package com.exitcreations.exit.core.network

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class MediaUrlTest {
    @Test
    fun `normalize missing slash`() {
        val input = "http://example.com:9000tourism/thumbnails/abc.jpg"
        val expected = "http://example.com:9000/tourism/thumbnails/abc.jpg"
        assertEquals(expected, MediaUrl.normalize(input))
    }

    @Test
    fun `normalize already correct`() {
        val input = "http://example.com:9000/tourism/thumbnails/abc.jpg"
        val expected = "http://example.com:9000/tourism/thumbnails/abc.jpg"
        assertEquals(expected, MediaUrl.normalize(input))
    }

    @Test
    fun `normalize public media url already correct`() {
        val input = "http://media.example.test:9000/public-media/tourism/thumbnails/e8bc2a88-62d8-41f5-bfcc-df973d82bfd7/Screenshot_2026-09-10_111759.png"
        val expected = "http://media.example.test:9000/public-media/tourism/thumbnails/e8bc2a88-62d8-41f5-bfcc-df973d82bfd7/Screenshot_2026-09-10_111759.png"
        assertEquals(expected, MediaUrl.normalize(input))
    }

    @Test
    fun `normalize null or blank`() {
        assertNull(MediaUrl.normalize(null))
        assertNull(MediaUrl.normalize(""))
        assertNull(MediaUrl.normalize("   "))
    }
}
