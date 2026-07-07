package com.linkedin.notificationservice.consumer;

/*
 * Copyright (c) 2026 Ramjee Prasad
 * Licensed under a custom Non-Commercial, Attribution, Share-Alike License.
 * See the LICENSE file in the project root for full license information.
 *
 * Project: linkdin-clone
 * Package: com.linkedin.notificationservice.consumer
 * Created by: Ashish Kushwaha on 23-06-2026 11:49
 * File: PostConsumer
 *
 * This source code is intended for educational and non-commercial purposes only.
 * Redistribution and use in source and binary forms, with or without modification,
 * are permitted provided that the following conditions are met:
 *   - Attribution must be given to the original author.
 *   - The code must be shared under the same license.
 *   - Commercial use is strictly prohibited.
 *
 */

import com.linkedin.commonevents.PostCreated;
import com.linkedin.commonevents.PostLiked;
import com.linkedin.notificationservice.entity.Notification;
import com.linkedin.notificationservice.service.NotificationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class PostConsumer {

    private final NotificationService notificationService;

    @KafkaListener(topics = "post-created", containerFactory = "postCreatedKafkaListenerContainerFactory")
    public void consumePostCreated(PostCreated postCreated) {
        log.info("Received post created event: {}", postCreated);

        String message = String.format("your connection with id: %s has created a post with id: %s",
                postCreated.getOwnerId(), postCreated.getPostId());

        Notification notification = Notification.builder()
                .userId(postCreated.getUserId())
                .message(message)
                .build();

        notificationService.addNotification(notification);
    }

    @KafkaListener(topics = "post-liked", containerFactory = "postLikedKafkaListenerContainerFactory")
    public void consumePostLiked(PostLiked postLiked) {
        log.info("Received post liked event: {}", postLiked);

        String message = String.format("User with id: %s has liked your post with id: %s",
                postLiked.getUserId(), postLiked.getPostId());

        Notification notification = Notification.builder()
                .userId(postLiked.getOwnerId())
                .message(message)
                .build();

        notificationService.addNotification(notification);
    }
}
