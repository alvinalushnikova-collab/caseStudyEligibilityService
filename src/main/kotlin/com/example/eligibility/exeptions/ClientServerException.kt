package com.example.eligibility.exeptions

import org.springframework.http.HttpStatusCode

class ClientServerException(message: String, code: HttpStatusCode): ApplicationException("Client server: $message", code )