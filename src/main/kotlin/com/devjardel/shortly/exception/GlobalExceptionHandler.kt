
package com.devjardel.shortly.exception

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.server.ResponseStatusException
import java.time.LocalDateTime

@RestControllerAdvice
class GlobalExceptionHandler {

    @ExceptionHandler(ResponseStatusException::class)
    fun handleResponseStatusException(
        exception: ResponseStatusException
    ): ResponseEntity<ErrorResponse> {

        return ResponseEntity
            .status(exception.statusCode)
            .body(
                ErrorResponse(
                    status = exception.statusCode.value(),
                    error = exception.statusCode.toString(),
                    message = exception.reason ?: "Ocorreu um erro",
                    timestamp = LocalDateTime.now()
                )
            )
    }

    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleValidationException(
        exception: MethodArgumentNotValidException
    ): ResponseEntity<ErrorResponse> {

        val message = exception.bindingResult
            .fieldErrors
            .map { error ->
                "${error.field}: ${error.defaultMessage ?: "Valor inválido"}"
            }
            .distinct()
            .joinToString("; ")

        return ResponseEntity
            .badRequest()
            .body(
                ErrorResponse(
                    status = HttpStatus.BAD_REQUEST.value(),
                    error = HttpStatus.BAD_REQUEST.reasonPhrase,
                    message = message.ifBlank { "Dados inválidos" },
                    timestamp = LocalDateTime.now()
                )
            )
    }
}
