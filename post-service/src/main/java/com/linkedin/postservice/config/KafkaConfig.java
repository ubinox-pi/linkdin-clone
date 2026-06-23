package com.linkedin.postservice.config;

/*
 * Copyright (c) 2026 Ramjee Prasad
 * Licensed under a custom Non-Commercial, Attribution, Share-Alike License.
 * See the LICENSE file in the project root for full license information.
 *
 * Project: linkdin-clone
 * Package: com.linkedin.postservice.config
 * Created by: Ashish Kushwaha on 20-06-2026 15:10
 * File: KafkaConfig
 *
 * This source code is intended for educational and non-commercial purposes only.
 * Redistribution and use in source and binary forms, with or without modification,
 * are permitted provided that the following conditions are met:
 *   - Attribution must be given to the original author.
 *   - The code must be shared under the same license.
 *   - Commercial use is strictly prohibited.
 *
 */

import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaConfig {

    @Bean
    public NewTopic postCreated() {
        return TopicBuilder.name("post-created")
                .partitions(3)
                .replicas(1)
                .build();
    }

    @Bean
    public NewTopic postLiked() {
        return TopicBuilder.name("post-liked")
                .partitions(3)
                .replicas(1)
                .build();
    }
}
