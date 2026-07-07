package com.linkedin.userservice.config;

import org.apache.kafka.clients.admin.NewTopic;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class KafkaConfigTest {

    @Test
    void userCreatedTopicUsesExpectedNameAndPartitioning() {
        NewTopic topic = new KafkaConfig().userCreatedTopic();

        assertEquals("user-created", topic.name());
        assertEquals(3, topic.numPartitions());
        assertEquals(1, topic.replicationFactor());
    }
}
