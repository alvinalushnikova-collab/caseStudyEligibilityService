package com.example.eligibility.config

import com.example.eligibility.model.GetAccountsResponse
import com.example.eligibility.model.GetClientDetailResponse
import com.example.eligibility.service.AccountsApi
import com.example.eligibility.service.ClientApi
import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.context.annotation.Primary
import org.springframework.context.annotation.Profile
import org.springframework.core.io.ClassPathResource
import org.springframework.web.reactive.function.client.WebClientResponseException

@Configuration
@Profile("mockAll")
class MockServiceConfiguration(
    private val objectMapper: ObjectMapper,
) {

    @Bean
    @Primary
     fun accountService(): AccountsApi? {
        return MockAccountService(objectMapper)
    }

    @Bean
    @Primary
     fun clientService(): ClientApi? {
        return MockClientService(objectMapper)
    }


}

class MockClientService(
    private val objectMapper: ObjectMapper
) : ClientApi {
    override suspend fun clientIdGet(
        clientId: String?,
        correlationId: String?
    ): GetClientDetailResponse {
        val resource = ClassPathResource("/static/client.json")
        val response = ObjectMapper().readValue(resource.inputStream, GetClientDetailResponse::class.java)
        return response
    }
}

class MockAccountService(
    private val objectMapper: ObjectMapper
) : AccountsApi {
    override suspend fun getClientAccounts(
        clientId: String?,
        correlationId: String?
    ): GetAccountsResponse {
        val resource = ClassPathResource("/static/accounts.json")
        val response = objectMapper.readValue(resource.inputStream, GetAccountsResponse::class.java)
        return response
    }
}

