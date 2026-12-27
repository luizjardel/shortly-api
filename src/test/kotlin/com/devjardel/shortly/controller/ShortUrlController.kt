
package com.devjardel.shortly.controller

import com.devjardel.shortly.dto.CreateShortUrlRequest
import com.devjardel.shortly.dto.ShortUrlResponse
import com.devjardel.shortly.dto.ShortUrlStatsResponse
import com.devjardel.shortly.service.ShortUrlService
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.Test
import java.util.UUID
import kotlin.test.assertEquals

class ShortUrlControllerTest {

    private val shortUrlService = mockk<ShortUrlService>()

    private val shortUrlController = ShortUrlController(shortUrlService)

    @Test
    fun `should create short URL successfully`() {

        val request = CreateShortUrlRequest(
            originalUrl = "https://www.google.com",
            description = "Google"
        )

        val expectedResponse = ShortUrlResponse(
            id = UUID.randomUUID(),
            originalUrl = "https://www.google.com",
            shortCode = "abc123",
            description = "Google"
        )

        every {
            shortUrlService.createShortUrl(request)
        } returns expectedResponse

        val response = shortUrlController.createShortUrl(request)

        assertEquals(expectedResponse, response)

        verify(exactly = 1) {
            shortUrlService.createShortUrl(request)
        }
    }

    @Test
    fun `should return short URL statistics successfully`() {

        val expectedResponse = ShortUrlStatsResponse(
            shortCode = "abc123",
            originalUrl = "https://www.google.com",
            accessCount = 15
        )

        every {
            shortUrlService.getShortUrlStats("abc123")
        } returns expectedResponse

        val response = shortUrlController.getShortUrlStats("abc123")

        assertEquals(expectedResponse, response)

        verify(exactly = 1) {
            shortUrlService.getShortUrlStats("abc123")
        }
    }
}
