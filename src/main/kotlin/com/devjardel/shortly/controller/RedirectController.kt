
package com.devjardel.shortly.controller

import com.devjardel.shortly.exception.ErrorResponse
import com.devjardel.shortly.service.ShortUrlService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.servlet.view.RedirectView

@RestController
@Tag(
    name = "Redirecionamentos",
    description = "Operações de redirecionamento de URLs encurtadas."
)
class RedirectController(
    private val shortUrlService: ShortUrlService
) {

    @Operation(
        summary = "Redirecionar para URL original",
        description = "Recebe um código curto e redireciona o usuário para a URL original."
    )
    @ApiResponses(
        value = [
            ApiResponse(
                responseCode = "302",
                description = "Redirecionamento realizado com sucesso."
            ),
            ApiResponse(
                responseCode = "404",
                description = "Código curto não encontrado.",
                content = [
                    Content(
                        schema = Schema(implementation = ErrorResponse::class)
                    )
                ]
            ),
            ApiResponse(
                responseCode = "410",
                description = "URL encurtada expirada.",
                content = [
                    Content(
                        schema = Schema(implementation = ErrorResponse::class)
                    )
                ]
            )
        ]
    )
    @GetMapping("/{shortCode}")
    fun redirect(
        @PathVariable shortCode: String
    ): RedirectView {

        val originalUrl = shortUrlService.getOriginalUrlForRedirect(shortCode)

        shortUrlService.incrementAccessCount(shortCode)

        return RedirectView(originalUrl)
    }
}
