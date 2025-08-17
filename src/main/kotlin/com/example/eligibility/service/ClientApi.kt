package com.example.eligibility.service

import com.example.eligibility.model.GetClientDetailResponse

interface ClientApi {

    suspend fun clientIdGet(
        clientId: String?,
        correlationId: String?
    ): GetClientDetailResponse
}