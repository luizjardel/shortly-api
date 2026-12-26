package com.devjardel.shortly.dto

import java.util.UUID

data class ShortUrlResponse(
    val id: UUID,
    val originalUrl: String,
    val shortCode: String,
    val description: String?
)