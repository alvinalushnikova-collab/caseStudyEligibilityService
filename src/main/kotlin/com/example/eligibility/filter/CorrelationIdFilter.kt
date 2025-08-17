package com.example.eligibility.filter

import jakarta.servlet.Filter
import jakarta.servlet.FilterChain
import jakarta.servlet.ServletRequest
import jakarta.servlet.ServletResponse
import jakarta.servlet.annotation.WebFilter
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.slf4j.Logger
import org.slf4j.LoggerFactory

@WebFilter(urlPatterns = arrayOf("/*"))
class CorrelationIdFilter() : Filter {
    override fun doFilter(request: ServletRequest?, response: ServletResponse?, chain: FilterChain) {
        if(request is HttpServletRequest && response is HttpServletResponse) {
            val corrId = request.getHeader("correlation-id")
            chain.doFilter(request, response)
            response.addHeader("correlation-id", corrId)
        }else{
            chain.doFilter(request, response)
        }

    }
}