
package com.devjardel.shortly.controller

import com.devjardel.shortly.service.ShortUrlService
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.server.ResponseStatusException
import org.springframework.web.servlet.view.RedirectView

@RestController
class RedirectController(
    private val shortUrlService: ShortUrlService
) {

    @GetMapping("/{shortCode}")
    fun redirect(
        @PathVariable shortCode: String
    ): RedirectView {

        val shortUrl = shortUrlService.findByShortCode(shortCode)

        if (shortUrl == null) {
            throw ResponseStatusException(
                HttpStatus.NOT_FOUND,
                "URL não encontrada"
            )
        }

        if (shortUrlService.isExpired(shortUrl)) {
            throw ResponseStatusException(
                HttpStatus.GONE,
                "Esta URL expirou"
            )
        }

        shortUrlService.incrementAccesCount(shortUrl)
        return RedirectView(shortUrl.originalUrl)
    }
}
