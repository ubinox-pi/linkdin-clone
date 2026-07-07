package com.linkedin.postservice.config;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class KafkaConfigTest {

    @Test
    void postCreatedTopicUsesExpectedNameAndPartitioning() {
        KafkaConfig kafkaConfig = new KafkaConfig();

        assertEquals("post-created", kafkaConfig.postCreated().name());
        assertEquals(3, kafkaConfig.postCreated().numPartitions());
        assertEquals(1, kafkaConfig.postCreated().replicationFactor());
    }

    @Test
    void postLikedTopicUsesExpectedNameAndPartitioning() {
        KafkaConfig kafkaConfig = new KafkaConfig();

        assertEquals("post-liked", kafkaConfig.postLiked().name());
        assertEquals(3, kafkaConfig.postLiked().numPartitions());
        assertEquals(1, kafkaConfig.postLiked().replicationFactor());
    }
}
