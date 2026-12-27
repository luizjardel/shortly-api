
package com.devjardel.shortly.dto

import io.swagger.v3.oas.annotations.media.Schema
import java.util.UUID

@Schema(
    description = "Resposta contendo os dados de uma URL encurtada."
)
data class ShortUrlResponse(

    @field:Schema(
        description = "Identificador único da URL encurtada.",
        example = "550e8400-e29b-41d4-a716-446655440000"
    )
    val id: UUID,

    @field:Schema(
        description = "URL original cadastrada.",
        example = "https://www.google.com"
    )
    val originalUrl: String,

    @field:Schema(
        description = "Código curto gerado para acessar a URL.",
        example = "aB3xY9"
    )
    val shortCode: String,

    @field:Schema(
        description = "Descrição opcional da URL.",
        example = "Meu primeiro link",
        nullable = true
    )
    val description: String?
)
