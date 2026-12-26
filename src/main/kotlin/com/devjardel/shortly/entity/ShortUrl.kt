package com.devjardel.shortly.entity

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.LocalDateTime
import java.util.UUID

@Entity
@Table(name = "short_urls")
class ShortUrl(

    @Column(name = "original_url", nullable = false, length = 2048)
    var originalUrl: String,

    @Column(name = "short_code", nullable = false, unique = true, length = 20)
    var shortCode: String,

    @Column(name = "description")
    var description: String?,

    @Column(name = "access_count", nullable = false)
    var accessCount: Long = 0,


    @Column(name = "expires_at")
    var expiresAt: LocalDateTime? = null

) {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: UUID? = null

    init {
        require(originalUrl.isNotBlank()) {
            "A URL original não pode ser vazia."
        }
    }

    fun hasDescription(): Boolean {
        return description != null
    }
}