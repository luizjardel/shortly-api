
package com.devjardel.shortly.dto

import java.time.LocalDateTime

data class CachedShortUrl(
    val originalUrl: String,
    val expiresAt: LocalDateTime?
)
