package com.example.eligibility.model

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.SequenceGenerator
import java.time.LocalDateTime
import java.util.UUID

/**
 * Entity representing an eligibility case for a client.
 *
 * Stores information about the eligibility evaluation, including:
 * - Unique identifier (`id`)
 * - Client identifier (`clientId`)
 * - Timestamp of creation (`created`)
 * - Eligibility status (`eligible`)
 * - Reasons for ineligibility (`reasons`)
 * - Correlation ID for tracking requests (`correlationId`)
 */
@Entity
class EligibilityCase(
    @Id
    @GeneratedValue(strategy = GenerationType.SEQUENCE, generator = "eligibility_case_seq")
    @SequenceGenerator(
        name = "eligibility_case_seq",
        sequenceName = "eligibility_case_seq",
        allocationSize = 1
    )
    val id: Long? = null,
    @Column(name = "client_id")
    val clientId: String,
    val created: LocalDateTime = LocalDateTime.now(),
    var eligible: Boolean,
    @Column(nullable = true)
    var reasons: String? = null,
    @Column(name = "correlation_id")
    var correlationId: String,
) {


    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (other !is EligibilityCase) return false
        return id == other.id
    }

    override fun hashCode(): Int {
        var result = id?.hashCode() ?: 0
        return result
    }
}

