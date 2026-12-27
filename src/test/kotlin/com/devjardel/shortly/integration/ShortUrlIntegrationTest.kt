
package com.devjardel.shortly.integration

import com.devjardel.shortly.entity.ShortUrl
import com.devjardel.shortly.repository.ShortUrlRepository
import junit.framework.TestCase.assertEquals
import java.time.LocalDateTime
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc
import org.springframework.boot.testcontainers.service.connection.ServiceConnection
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import org.testcontainers.junit.jupiter.Container
import org.testcontainers.junit.jupiter.Testcontainers
import org.testcontainers.postgresql.PostgreSQLContainer


@SpringBootTest
@AutoConfigureMockMvc
@Testcontainers
class ShortUrlIntegrationTest {

    @Autowired
    private lateinit var mockMvc: MockMvc

    @Autowired
    private lateinit var shortUrlRepository: ShortUrlRepository

    companion object {

        @Container
        @ServiceConnection
        @JvmStatic
        val postgres = PostgreSQLContainer("postgres:17-alpine")
            .apply {
                withDatabaseName("shortly_test")
                withUsername("shortly")
                withPassword("shortly_test")
            }
    }

    @Test
    fun `should start PostgreSQL container`() {
        assertTrue(postgres.isRunning)
    }

    @Test
    fun `should create short URL and persist it in database`() {

        val originalUrl = "https://www.google.com"
        val description = "Teste de integração"

        mockMvc.perform(
            post("/api/v1/urls")
                .contentType(MediaType.APPLICATION_JSON)
                .content(
                    """
                    {
                        "originalUrl": "$originalUrl",
                        "description": "$description"
                    }
                    """.trimIndent()
                )
        )
            .andExpect(status().isCreated)

        val savedShortUrl = shortUrlRepository.findAll()
            .firstOrNull { it.originalUrl == originalUrl }

        assertNotNull(savedShortUrl)
        assertTrue(savedShortUrl.shortCode.isNotBlank())
    }

    @Test
    fun `should return 404 when short URL does not exist`() {

        mockMvc.perform(
            get("/codigo-inexistente-123")
        )
            .andExpect(status().isNotFound)
    }

    @Test
    fun `should return 410 when short URL has expired`() {

        val expiredShortUrl = ShortUrl(
            originalUrl = "https://www.google.com",
            shortCode = "expired123",
            description = "URL expirada",
            expiresAt = LocalDateTime.now().minusDays(1)
        )

        shortUrlRepository.save(expiredShortUrl)

        mockMvc.perform(
            get("/${expiredShortUrl.shortCode}")
        )
            .andExpect(status().isGone)
    }
    @Test
    fun `should redirect to original URL and increment access count`() {

        val originalUrl = "https://www.google.com"

        val shortUrl = ShortUrl(
            originalUrl = originalUrl,
            shortCode = "redirect123",
            description = "Teste de redirecionamento"
        )

        shortUrlRepository.save(shortUrl)

        mockMvc.perform(
            get("/${shortUrl.shortCode}")
        )
            .andExpect(status().is3xxRedirection)
            .andExpect(
                org.springframework.test.web.servlet.result.MockMvcResultMatchers
                    .header().string("Location", originalUrl)
            )

        val updatedShortUrl = shortUrlRepository
            .findByShortCode(shortUrl.shortCode)

        assertNotNull(updatedShortUrl)
        assertEquals(1L, updatedShortUrl.accessCount)
    }
}
