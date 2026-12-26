package com.devjardel.shortly.dto

data class ShortUrlStatsResponse(
    val shortCode: String,
    val originalUrl: String,
    val acessCount: Long
)
