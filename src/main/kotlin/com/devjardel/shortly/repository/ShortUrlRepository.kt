package com.devjardel.shortly.repository

import com.devjardel.shortly.entity.ShortUrl
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface ShortUrlRepository: JpaRepository<ShortUrl, UUID> {
    fun findByShortCode(shortCode: String): ShortUrl?
    fun existsByShortCode(shortCode: String): Boolean
}