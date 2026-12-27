
package com.devjardel.shortly.repository

import com.devjardel.shortly.entity.ShortUrl
import jakarta.transaction.Transactional
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.util.UUID

interface ShortUrlRepository : JpaRepository<ShortUrl, UUID> {

    fun findByShortCode(shortCode: String): ShortUrl?

    fun existsByShortCode(shortCode: String): Boolean

    @Modifying
    @Transactional
    @Query(
        """
        UPDATE ShortUrl s
        SET s.accessCount = s.accessCount + 1
        WHERE s.shortCode = :shortCode
        """
    )
    fun incrementAccessCount(@Param("shortCode") shortCode: String): Int
}
