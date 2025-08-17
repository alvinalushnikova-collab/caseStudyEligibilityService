package com.example.eligibility.repository

import com.example.eligibility.model.EligibilityCase
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository


@Repository
interface EligibilityCaseRepo : JpaRepository<EligibilityCase, Long>{
    fun findByClientId(clientId: String): List<EligibilityCase>

}