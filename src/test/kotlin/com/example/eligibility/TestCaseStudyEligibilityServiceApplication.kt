package com.example.eligibility

import org.springframework.boot.fromApplication
import org.springframework.boot.with


fun main(args: Array<String>) {
	fromApplication<CaseStudyEligibilityServiceApplication>().with(TestcontainersConfiguration::class).run(*args)
}
