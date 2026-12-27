
package com.devjardel.shortly.controller

import com.devjardel.shortly.dto.CreateShortUrlRequest
import com.devjardel.shortly.dto.ShortUrlResponse
import com.devjardel.shortly.dto.ShortUrlStatsResponse
import com.devjardel.shortly.exception.ErrorResponse
import com.devjardel.shortly.service.ShortUrlService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/urls")
@Tag(
    name = "URLs",
    description = "Operações de criação e consulta de URLs encurtadas."
)
class ShortUrlController(
    private val shortUrlService: ShortUrlService
) {

    @Operation(
        summary = "Criar URL encurtada",
        description = "Recebe uma URL original e gera um código curto para acessá-la."
    )
    @ApiResponses(
        value = [
            ApiResponse(
                responseCode = "201",
                description = "URL criada com sucesso.",
                content = [
                    Content(
                        schema = Schema(implementation = ShortUrlResponse::class)
                    )
                ]
            ),
            ApiResponse(
                responseCode = "400",
                description = "Dados inválidos.",
                content = [
                    Content(
                        schema = Schema(implementation = ErrorResponse::class)
                    )
                ]
            )
        ]
    )
    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping
    fun createShortUrl(
        @Valid @RequestBody request: CreateShortUrlRequest
    ): ShortUrlResponse {
        return shortUrlService.createShortUrl(request)
    }

    @Operation(
        summary = "Consultar estatísticas",
        description = "Retorna informações e quantidade de acessos de uma URL encurtada."
    )
    @ApiResponses(
        value = [
            ApiResponse(
                responseCode = "200",
                description = "Estatísticas encontradas.",
                content = [
                    Content(
                        schema = Schema(implementation = ShortUrlStatsResponse::class)
                    )
                ]
            ),
            ApiResponse(
                responseCode = "404",
                description = "URL não encontrada.",
                content = [
                    Content(
                        schema = Schema(implementation = ErrorResponse::class)
                    )
                ]
            )
        ]
    )
    @GetMapping("/{shortCode}/stats")
    fun getShortUrlStats(
        @PathVariable shortCode: String
    ): ShortUrlStatsResponse {
        return shortUrlService.getShortUrlStats(shortCode)
    }
}
