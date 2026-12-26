package com.devjardel.shortly.service

import com.devjardel.shortly.dto.CreateShortUrlRequest
import com.devjardel.shortly.dto.ShortUrlResponse
import com.devjardel.shortly.dto.ShortUrlStatsResponse
import com.devjardel.shortly.entity.ShortUrl
import com.devjardel.shortly.repository.ShortUrlRepository
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.web.server.ResponseStatusException
import java.security.SecureRandom
import java.time.LocalDateTime

@Service
class ShortUrlService(
    private val shortUrlRepository: ShortUrlRepository
) {

    private val random = SecureRandom()

    private val characters =
        "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789"

    private fun generateShortCode(): String {
        return (1..6)
            .map {
                characters[random.nextInt(characters.length)]
            }
            .joinToString("")
    }

    fun generateUniqueShortCode(): String {
        var shortCode: String

        do {
            shortCode = generateShortCode()
        } while (shortUrlRepository.existsByShortCode(shortCode))

        return shortCode
    }

    fun createShortUrl(request: CreateShortUrlRequest): ShortUrlResponse {
        val shortUrl = ShortUrl(
            originalUrl = request.originalUrl,
            shortCode = generateUniqueShortCode(),
            description = request.description,
            expiresAt = request.expiresAt
        )

        val savedShortUrl = shortUrlRepository.save(shortUrl)

        return ShortUrlResponse(
            id = requireNotNull(savedShortUrl.id),
            originalUrl = savedShortUrl.originalUrl,
            shortCode = savedShortUrl.shortCode,
            description = savedShortUrl.description
        )
    }

    fun findByShortCode(shortCode: String): ShortUrl? {
        return shortUrlRepository.findByShortCode(shortCode)
    }

    fun incrementAccesCount(shortUrl: ShortUrl) {
        shortUrl.accessCount++
        shortUrlRepository.save(shortUrl)
    }

    fun getShortUrlStats(shortCode: String): ShortUrlStatsResponse {
        val shortUrl = shortUrlRepository.findByShortCode(shortCode)
        if (shortUrl == null) {
            throw ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "Url não encontrada"
            )
        }
        return ShortUrlStatsResponse(
            shortCode = shortUrl.shortCode,
            originalUrl = shortUrl.originalUrl,
            acessCount = shortUrl.accessCount,
        )
    }
    fun isExpired(shortUrl: ShortUrl): Boolean {
        val expiresAt = shortUrl.expiresAt ?: return false
        return expiresAt.isBefore(LocalDateTime.now())
    }

    }
