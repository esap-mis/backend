package ru.javavlsu.kb.esap.outbox.config

import org.apache.kafka.clients.admin.NewTopic
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.boot.kafka.autoconfigure.KafkaProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.kafka.config.TopicBuilder
import org.springframework.kafka.core.DefaultKafkaProducerFactory
import org.springframework.kafka.core.KafkaTemplate
import org.springframework.kafka.core.ProducerFactory
import org.springframework.scheduling.annotation.EnableScheduling

/**
 * OutboxKafkaConfig 23.12.2026 thewyolar
 * Copyright (c) 2026.
 */
@Configuration
@EnableScheduling
@EnableConfigurationProperties(OutboxProperties::class)
class OutboxKafkaConfig {

    @Bean
    @ConditionalOnProperty(name = ["outbox.kafka.enabled"], havingValue = "true")
    @ConditionalOnMissingBean
    fun outboxTopic(
        properties: OutboxProperties
    ): NewTopic {
        return TopicBuilder
            .name(properties.kafka.topic)
            .partitions(properties.kafka.partitionsCount)
            .replicas(properties.kafka.replicasCount)
            .build()
    }

    @Bean
    @ConditionalOnProperty(name = ["outbox.kafka.enabled"], havingValue = "true")
    @ConditionalOnMissingBean
    fun producerFactory(
        kafkaProperties: KafkaProperties
    ): ProducerFactory<String, String> {
        val properties = kafkaProperties.buildProducerProperties()
        return DefaultKafkaProducerFactory(properties)
    }

    @Bean
    @ConditionalOnProperty(name = ["outbox.kafka.enabled"], havingValue = "true")
    @ConditionalOnMissingBean
    fun kafkaTemplate(
        producerFactory: ProducerFactory<String, String>
    ): KafkaTemplate<String, String> {
        return KafkaTemplate(producerFactory)
    }
}