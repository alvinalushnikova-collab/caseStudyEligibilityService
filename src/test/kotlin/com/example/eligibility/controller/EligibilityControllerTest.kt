package com.example.eligibility.controller

import com.example.eligibility.config.GlobalExceptionHandler
import com.example.eligibility.exeptions.AccountServerException
import com.example.eligibility.exeptions.ClientServerException
import com.example.eligibility.model.GetEligibilityResponse
import com.example.eligibility.service.EligibilityService

import com.ninjasquad.springmockk.MockkBean
import kotlinx.coroutines.test.runTest
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.test.web.servlet.MockMvc
import io.mockk.*
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.result.MockMvcResultMatchers
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.header
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import org.springframework.web.servlet.config.annotation.EnableWebMvc

@SpringBootTest(
    classes = [
        EligibilityController::class,
        GlobalExceptionHandler::class
    ],
    webEnvironment = SpringBootTest.WebEnvironment.MOCK
)
@AutoConfigureMockMvc
@EnableWebMvc
class EligibilityControllerTest(
    @Autowired
    private val mockMvc: MockMvc,
) {
    @MockkBean
    private lateinit var eligibilityService: EligibilityService

    @Test
    fun `test get eligibility of client happy path`() =
        runTest {
            coEvery {
                eligibilityService.getEligibilityAndSave(
                    "clientId",
                    "correlationId"
                )
            } returns GetEligibilityResponse(true)
            mockMvc.perform(
                get("/api/v1/eligibility")
                    .accept(MediaType.APPLICATION_JSON_VALUE)
                    .header("clientId", "clientId")
                    .header("correlation-id", "correlationId")
            )
                .andExpect(status().isOk)
        }

    @Test
    fun `test get eligibility of client return 404 for reason of client service return 404`() =
        runTest {
            coEvery { eligibilityService.getEligibilityAndSave("clientId", "correlationId") } throws
                    ClientServerException("client not found", HttpStatus.NOT_FOUND)
            mockMvc.perform(
                get("/api/v1/eligibility")
                    .accept(MediaType.APPLICATION_JSON_VALUE)
                    .header("clientId", "clientId")
                    .header("correlation-id", "correlationId")
            ).andExpect(status().isNotFound)
                .andExpect(
                    MockMvcResultMatchers.jsonPath("$.error")
                        .value("WebClient error: Client server: client not found")
                )
                .andExpect { header().string("Content-Type", MediaType.APPLICATION_JSON_VALUE) }
                .andExpect { header().string("correlation-id", "correlationId") }
        }

    @Test
    fun `test get eligibility of client return 401 for reason of client service return 401`() =
        runTest {
            coEvery { eligibilityService.getEligibilityAndSave("clientId", "correlationId") } throws
                    ClientServerException("Unauthorized", HttpStatus.UNAUTHORIZED)
            mockMvc.perform(
                get("/api/v1/eligibility")
                    .accept(MediaType.APPLICATION_JSON_VALUE)
                    .header("clientId", "clientId")
                    .header("correlation-id", "correlationId")
            ).andExpect(status().isUnauthorized)
                .andExpect(
                    MockMvcResultMatchers.jsonPath("$.error")
                        .value("WebClient error: Client server: Unauthorized")
                )
                .andExpect { header().string("Content-Type", MediaType.APPLICATION_JSON_VALUE) }
                .andExpect { header().string("correlation-id", "correlationId") }
        }

    @Test
    fun `test get eligibility of client return for reason of account service return 404`() =
        runTest {
            coEvery { eligibilityService.getEligibilityAndSave("clientId", "correlationId") } throws
                    AccountServerException("account not found", HttpStatus.NOT_FOUND)
            mockMvc.perform(
                get("/api/v1/eligibility")
                    .accept(MediaType.APPLICATION_JSON_VALUE)
                    .header("clientId", "clientId")
                    .header("correlation-id", "correlationId")
            ).andExpect(status().isNotFound)
                .andExpect(
                    MockMvcResultMatchers.jsonPath("$.error")
                        .value("WebClient error: Account not found: account not found")
                )
                .andExpect { header().string("Content-Type", MediaType.APPLICATION_JSON_VALUE) }
                .andExpect { header().string("correlation-id", "correlationId") }
        }

    @Test
    fun `test get eligibility of client return for reason of account service return 500`() =
        runTest {
            coEvery { eligibilityService.getEligibilityAndSave("clientId", "correlationId") } throws
                    AccountServerException("Account server unknown", HttpStatus.INTERNAL_SERVER_ERROR)
            mockMvc.perform(
                get("/api/v1/eligibility")
                    .accept(MediaType.APPLICATION_JSON_VALUE)
                    .header("clientId", "clientId")
                    .header("correlation-id", "correlationId")
            ).andExpect(status().isInternalServerError())
                .andExpect(
                    MockMvcResultMatchers.jsonPath("$.error")
                        .value("WebClient error: Account not found: Account server unknown")
                )
                .andExpect { header().string("Content-Type", MediaType.APPLICATION_JSON_VALUE) }
                .andExpect { header().string("correlation-id", "correlationId") }
        }


}
