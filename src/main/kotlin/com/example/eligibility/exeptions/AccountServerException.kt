package com.example.eligibility.exeptions

import org.springframework.http.HttpStatusCode

class AccountServerException(message: String, code: HttpStatusCode): ApplicationException("Account not found: $message", code ) {

}