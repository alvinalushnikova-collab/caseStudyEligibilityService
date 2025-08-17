package com.example.eligibility.controller

import com.example.eligibility.api.ApiApiDelegate
import com.example.eligibility.model.GetEligibilityResponse
import com.example.eligibility.service.EligibilityService
import kotlinx.coroutines.runBlocking
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RestController

@RestController
class EligibilityController(
    private val eligibilityService: EligibilityService
) : ApiApiDelegate {
    private val logger: Logger = LoggerFactory.getLogger(EligibilityController::class.java)
    @GetMapping("/api/v1/eligibility", MediaType.APPLICATION_JSON_VALUE)
    override fun apiV1EligibilityGet(
        @RequestHeader clientId: String,
        @RequestHeader("correlation-id") correlationId: String
    ): ResponseEntity<GetEligibilityResponse> {
        logger.info("GET /api/v1/eligibility request: clientId $clientId, correlationId: $correlationId")
        return runBlocking {
            val response = eligibilityService.getEligibilityAndSave(clientId, correlationId)
            logger.info("GET /api/v1/eligibility response: $response")
            return@runBlocking ResponseEntity.ok(response)
        }
    }
}