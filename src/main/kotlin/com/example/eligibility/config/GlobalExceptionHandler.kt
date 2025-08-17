package com.example.eligibility.config

import com.example.eligibility.exeptions.ApplicationException
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.ControllerAdvice
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.reactive.function.client.WebClientException
import org.springframework.web.reactive.function.client.WebClientResponseException

@ControllerAdvice
class GlobalExceptionHandler() {
    private val logger: Logger = LoggerFactory.getLogger(GlobalExceptionHandler::class.java)

    @ExceptionHandler(Exception::class)
    fun handleException(ex: Exception): ResponseEntity<Map<String, Any>> {
        logger.error(ex.message ?: "Unknown error", ex)
        return when (ex) {
            is ApplicationException -> {
                ResponseEntity.status(ex.code).body(mapOf("error" to "WebClient error: ${ex.message}"))
            }

            is WebClientResponseException -> {
                ResponseEntity.status(ex.statusCode).body(mapOf("error" to "WebClient error: ${ex.message}, body: ${ex.responseBodyAsString}"))
            }

            is WebClientException -> {
                ResponseEntity.status(500).body(mapOf("error" to "WebClient error: ${ex.message}"))
            }
            else -> {
                ResponseEntity.status(500).body(mapOf("error" to "An error occurred"))
            }
        }
    }
}