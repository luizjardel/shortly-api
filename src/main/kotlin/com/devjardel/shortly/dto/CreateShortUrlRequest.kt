package com.devjardel.shortly.dto

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class CreateShortUrlRequest(
    @field:NotBlank
    val originalUrl: String,

    @field:Size( max = 255)
    val description: String? = null,
)
