
package com.devjardel.shortly.controller

import com.devjardel.shortly.dto.HealthResponse
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/health")
@Tag(
    name = "Health",
    description = "Verificação de disponibilidade da API."
)
class HealthController {

    @Operation(
        summary = "Verificar saúde da API",
        description = "Retorna o status atual, o nome da aplicação e sua versão."
    )
    @ApiResponses(
        value = [
            ApiResponse(
                responseCode = "200",
                description = "API funcionando normalmente."
            )
        ]
    )
    @GetMapping
    fun health(): HealthResponse {
        return HealthResponse(
            status = "UP",
            application = "Application up",
            version = "1.0.0"
        )
    }
}
