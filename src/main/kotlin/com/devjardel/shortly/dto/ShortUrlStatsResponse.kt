
package com.devjardel.shortly.dto

import io.swagger.v3.oas.annotations.media.Schema

@Schema(
    description = "Estatísticas de uma URL encurtada."
)
data class ShortUrlStatsResponse(

    @field:Schema(
        description = "Código curto da URL.",
        example = "aB3xY9"
    )
    val shortCode: String,

    @field:Schema(
        description = "Endereço original da URL.",
        example = "https://www.google.com"
    )
    val originalUrl: String,

    @field:Schema(
        description = "Quantidade total de acessos registrados.",
        example = "125"
    )
    val accessCount: Long
)
