package com.devjardel.shortly.dto

data class HealthResponse(
    val status: String,
    val application: String,
    val version: String
)
