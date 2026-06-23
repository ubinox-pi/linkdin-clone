package com.linkedin.notificationservice.config;

import com.linkedin.commonevents.PostCreated;
import com.linkedin.commonevents.PostLiked;
import org.apache.kafka.clients.consumer.ConsumerConfig;
import org.apache.kafka.common.serialization.LongDeserializer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.ConcurrentKafkaListenerContainerFactory;
import org.springframework.kafka.core.ConsumerFactory;
import org.springframework.kafka.core.DefaultKafkaConsumerFactory;
import org.springframework.kafka.support.serializer.JsonDeserializer;

import java.util.HashMap;
import java.util.Map;

/*
 * Copyright (c) 2026 Ramjee Prasad
 * Licensed under a custom Non-Commercial, Attribution, Share-Alike License.
 * See the LICENSE file in the project root for full license information.
 *
 * Project: linkdin-clone
 * Package: com.linkedin.notificationservice.config
 * Created by: Ashish Kushwaha on 03-07-2026 15:11
 * File: KafkaConsumerConfig
 *
 * This source code is intended for educational and non-commercial purposes only.
 * Redistribution and use in source and binary forms, with or without modification,
 * are permitted provided that the following conditions are met:
 *   - Attribution must be given to the original author.
 *   - The code must be shared under the same license.
 *   - Commercial use is strictly prohibited.
 *
 */
@Configuration
public class KafkaConsumerConfig {

    @Bean
    public ConcurrentKafkaListenerContainerFactory<Long, PostCreated>
    postCreatedKafkaListenerContainerFactory() {

        ConcurrentKafkaListenerContainerFactory<Long, PostCreated> factory =
                new ConcurrentKafkaListenerContainerFactory<>();

        factory.setConsumerFactory(postCreatedConsumerFactory());

        return factory;
    }

    @Bean
    public ConsumerFactory<Long, PostCreated> postCreatedConsumerFactory() {

        JsonDeserializer<PostCreated> deserializer =
                new JsonDeserializer<>(PostCreated.class);

        deserializer.addTrustedPackages("com.linkedin.commonevents");

        return new DefaultKafkaConsumerFactory<>(
                consumerProps(),
                new LongDeserializer(),
                deserializer
        );
    }

    private Map<String, Object> consumerProps() {
        Map<String, Object> props = new HashMap<>();

        props.put(
                ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG,
                "kafka:9092"
        );

        props.put(
                ConsumerConfig.GROUP_ID_CONFIG,
                "notification-service-group"
        );

        return props;
    }

    @Bean
    public ConcurrentKafkaListenerContainerFactory<Long, PostLiked>
    postLikedKafkaListenerContainerFactory() {

        ConcurrentKafkaListenerContainerFactory<Long, PostLiked> factory =
                new ConcurrentKafkaListenerContainerFactory<>();

        factory.setConsumerFactory(postLikedConsumerFactory());

        return factory;
    }

    @Bean
    public ConsumerFactory<Long, PostLiked> postLikedConsumerFactory() {

        JsonDeserializer<PostLiked> deserializer =
                new JsonDeserializer<>(PostLiked.class);

        deserializer.addTrustedPackages("com.linkedin.commonevents");

        return new DefaultKafkaConsumerFactory<>(
                consumerProps(),
                new LongDeserializer(),
                deserializer
        );
    }
}
