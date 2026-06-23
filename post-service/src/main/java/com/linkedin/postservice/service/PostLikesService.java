package com.linkedin.postservice.service;

/*
 * Copyright (c) 2026 Ramjee Prasad
 * Licensed under a custom Non-Commercial, Attribution, Share-Alike License.
 * See the LICENSE file in the project root for full license information.
 *
 * Project: linkdin-clone
 * Package: com.linkdin.postservice.service
 * Created by: Ashish Kushwaha on 13-06-2026 15:10
 * File: PostLikesService
 *
 * This source code is intended for educational and non-commercial purposes only.
 * Redistribution and use in source and binary forms, with or without modification,
 * are permitted provided that the following conditions are met:
 *   - Attribution must be given to the original author.
 *   - The code must be shared under the same license.
 *   - Commercial use is strictly prohibited.
 *
 */

import com.linkedin.commonevents.PostLiked;
import com.linkedin.postservice.auth.AuthContextHolder;
import com.linkedin.postservice.entity.Post;
import com.linkedin.postservice.entity.PostLikes;
import com.linkedin.postservice.repository.PostLikeRepository;
import com.linkedin.postservice.repository.PostRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.coyote.BadRequestException;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class PostLikesService {

    private final PostLikeRepository postLikeRepository;
    private final PostRepository postRepository;
    private final KafkaTemplate<Long, PostLiked> kafkaTemplate;

    @Transactional
    public void likePost(Long postId) throws BadRequestException {
        Long userId = AuthContextHolder.getCurrentUserId();
        log.info("User with id: {} liking the post with id: {}", userId, postId);

        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("Post not found with id: " + postId));

        boolean hasAlreadyLiked = postLikeRepository.existsByUserIdAndPostId(userId, postId);
        if (hasAlreadyLiked) {
            log.info("User with id: {} has already liked the post with id: {}", userId, postId);
            throw new BadRequestException("User has already liked the post");
        }

        PostLikes postLikes = PostLikes.builder()
                .userId(userId)
                .postId(postId)
                .build();

        postLikeRepository.save(postLikes);
        log.info("User with id: {} liked the post with id: {}", userId, postId);

        PostLiked postLiked = new PostLiked(
                postId,
                post.getUserId(),
                userId
        );
        kafkaTemplate.send("post-liked", postLiked);
    }

    @Transactional
    public void unlikePost(Long postId) throws BadRequestException {
        Long userId = AuthContextHolder.getCurrentUserId();
        log.info("User with id: {} unliking the post with id: {}", userId, postId);

        postRepository.findById(postId)
                .orElseThrow(() -> new RuntimeException("Post not found with id: " + postId));

        boolean hasAlreadyLiked = postLikeRepository.existsByUserIdAndPostId(userId, postId);
        if (!hasAlreadyLiked) {
            log.info("You cannot unlike the post you have not liked with user {} and post {}", userId, postId);
            throw new BadRequestException("User has not liked the post");
        }
        log.info("User with id: {} unliked the post with id: {}", userId, postId);
        postLikeRepository.deletePostLikesByUserIdAndPostId(userId, postId);
    }
}
