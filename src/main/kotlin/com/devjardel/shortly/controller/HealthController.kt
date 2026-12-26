package com.devjardel.shortly.controller

import com.devjardel.shortly.dto.HealthResponse
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/v1/health")
class HealthController {

    @GetMapping
    fun health(): HealthResponse {
        return HealthResponse(
            status = "UP",
            application = "Application up",
            version = "1.0.0"
        )
    }
}