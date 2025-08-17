package com.example.eligibility.model

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.SequenceGenerator
import java.time.LocalDateTime
/**
 * Entity representing an audit log entry for eligibility operations.
 *
 * Stores information about API requests and responses, including:
 * - Unique identifier (`id`)
 * - Timestamp of creation (`created`)
 * - Status code of the operation (`status`)
 * - Request or response body (`body`)
 * - Associated client identifier (`clientId`)
 * - Correlation ID for tracking requests (`correlationId`)
 */
@Entity
class AuditLog(
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "audit_log_seq")
    @SequenceGenerator(
        name = "audit_log_seq",
        sequenceName = "audit_log_seq",
        allocationSize = 1
    )
    val id: Long? = null,
    val created: LocalDateTime = LocalDateTime.now(),
    var status: Int? = null,
    var body: String? = null,
    @Column(name = "client_id")
    val clientId: String,
    @Column(name = "correlation_id")
    var correlationId: String,
) {

}