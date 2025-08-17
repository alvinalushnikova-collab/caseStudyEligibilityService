package com.example.eligibility.service

import com.example.eligibility.model.GetClientDetailResponse
import kotlinx.coroutines.reactor.awaitSingle
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import org.springframework.web.reactive.function.client.WebClient


@Service
class ClientApiService(
    @Value("\${api.key}")
    private val apiKey: String,
    @Value("\${http-endpoints.client}")
    private val endpoint: String,
    webClientBuilder: WebClient.Builder
) : ClientApi {
    private val webClient: WebClient = webClientBuilder.baseUrl(endpoint)
        .defaultHeaders { headers ->
            headers.putAll(
                mapOf(
                    "Accept" to listOf("application/json"),
                    "api-key" to listOf(apiKey)
                )
            )
        }.build()

    override suspend fun clientIdGet(
        clientId: String?,
        correlationId: String?
    ): GetClientDetailResponse {
        val url = "/client/$clientId"
        return webClient.get().uri(url)
            .retrieve().bodyToMono(GetClientDetailResponse::class.java).awaitSingle()

    }

}
