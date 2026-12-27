
package com.devjardel.shortly.dto

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.Future
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import java.time.LocalDateTime

@Schema(
    description = "Dados necessários para criar uma URL encurtada."
)
data class CreateShortUrlRequest(

    @field:NotBlank
    @field:Schema(
        description = "URL original que será encurtada.",
        example = "https://www.google.com",
        required = true
    )
    val originalUrl: String,

    @field:Size(max = 255)
    @field:Schema(
        description = "Descrição opcional da URL encurtada.",
        example = "Meu primeiro link",
        maxLength = 255,
        nullable = true
    )
    val description: String? = null,

    @field:Future
    @field:Schema(
        description = "Data e hora em que a URL deixará de funcionar.",
        example = "2027-01-15T18:30:00",
        nullable = true
    )
    val expiresAt: LocalDateTime? = null
)
