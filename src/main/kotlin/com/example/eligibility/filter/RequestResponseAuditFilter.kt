package com.example.eligibility.filter

import com.example.eligibility.model.AuditLog
import com.example.eligibility.repository.AuditLogRepo
import jakarta.servlet.Filter
import jakarta.servlet.FilterChain
import jakarta.servlet.ServletRequest
import jakarta.servlet.ServletResponse
import jakarta.servlet.annotation.WebFilter
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.web.util.ContentCachingRequestWrapper
import org.springframework.web.util.ContentCachingResponseWrapper

@WebFilter(urlPatterns = arrayOf("/*"))
class RequestResponseAuditFilter(
    private val auditLogRepo: AuditLogRepo,
) : Filter {
    override fun doFilter(request: ServletRequest?, response: ServletResponse?, chain: FilterChain) {
        val wrappedRequest = ContentCachingRequestWrapper((request as HttpServletRequest?)!!)
        val wrappedResponse = ContentCachingResponseWrapper((response as HttpServletResponse?)!!)
        auditLogRepo.save(
            AuditLog(
                body = String(wrappedRequest.contentAsByteArray),
                clientId = wrappedRequest.getHeader("clientId"),
                correlationId = wrappedRequest.getHeader("correlation-id")
            )
        )

        chain.doFilter(wrappedRequest, wrappedResponse)

        auditLogRepo.save(
            AuditLog(
                body = String(wrappedResponse.contentAsByteArray),
                status = wrappedResponse.status,
                clientId = wrappedRequest.getHeader("clientId"),
                correlationId = wrappedRequest.getHeader("correlation-id")
            )
        )

        wrappedResponse.copyBodyToResponse()

    }
}