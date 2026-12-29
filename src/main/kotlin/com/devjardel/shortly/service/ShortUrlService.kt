
package com.devjardel.shortly.service

import com.devjardel.shortly.dto.CachedShortUrl
import com.devjardel.shortly.dto.CreateShortUrlRequest
import com.devjardel.shortly.dto.ShortUrlResponse
import com.devjardel.shortly.dto.ShortUrlStatsResponse
import com.devjardel.shortly.entity.ShortUrl
import com.devjardel.shortly.repository.ShortUrlRepository
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.web.server.ResponseStatusException
import java.security.SecureRandom
import java.time.Duration
import java.time.LocalDateTime

@Service
class ShortUrlService(
    private val shortUrlRepository: ShortUrlRepository,
    private val redisService: RedisService
) {

    private val random = SecureRandom()

    private val characters =
        "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789"

    private val cacheExpiration = Duration.ofMinutes(30)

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

    fun getOriginalUrlForRedirect(shortCode: String): String {
        val cacheKey = "shortly:url:$shortCode"

        val cachedShortUrl = redisService.find(cacheKey)

        if (cachedShortUrl != null) {

            if (isExpired(cachedShortUrl.expiresAt)) {
                redisService.delete(cacheKey)

                throw ResponseStatusException(
                    HttpStatus.GONE,
                    "Esta URL expirou"
                )
            }

            return cachedShortUrl.originalUrl
        }

        val shortUrl = shortUrlRepository.findByShortCode(shortCode)
            ?: throw ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "URL não encontrada"
            )

        if (isExpired(shortUrl.expiresAt)) {
            throw ResponseStatusException(
                HttpStatus.GONE,
                "Esta URL expirou"
            )
        }

        val cachedValue = CachedShortUrl(
            originalUrl = shortUrl.originalUrl,
            expiresAt = shortUrl.expiresAt
        )

        val expiration = shortUrl.expiresAt?.let {
            Duration.between(LocalDateTime.now(), it)
                .coerceAtMost(cacheExpiration)
        } ?: cacheExpiration

        if (!expiration.isNegative && !expiration.isZero) {
            redisService.save(
                key = cacheKey,
                value = cachedValue,
                expiration = expiration
            )
        }

        return shortUrl.originalUrl
    }

    fun incrementAccessCount(shortCode: String) {
        shortUrlRepository.incrementAccessCount(shortCode)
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
            accessCount = shortUrl.accessCount
        )
    }

    private fun isExpired(expiresAt: LocalDateTime?): Boolean {
        return expiresAt?.let {
            !it.isAfter(LocalDateTime.now())
        } ?: false
    }
}
