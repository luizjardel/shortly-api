
package com.devjardel.shortly

import com.devjardel.shortly.dto.CachedShortUrl
import com.devjardel.shortly.service.RedisService
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import java.time.Duration
import java.time.LocalDateTime
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.test.assertTrue

@SpringBootTest
class RedisConnectionTest {

    @Autowired
    private lateinit var redisService: RedisService

    @Test
    fun `should save and retrieve a cached short URL`() {
        val cachedShortUrl = CachedShortUrl(
            originalUrl = "https://www.google.com",
            expiresAt = LocalDateTime.of(2027, 1, 10, 12, 0)
        )

        redisService.save(
            key = "shortly:test",
            value = cachedShortUrl,
            expiration = Duration.ofMinutes(5)
        )

        val result = redisService.find("shortly:test")

        assertEquals(cachedShortUrl, result)

        redisService.delete("shortly:test")
    }

    @Test
    fun `should delete a cached short URL`() {
        val cachedShortUrl = CachedShortUrl(
            originalUrl = "https://www.google.com",
            expiresAt = null
        )

        redisService.save(
            key = "shortly:delete-test",
            value = cachedShortUrl,
            expiration = Duration.ofMinutes(5)
        )

        redisService.delete("shortly:delete-test")

        val result = redisService.find("shortly:delete-test")

        assertNull(result)
    }

    @Test
    fun `should return null when cache key does not exist`() {
        val result = redisService.find("shortly:nonexistent-test")

        assertNull(result)
    }

    @Test
    fun `should save cached URL with expiration time`() {
        val cachedShortUrl = CachedShortUrl(
            originalUrl = "https://www.google.com",
            expiresAt = null
        )

        redisService.save(
            key = "shortly:ttl-test",
            value = cachedShortUrl,
            expiration = Duration.ofMinutes(5)
        )

        try {
            val ttl = redisService.getExpiration("shortly:ttl-test")

            assertTrue(ttl != null && ttl > 0)
            assertTrue(ttl <= 300)
        } finally {
            redisService.delete("shortly:ttl-test")
        }
    }
}
