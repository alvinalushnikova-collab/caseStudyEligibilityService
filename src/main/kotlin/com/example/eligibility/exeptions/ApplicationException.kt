package com.example.eligibility.exeptions

import org.springframework.http.HttpStatusCode

open class ApplicationException(message: String, val code: HttpStatusCode): RuntimeException(message)