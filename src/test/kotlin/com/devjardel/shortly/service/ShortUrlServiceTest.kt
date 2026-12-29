
package com.devjardel.shortly.service

import com.devjardel.shortly.dto.CachedShortUrl
import com.devjardel.shortly.dto.CreateShortUrlRequest
import com.devjardel.shortly.entity.ShortUrl
import com.devjardel.shortly.repository.ShortUrlRepository
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.Test
import org.springframework.http.HttpStatus
import org.springframework.web.server.ResponseStatusException
import java.time.Duration
import java.time.LocalDateTime
import java.util.UUID
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertNotNull

class ShortUrlServiceTest {

    private val shortUrlRepository = mockk<ShortUrlRepository>()
    private val redisService = mockk<RedisService>(relaxed = true)

    private val shortUrlService = ShortUrlService(
        shortUrlRepository,
        redisService
    )

    @Test
    fun `should create a short URL successfully`() {
        every {
            shortUrlRepository.existsByShortCode(any())
        } returns false

        every {
            shortUrlRepository.save(any())
        } answers {
            firstArg<ShortUrl>().apply {
                id = UUID.randomUUID()
            }
        }

        val request = CreateShortUrlRequest(
            originalUrl = "https://www.google.com",
            description = "Google"
        )

        val response = shortUrlService.createShortUrl(request)

        assertNotNull(response.id)
        assertEquals("https://www.google.com", response.originalUrl)
        assertEquals("Google", response.description)
        assertEquals(6, response.shortCode.length)

        verify(exactly = 1) {
            shortUrlRepository.save(any())
        }
    }

    @Test
    fun `should generate another code when code already exists`() {
        every {
            shortUrlRepository.existsByShortCode(any())
        } returnsMany listOf(true, false)

        val shortCode = shortUrlService.generateUniqueShortCode()

        assertEquals(6, shortCode.length)

        verify(exactly = 2) {
            shortUrlRepository.existsByShortCode(any())
        }
    }

    @Test
    fun `should return null when short URL does not exist`() {
        every {
            shortUrlRepository.findByShortCode("abc123")
        } returns null

        val result = shortUrlService.findByShortCode("abc123")

        assertEquals(null, result)

        verify(exactly = 1) {
            shortUrlRepository.findByShortCode("abc123")
        }
    }

    @Test
    fun `should return original URL from Redis cache`() {
        val cachedShortUrl = CachedShortUrl(
            originalUrl = "https://www.google.com",
            expiresAt = null
        )

        every {
            redisService.find("shortly:url:abc123")
        } returns cachedShortUrl

        val result = shortUrlService.getOriginalUrlForRedirect("abc123")

        assertEquals("https://www.google.com", result)

        verify(exactly = 1) {
            redisService.find("shortly:url:abc123")
        }

        verify(exactly = 0) {
            shortUrlRepository.findByShortCode("abc123")
        }
    }

    @Test
    fun `should find URL in database and save it in Redis cache`() {
        val shortUrl = ShortUrl(
            originalUrl = "https://www.google.com",
            shortCode = "abc123",
            description = "Google"
        )

        every {
            redisService.find("shortly:url:abc123")
        } returns null

        every {
            shortUrlRepository.findByShortCode("abc123")
        } returns shortUrl

        val result = shortUrlService.getOriginalUrlForRedirect("abc123")

        assertEquals("https://www.google.com", result)

        verify(exactly = 1) {
            shortUrlRepository.findByShortCode("abc123")
        }

        verify(exactly = 1) {
            redisService.save(
                key = "shortly:url:abc123",
                value = CachedShortUrl(
                    originalUrl = "https://www.google.com",
                    expiresAt = null
                ),
                expiration = any()
            )
        }
    }

    @Test
    fun `should throw exception when short URL does not exist in cache or database`() {
        every {
            redisService.find("shortly:url:abc123")
        } returns null

        every {
            shortUrlRepository.findByShortCode("abc123")
        } returns null

        val exception = assertFailsWith<ResponseStatusException> {
            shortUrlService.getOriginalUrlForRedirect("abc123")
        }

        assertEquals(HttpStatus.NOT_FOUND, exception.statusCode)
    }

    @Test
    fun `should throw exception and delete cache when cached URL has expired`() {
        val cachedShortUrl = CachedShortUrl(
            originalUrl = "https://www.google.com",
            expiresAt = LocalDateTime.now().minusDays(1)
        )

        every {
            redisService.find("shortly:url:abc123")
        } returns cachedShortUrl

        val exception = assertFailsWith<ResponseStatusException> {
            shortUrlService.getOriginalUrlForRedirect("abc123")
        }

        assertEquals(HttpStatus.GONE, exception.statusCode)

        verify(exactly = 1) {
            redisService.delete("shortly:url:abc123")
        }

        verify(exactly = 0) {
            shortUrlRepository.findByShortCode("abc123")
        }
    }

    @Test
    fun `should throw exception when database URL has expired`() {
        val shortUrl = ShortUrl(
            originalUrl = "https://www.google.com",
            shortCode = "abc123",
            description = "Google",
            expiresAt = LocalDateTime.now().minusDays(1)
        )

        every {
            redisService.find("shortly:url:abc123")
        } returns null

        every {
            shortUrlRepository.findByShortCode("abc123")
        } returns shortUrl

        val exception = assertFailsWith<ResponseStatusException> {
            shortUrlService.getOriginalUrlForRedirect("abc123")
        }

        assertEquals(HttpStatus.GONE, exception.statusCode)

        verify(exactly = 0) {
            redisService.save(any(), any(), any())
        }
    }

    @Test
    fun `should return short URL statistics successfully`() {
        val shortUrl = ShortUrl(
            originalUrl = "https://www.google.com",
            shortCode = "abc123",
            description = "Google",
            accessCount = 15
        )

        every {
            shortUrlRepository.findByShortCode("abc123")
        } returns shortUrl

        val response = shortUrlService.getShortUrlStats("abc123")

        assertEquals("abc123", response.shortCode)
        assertEquals("https://www.google.com", response.originalUrl)
        assertEquals(15L, response.accessCount)

        verify(exactly = 1) {
            shortUrlRepository.findByShortCode("abc123")
        }
    }

    @Test
    fun `should increment access count successfully`() {
        every {
            shortUrlRepository.incrementAccessCount("abc123")
        } returns 1

        shortUrlService.incrementAccessCount("abc123")

        verify(exactly = 1) {
            shortUrlRepository.incrementAccessCount("abc123")
        }
    }

    @Test
    fun `should save URL in Redis with 30 minutes expiration`() {
        val shortUrl = ShortUrl(
            originalUrl = "https://www.google.com",
            shortCode = "abc123",
            description = "Google"
        )

        every {
            redisService.find("shortly:url:abc123")
        } returns null

        every {
            shortUrlRepository.findByShortCode("abc123")
        } returns shortUrl

        shortUrlService.getOriginalUrlForRedirect("abc123")

        verify(exactly = 1) {
            redisService.save(
                key = "shortly:url:abc123",
                value = any(),
                expiration = Duration.ofMinutes(30)
            )
        }
    }

    @Test
    fun `should use remaining expiration time when URL expires before 30 minutes`() {
        val shortUrl = ShortUrl(
            originalUrl = "https://www.google.com",
            shortCode = "abc123",
            description = "Google",
            expiresAt = LocalDateTime.now().plusMinutes(10)
        )

        every {
            redisService.find("shortly:url:abc123")
        } returns null

        every {
            shortUrlRepository.findByShortCode("abc123")
        } returns shortUrl

        shortUrlService.getOriginalUrlForRedirect("abc123")

        verify(exactly = 1) {
            redisService.save(
                key = "shortly:url:abc123",
                value = any(),
                expiration = match {
                    it.toMinutes() in 9..10
                }
            )
        }
    }

    @Test
    fun `should limit cache expiration to 30 minutes when URL expires later`() {
        val shortUrl = ShortUrl(
            originalUrl = "https://www.google.com",
            shortCode = "abc123",
            description = "Google",
            expiresAt = LocalDateTime.now().plusHours(2)
        )

        every {
            redisService.find("shortly:url:abc123")
        } returns null

        every {
            shortUrlRepository.findByShortCode("abc123")
        } returns shortUrl

        shortUrlService.getOriginalUrlForRedirect("abc123")

        verify(exactly = 1) {
            redisService.save(
                key = "shortly:url:abc123",
                value = any(),
                expiration = match {
                    it.toMinutes() == 30L
                }
            )
        }
    }
}
