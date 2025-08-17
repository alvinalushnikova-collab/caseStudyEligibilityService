package com.example.eligibility.service

import com.example.eligibility.model.GetAccountsResponse

interface AccountsApi {

    suspend fun getClientAccounts(
        clientId: String?,
        correlationId: String?
    ): GetAccountsResponse
}