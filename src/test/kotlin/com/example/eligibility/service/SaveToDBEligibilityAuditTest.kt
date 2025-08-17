package com.example.eligibility.service

import com.example.eligibility.TestcontainersConfiguration
import com.example.eligibility.controller.EligibilityController
import com.example.eligibility.exeptions.ClientServerException
import com.example.eligibility.model.AuditLog
import com.example.eligibility.model.GetEligibilityResponse
import com.example.eligibility.repository.AuditLogRepo
import com.ninjasquad.springmockk.MockkBean
import io.mockk.coEvery
import org.junit.jupiter.api.BeforeEach
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.web.reactive.server.WebTestClient
import kotlin.test.Test
import kotlin.test.assertEquals
import org.springframework.http.HttpStatusCode

@SpringBootTest(
    classes = [TestcontainersConfiguration::class],
    webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT
)
@AutoConfigureWebTestClient
class SaveToDBEligibilityAuditTest(
    @Autowired var webTestClient: WebTestClient,
) {

    @MockkBean
    private lateinit var clientApiService: ClientApi

    @MockkBean
    private lateinit var accountsApiService: AccountsApi

    @Autowired
    private lateinit var  auditLogRepo: AuditLogRepo

    @Autowired
    private lateinit var eligibilityController: EligibilityController

    @MockkBean
    private lateinit var eligibilityService: EligibilityService


    @BeforeEach
    fun setup() {
        // Ensure the database is clean before each test
        auditLogRepo.deleteAll()
        eligibilityController = EligibilityController(eligibilityService = eligibilityService)
    }

    @Test
    fun `auditLod should successfully save request and response`() {
        coEvery {
            eligibilityService.getEligibilityAndSave(
                "clientId",
                "correlationId"
            )
        } returns GetEligibilityResponse(true)
        webTestClient.get().uri("/api/v1/eligibility")
            .header("Content-Type", "application/json")
            .header("clientId", "clientId")
            .header("correlation-id", "correlationId")
            .exchange()
            .expectStatus().isOk
        assertEquals(2, auditLogRepo.count())
        val audit1 = AuditLog(1L, status = null, body = "", clientId = "clientId", correlationId = "correlationId", )
        val audit2 = AuditLog(2L, status = 200, body = "{\"eligible\":true,\"reasons\":[]}", clientId = "clientId", correlationId = "correlationId")
        assertEquals(audit1.body, auditLogRepo.findAll().firstOrNull()?.body)
        assertEquals(audit1.clientId, auditLogRepo.findAll().firstOrNull()?.clientId)
        assertEquals(audit1.correlationId, auditLogRepo.findAll().firstOrNull()?.correlationId)
        assertEquals( audit2.body, auditLogRepo.findAll().getOrNull(1)?.body)
        assertEquals( audit2.clientId, auditLogRepo.findAll().getOrNull(1)?.clientId)
        assertEquals( audit2.correlationId, auditLogRepo.findAll().getOrNull(1)?.correlationId)
    }

    @Test
    fun `auditLod should successfully save request and response1`() {
        coEvery {
            eligibilityService.getEligibilityAndSave(
                "clientId",
                "correlationId"
            )
        } throws ClientServerException(
            "Client server error",
            HttpStatusCode.valueOf(404)
        )
        webTestClient.get().uri("/api/v1/eligibility")
            .header("Content-Type", "application/json")
            .header("clientId", "clientId")
            .header("correlation-id", "correlationId")
            .exchange()
            .expectStatus().isNotFound
        assertEquals(2, auditLogRepo.count())
        val audit1 = AuditLog(1L, status = null, body = "", clientId = "clientId", correlationId = "correlationId", )
        val audit2 = AuditLog(2L, status = 404, body = "{\"error\":\"WebClient error: Client server: Client server error\"}", clientId = "clientId", correlationId = "correlationId")
        assertEquals(audit1.body, auditLogRepo.findAll().firstOrNull()?.body)
        assertEquals(audit1.clientId, auditLogRepo.findAll().firstOrNull()?.clientId)
        assertEquals(audit1.correlationId, auditLogRepo.findAll().firstOrNull()?.correlationId)
        assertEquals( audit2.body, auditLogRepo.findAll().getOrNull(1)?.body)
        assertEquals( audit2.clientId, auditLogRepo.findAll().getOrNull(1)?.clientId)
        assertEquals( audit2.correlationId, auditLogRepo.findAll().getOrNull(1)?.correlationId)
        assertEquals( audit2.status, auditLogRepo.findAll().getOrNull(1)?.status)
    }

}
