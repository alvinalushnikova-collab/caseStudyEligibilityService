package com.example.eligibility.config

import org.springframework.context.annotation.Configuration
import com.example.eligibility.model.Account
import com.example.eligibility.model.InternationalAccount
import com.example.eligibility.model.NationalAccount
import com.example.eligibility.model.Currency
import com.fasterxml.jackson.core.JsonParser
import com.fasterxml.jackson.databind.DeserializationContext
import com.fasterxml.jackson.databind.JsonDeserializer
import com.fasterxml.jackson.databind.JsonNode
import com.fasterxml.jackson.databind.module.SimpleModule
import org.springframework.boot.autoconfigure.jackson.Jackson2ObjectMapperBuilderCustomizer
import org.springframework.context.annotation.Bean
/**
 * Configuration class for customizing Jackson's object mapper.
 *
 * Registers a custom deserializer for the `Account` type, allowing polymorphic
 * deserialization of `InternationalAccount` and `NationalAccount` based on JSON structure.
 *
 * This configuration is applied globally to all JSON (de)serialization in the application.
 */
@Configuration
open class JacksonConfig {

    @Bean
    open fun jacksonCustomizer(): Jackson2ObjectMapperBuilderCustomizer {
        return Jackson2ObjectMapperBuilderCustomizer { jacksonObjectMapperBuilder ->
            val module = SimpleModule().apply {
                addDeserializer(Account::class.java, AccountDeserializer())
            }
            jacksonObjectMapperBuilder.modules(module)
        }
    }
}


class AccountDeserializer : JsonDeserializer<Account>() {
    override fun deserialize(p: JsonParser, ctxt: DeserializationContext): Account? {
        val node: JsonNode = p.codec.readTree(p)

        return when {
            node.has("iban") -> InternationalAccount()
                .iban(node["iban"].asText())
                .apply {
                    currency = Currency.valueOf(node["currency"].asText())
                    productId = node["product_id"].asText()
                    closingDate = node["closing_date"].asText()
                }

            node.has("prefix") -> NationalAccount()
                .prefix(node["prefix"].asText())
                .apply {
                    number = node["number"].asText()
                    bankCode = node["bank_code"].asText()
                    productId = node["product_id"].asText()
                    closingDate = node["closing_date"].asText()
                }

            else -> null
        }
    }
}