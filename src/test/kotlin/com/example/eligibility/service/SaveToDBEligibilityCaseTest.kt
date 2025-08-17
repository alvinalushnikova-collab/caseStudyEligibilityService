package com.example.eligibility.service

import com.example.eligibility.TestData
import com.example.eligibility.TestcontainersConfiguration
import com.example.eligibility.repository.EligibilityCaseRepo
import com.ninjasquad.springmockk.MockkBean
import io.mockk.coEvery
import io.mockk.every
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.api.AfterEach
import org.junit.jupiter.api.BeforeEach
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.data.auditing.DateTimeProvider
import org.testcontainers.containers.PostgreSQLContainer
import java.util.Optional
import kotlin.collections.firstOrNull
import kotlin.test.Test
import kotlin.test.assertEquals

@SpringBootTest(
    classes = [TestcontainersConfiguration::class]
)
class SaveToDBEligibilityCaseTest(
) {
    @MockkBean
    private lateinit var clientApiService: ClientApi

    @MockkBean
    private lateinit var accountsApiService: AccountsApi

    @Autowired
    private lateinit var eligibilityCaseRepo: EligibilityCaseRepo

    @MockkBean
    private lateinit var dateTimeProvider: DateTimeProvider

    @Autowired
    private lateinit var eligibilityService: EligibilityService

    private val postgresContainer = PostgreSQLContainer<Nothing>("postgres:latest").apply {
        withDatabaseName("testdb")
        withUsername("user")
        withPassword("password")
        start()
    }


    @BeforeEach
    fun setup() {
        // Ensure the database is clean before each test]
        val createdDate = TestData.CREATED_DATE
        every { dateTimeProvider.now } returns Optional.of(createdDate)
        eligibilityCaseRepo.deleteAll()
    }

    @AfterEach
    fun setup2() {
        // Ensure the database is clean before each test]
        eligibilityCaseRepo.deleteAll()
    }

    @Test
    fun `eligible is true a  successfully save to db`() {
        coEvery { clientApiService.clientIdGet("clientId1", "correlationId1") } returns TestData.CLIENT
        coEvery { accountsApiService.getClientAccounts("clientId1", "correlationId1") } returns TestData.ACCOUNTS
        val a = runBlocking {
            eligibilityService.getEligibilityAndSave("clientId1", "correlationId1")
        }
        assertEquals(TestData.ELGIBILITY_RESPONSE_1, a)
        assertEquals(1, eligibilityCaseRepo.count())
        assertEquals(TestData.ELGIBILITY_CASE_1.clientId, eligibilityCaseRepo.findByClientId("clientId1").firstOrNull()?.clientId)
        assertEquals(TestData.ELGIBILITY_CASE_1.correlationId, eligibilityCaseRepo.findByClientId("clientId1").firstOrNull()?.correlationId)
    }

    @Test
    fun `eligible is false a  successfully save to db`() {
        eligibilityCaseRepo.count()
        coEvery { clientApiService.clientIdGet("clientId2", "correlationId2") } returns TestData.CLIENT_NO_ADULT
        coEvery { accountsApiService.getClientAccounts("clientId2", "correlationId2") } returns TestData.ACCOUNTS_EMPTY
        assertEquals(TestData.ELGIBILITY_RESPONSE_4, runBlocking {
            eligibilityService.getEligibilityAndSave("clientId2", "correlationId2")
        })
        assertEquals(1, eligibilityCaseRepo.count())
        assertEquals(TestData.ELGIBILITY_CASE_2.clientId, eligibilityCaseRepo.findByClientId("clientId2").firstOrNull()?.clientId )
        assertEquals(TestData.ELGIBILITY_CASE_2.correlationId, eligibilityCaseRepo.findByClientId("clientId2").firstOrNull()?.correlationId )
        assertEquals(TestData.ELGIBILITY_CASE_2.reasons, eligibilityCaseRepo.findByClientId("clientId2").firstOrNull()?.reasons )
    }

}
