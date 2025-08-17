package com.example.eligibility.repository

import com.example.eligibility.model.AuditLog
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository

@Repository
interface AuditLogRepo : JpaRepository<AuditLog, Long>

