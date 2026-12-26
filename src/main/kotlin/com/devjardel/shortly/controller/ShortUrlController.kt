
package com.devjardel.shortly.controller

import com.devjardel.shortly.dto.CreateShortUrlRequest
import com.devjardel.shortly.dto.ShortUrlResponse
import com.devjardel.shortly.dto.ShortUrlStatsResponse
import com.devjardel.shortly.service.ShortUrlService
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
class ShortUrlController(
    private val shortUrlService: ShortUrlService
) {

    @ResponseStatus(HttpStatus.CREATED)
    @PostMapping
    fun createShortUrl(
        @Valid @RequestBody request: CreateShortUrlRequest
    ): ShortUrlResponse {
        return shortUrlService.createShortUrl(request)
    }

    @GetMapping("/{shortCode}/stats")
    fun getShortUrlStats(
        @PathVariable shortCode: String
    ): ShortUrlStatsResponse {
        return shortUrlService.getShortUrlStats(shortCode)
    }
}
