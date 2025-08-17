package com.example.eligibility.service

import com.example.eligibility.model.GetAccountsResponse
import kotlinx.coroutines.reactor.awaitSingle
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import org.springframework.web.reactive.function.client.WebClient

@Service
class AccountsApiService(
    @Value("\${api.key}")
    private val apiKey: String,
    @Value("\${http-endpoints.account}")
    private val endpoint: String,
    webClientBuilder: WebClient.Builder
): AccountsApi {
    private val webClient: WebClient = webClientBuilder.baseUrl(endpoint)
        .defaultHeaders { headers ->
            headers.putAll(
                mapOf(
                    "Accept" to listOf("application/json"),
                    "api-key" to listOf(apiKey)
                )
            )
        }.build()

    override suspend fun getClientAccounts(
        clientId: String?,
        correlationId: String?
    ): GetAccountsResponse {
        val url = "/client/$clientId"
        return webClient.get().uri(url, clientId)
            .retrieve().bodyToMono(GetAccountsResponse::class.java).awaitSingle()
    }

}