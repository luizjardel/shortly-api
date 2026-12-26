package com.devjardel.shortly.service

import com.devjardel.shortly.dto.CreateShortUrlRequest
import com.devjardel.shortly.dto.ShortUrlResponse
import com.devjardel.shortly.entity.ShortUrl
import com.devjardel.shortly.repository.ShortUrlRepository
import org.springframework.stereotype.Service
import java.security.SecureRandom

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
            description = request.description
        )

        val savedShortUrl = shortUrlRepository.save(shortUrl)

        return ShortUrlResponse(
            id = requireNotNull(savedShortUrl.id),
            originalUrl = savedShortUrl.originalUrl,
            shortCode = savedShortUrl.shortCode,
            description = savedShortUrl.description
        )
    }
}