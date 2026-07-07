package com.linkedin.notificationservice.config;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;

class KafkaConsumerConfigTest {

    private final KafkaConsumerConfig kafkaConsumerConfig = new KafkaConsumerConfig();

    @Test
    void createsPostCreatedConsumerFactoryAndListenerContainerFactory() {
        assertNotNull(kafkaConsumerConfig.postCreatedConsumerFactory());
        assertNotNull(kafkaConsumerConfig.postCreatedKafkaListenerContainerFactory());
    }

    @Test
    void createsPostLikedConsumerFactoryAndListenerContainerFactory() {
        assertNotNull(kafkaConsumerConfig.postLikedConsumerFactory());
        assertNotNull(kafkaConsumerConfig.postLikedKafkaListenerContainerFactory());
    }
}
