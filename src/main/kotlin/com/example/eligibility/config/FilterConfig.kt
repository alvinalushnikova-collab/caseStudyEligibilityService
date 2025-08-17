package com.example.eligibility.config

import com.example.eligibility.filter.CorrelationIdFilter
import com.example.eligibility.filter.RequestResponseAuditFilter
import com.example.eligibility.repository.AuditLogRepo
import org.springframework.boot.web.servlet.FilterRegistrationBean
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

/**
 * Configuration class for registering the request/response logging filter.
 *
 * Registers a `RequestResponseLoggingFilter` bean that logs HTTP requests and responses
 * for all URL patterns. The filter uses `AuditLogRepo` to persist audit log entries.
 *
 * @param auditLogRepo Repository for storing audit log entries.
 */
@Configuration
open class FilterConfig(private val auditLogRepo: AuditLogRepo,) {
    @Bean
    open fun loggingFilter(): FilterRegistrationBean<RequestResponseAuditFilter?> {
        val registrationBean = FilterRegistrationBean<RequestResponseAuditFilter?>()
        registrationBean.filter = RequestResponseAuditFilter(
            auditLogRepo = auditLogRepo
        )
        registrationBean.addUrlPatterns("/*")
        return registrationBean
    }
    @Bean
    open fun correlationIdFilter(): FilterRegistrationBean<CorrelationIdFilter?> {
        val registrationBean = FilterRegistrationBean<CorrelationIdFilter?>()
        registrationBean.filter = CorrelationIdFilter()
        registrationBean.addUrlPatterns("/*")
        return registrationBean
    }
}