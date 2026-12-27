
package com.devjardel.shortly.exception

import io.swagger.v3.oas.annotations.media.Schema
import java.time.LocalDateTime

@Schema(
    description = "Estrutura padronizada das respostas de erro da API."
)
data class ErrorResponse(

    @field:Schema(
        description = "Código HTTP correspondente ao erro.",
        example = "404"
    )
    val status: Int,

    @field:Schema(
        description = "Descrição do tipo de erro.",
        example = "Not Found"
    )
    val error: String,

    @field:Schema(
        description = "Mensagem explicando o motivo do erro.",
        example = "URL não encontrada"
    )
    val message: String,

    @field:Schema(
        description = "Data e hora em que o erro ocorreu.",
        example = "2026-12-26T22:30:00"
    )
    val timestamp: LocalDateTime
)
