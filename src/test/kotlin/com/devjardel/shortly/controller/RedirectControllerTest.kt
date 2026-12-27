
package com.devjardel.shortly.controller

import com.devjardel.shortly.service.ShortUrlService
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.Test
import org.springframework.http.HttpStatus
import org.springframework.web.server.ResponseStatusException
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class RedirectControllerTest {

    private val shortUrlService = mockk<ShortUrlService>()

    private val redirectController = RedirectController(shortUrlService)

    @Test
    fun `should redirect to original URL successfully`() {
        every {
            shortUrlService.getOriginalUrlForRedirect("abc123")
        } returns "https://www.google.com"

        every {
            shortUrlService.incrementAccessCount("abc123")
        } returns Unit

        val response = redirectController.redirect("abc123")

        assertEquals(
            "https://www.google.com",
            response.url
        )

        verify(exactly = 1) {
            shortUrlService.getOriginalUrlForRedirect("abc123")
        }

        verify(exactly = 1) {
            shortUrlService.incrementAccessCount("abc123")
        }
    }

    @Test
    fun `should throw exception when short URL does not exist`() {
        every {
            shortUrlService.getOriginalUrlForRedirect("abc123")
        } throws ResponseStatusException(
            HttpStatus.NOT_FOUND,
            "URL não encontrada"
        )

        val exception = assertFailsWith<ResponseStatusException> {
            redirectController.redirect("abc123")
        }

        assertEquals(
            HttpStatus.NOT_FOUND,
            exception.statusCode
        )

        verify(exactly = 0) {
            shortUrlService.incrementAccessCount(any<String>())
        }
    }

    @Test
    fun `should throw exception when short URL has expired`() {
        every {
            shortUrlService.getOriginalUrlForRedirect("abc123")
        } throws ResponseStatusException(
            HttpStatus.GONE,
            "Esta URL expirou"
        )

        val exception = assertFailsWith<ResponseStatusException> {
            redirectController.redirect("abc123")
        }

        assertEquals(
            HttpStatus.GONE,
            exception.statusCode
        )

        verify(exactly = 0) {
            shortUrlService.incrementAccessCount(any<String>())
        }
    }
}
