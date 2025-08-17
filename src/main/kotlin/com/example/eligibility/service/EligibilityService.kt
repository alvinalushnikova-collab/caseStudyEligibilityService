package com.example.eligibility.service

import com.example.eligibility.exeptions.ClientServerException
import com.example.eligibility.model.EligibilityCase
import com.example.eligibility.model.GetAccountsResponse
import com.example.eligibility.model.GetClientDetailResponse
import com.example.eligibility.model.GetEligibilityResponse
import com.example.eligibility.repository.EligibilityCaseRepo
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.web.reactive.function.client.WebClientResponseException
import java.time.LocalDate

@Service
class EligibilityService(
    private val clientApiService: ClientApi,
    private val accountsApiService: AccountsApi,
    private val eligibilityCaseRepo: EligibilityCaseRepo
) {
    private val logger: Logger = LoggerFactory.getLogger(EligibilityService::class.java)
    suspend fun getEligibilityAndSave(clientId: String, correlationId: String): GetEligibilityResponse {
        val eligibilityResponse = getEligibility(clientId, correlationId)
        val eligibilityCase = EligibilityCase(
            clientId = clientId,
            correlationId = correlationId,
            eligible = eligibilityResponse.eligible,
            reasons = eligibilityResponse.reasons?.joinToString(", ")
        )
        eligibilityCaseRepo.save<EligibilityCase>(eligibilityCase)

        return eligibilityResponse
    }

    private suspend fun getEligibility(clientId: String, correlationId: String): GetEligibilityResponse {
        val clientInfo = getClientInfo(clientId, correlationId)
        val accounts = getAccounts(clientId, correlationId)
        val resp = GetEligibilityResponse(false)
        val clientEligibility = LocalDate.parse(clientInfo.birthDate) <= LocalDate.now().minusYears(18)
        val hasAccounts = accounts.accounts.isNotEmpty()
        if(clientEligibility && hasAccounts) {
            resp.eligible = true
            return resp
        }
        if (!clientEligibility) {
            resp.reasons = listOf(GetEligibilityResponse.ReasonsEnum.ADULT)
        }
        if (!hasAccounts) {
            resp.reasons = resp.reasons + listOf(GetEligibilityResponse.ReasonsEnum.ACCOUNT)
        }
        return resp
    }

    suspend fun getClientInfo(clientId: String, correlationId: String): GetClientDetailResponse {
        try {
            return clientApiService.clientIdGet(clientId, correlationId)
        } catch (e: WebClientResponseException) {
            logger.error("Error fetching client info for clientId: $clientId, correlationId: $correlationId", e)
            throw ClientServerException(e.responseBodyAsString, e.statusCode)
        }
    }

    suspend fun getAccounts(clientId: String, correlationId: String): GetAccountsResponse {
        try {
            return accountsApiService.getClientAccounts(clientId, correlationId)
        } catch (e: WebClientResponseException) {
            logger.error("Error fetching accounts for clientId: $clientId, correlationId: $correlationId", e)
            throw ClientServerException(e.responseBodyAsString, e.statusCode)
        }
    }
}