package com.example.eligibility

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.cache.annotation.EnableCaching
import org.springframework.data.jpa.repository.config.EnableJpaRepositories
import org.springframework.scheduling.annotation.EnableScheduling

@SpringBootApplication
@EnableScheduling
@EnableCaching
@EnableJpaRepositories
class CaseStudyEligibilityServiceApplication
fun main(args: Array<String>) {
	runApplication<CaseStudyEligibilityServiceApplication>(*args)
}
