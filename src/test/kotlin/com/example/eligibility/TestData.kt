package com.example.eligibility

import com.example.eligibility.model.Account
import com.example.eligibility.model.Client
import com.example.eligibility.model.Currency
import com.example.eligibility.model.EligibilityCase
import com.example.eligibility.model.GetAccountsResponse
import com.example.eligibility.model.GetClientDetailResponse
import com.example.eligibility.model.GetEligibilityResponse
import com.example.eligibility.model.InternationalAccount
import java.time.LocalDateTime

object TestData {

    val ELIGIBILITY_RESPONSE = GetEligibilityResponse(true)
    val CLIENT =
        GetClientDetailResponse("2007-08-15", "Filip", GetClientDetailResponse.GenderEnum.M, false, "Moravec")
    val CLIENT_NO_ADULT =
        GetClientDetailResponse("2020-08-15", "Filip", GetClientDetailResponse.GenderEnum.M, false, "Moravec")
    val ACCOUNTS = GetAccountsResponse(
        Client().forename("Filip").surname("Moravec").clientId("1234-56-78-90.12.34.567890")
    ).accounts(
        arrayListOf<Account>(
            InternationalAccount().iban("DE89370400440532013000").currency(Currency.EUR).productId("SB0_22291")
                .closingDate("2025-12-31")
        ),
    )
    val ACCOUNTS_EMPTY = GetAccountsResponse(
        Client().forename("Filip").surname("Moravec").clientId("1234-56-78-90.12.34.567890")
    ).accounts(
        arrayListOf<Account>(),
    )
    val ELGIBILITY_RESPONSE_1 = GetEligibilityResponse(true)
    val ELGIBILITY_RESPONSE_2 = GetEligibilityResponse(false).reasons(listOf( GetEligibilityResponse.ReasonsEnum.ACCOUNT))
    val ELGIBILITY_RESPONSE_3 = GetEligibilityResponse(false).reasons(listOf(GetEligibilityResponse.ReasonsEnum.ADULT))
    val ELGIBILITY_RESPONSE_4 = GetEligibilityResponse(false).reasons(listOf(GetEligibilityResponse.ReasonsEnum.ADULT, GetEligibilityResponse.ReasonsEnum.ACCOUNT))
    val CREATED_DATE = LocalDateTime.of(2025, 8, 17, 23, 59, 59)
    val ELGIBILITY_CASE_1 = EligibilityCase(
        id = 1L,
        clientId = "clientId1",
        created = LocalDateTime.of(2025, 8, 17, 23, 59, 59),
        eligible = true,
        correlationId = "correlationId1"
    )
    val ELGIBILITY_CASE_2 = EligibilityCase(
        id = 2L,
        clientId = "clientId2",
        created = LocalDateTime.of(2025, 8, 17, 23, 59, 59),
        eligible = false,
        correlationId = "correlationId2",
        reasons = "NO_ADULT, NO_ACCOUNT"
    )


}
