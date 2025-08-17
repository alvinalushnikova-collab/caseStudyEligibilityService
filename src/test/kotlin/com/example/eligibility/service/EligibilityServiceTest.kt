package com.example.eligibility.service

import com.example.eligibility.TestData
import com.example.eligibility.config.GlobalExceptionHandler
import com.example.eligibility.model.*
import com.example.eligibility.repository.EligibilityCaseRepo
import com.ninjasquad.springmockk.MockkBean
import io.mockk.*
import kotlinx.coroutines.runBlocking
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.Arguments
import org.junit.jupiter.params.provider.MethodSource
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.data.auditing.DateTimeProvider
import java.time.LocalDate
import java.util.Optional
import java.util.stream.Stream
import kotlin.test.assertEquals


@SpringBootTest(
    classes = [
        EligibilityService::class,
        GlobalExceptionHandler::class
    ],
    webEnvironment = SpringBootTest.WebEnvironment.MOCK
)
class EligibilityServiceTest(
) {
    @Autowired
    private lateinit var eligibilityService: EligibilityService

    @MockkBean
    private lateinit var clientApiService: ClientApi

    @MockkBean
    private lateinit var accountsApiService: AccountsApi

    @MockkBean
    private lateinit var eligibilityCaseRepo: EligibilityCaseRepo

    @MockkBean
    private lateinit var dateTimeProvider: DateTimeProvider


    @ParameterizedTest()
    @MethodSource("eligibleArgs")
    fun `test get eligibility of client`(
        client: GetClientDetailResponse,
        account: GetAccountsResponse,
        expected: GetEligibilityResponse
    ) {
        coEvery { clientApiService.clientIdGet("clientId", "correlationId") } returns client
        coEvery { accountsApiService.getClientAccounts("clientId", "correlationId") } returns account
        coEvery { eligibilityCaseRepo.save(any()) } answers { firstArg() }
        val createdDate = LocalDate.of(2025, 8, 17)
        every { dateTimeProvider.now } returns Optional.of(createdDate)
        val actual = runBlocking {
            eligibilityService.getEligibilityAndSave("clientId", "correlationId")
        }
        assertEquals(expected, actual)
    }

    companion object {

        @JvmStatic
        private fun eligibleArgs(): Stream<Arguments> {
            return Stream.of(
                Arguments.of(TestData.CLIENT, TestData.ACCOUNTS, TestData.ELGIBILITY_RESPONSE_1),
                Arguments.of(
                    TestData.CLIENT,
                    TestData.ACCOUNTS_EMPTY,
                    TestData.ELGIBILITY_RESPONSE_2
                ),
                Arguments.of(
                    TestData.CLIENT_NO_ADULT,
                    TestData.ACCOUNTS,
                    TestData.ELGIBILITY_RESPONSE_3
                ),
                Arguments.of(
                    TestData.CLIENT_NO_ADULT,
                    TestData.ACCOUNTS_EMPTY,
                    TestData.ELGIBILITY_RESPONSE_4
                )
            )
        }
    }

}
