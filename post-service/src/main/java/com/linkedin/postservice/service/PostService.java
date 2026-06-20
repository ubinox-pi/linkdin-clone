package com.linkedin.postservice.service;

/*
 * Copyright (c) 2026 Ramjee Prasad
 * Licensed under a custom Non-Commercial, Attribution, Share-Alike License.
 * See the LICENSE file in the project root for full license information.
 *
 * Project: linkdin-clone
 * Package: com.linkdin.postservice.service
 * Created by: Ashish Kushwaha on 13-06-2026 13:58
 * File: PostService
 *
 * This source code is intended for educational and non-commercial purposes only.
 * Redistribution and use in source and binary forms, with or without modification,
 * are permitted provided that the following conditions are met:
 *   - Attribution must be given to the original author.
 *   - The code must be shared under the same license.
 *   - Commercial use is strictly prohibited.
 *
 */

import com.linkedin.postservice.auth.AuthContextHolder;
import com.linkedin.postservice.client.ConnectionServiceClient;
import com.linkedin.postservice.dto.PersonDto;
import com.linkedin.postservice.dto.PostCreateRequestDto;
import com.linkedin.postservice.dto.PostDto;
import com.linkedin.postservice.entity.Post;
import com.linkedin.postservice.exception.ResourceNotFoundException;
import com.linkedin.postservice.repository.PostRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class PostService {
    private final PostRepository postRepository;
    private final ModelMapper modelMapper;
    private final ConnectionServiceClient connectionServiceClient;

    public PostDto createPost(PostCreateRequestDto postCreateRequestDto, Long userId) {
        log.info("Creating post for user: {}", userId);
        Post post = modelMapper.map(postCreateRequestDto, Post.class);
        post.setUserId(userId);

        return modelMapper.map(postRepository.save(post), PostDto.class);
    }

    public PostDto getPostById(Long postId) {
        log.info("Getting post by id: {}", postId);

        Long userId = AuthContextHolder.getCurrentUserId();

        // TODO: Remove in future
        // calls the Connections service from the post-service and pass the user id inside the headers

        List<PersonDto> personDtoList = connectionServiceClient.getFirstDegreeConnections(userId);


        return modelMapper.map(postRepository.findById(postId)
                .orElseThrow(() -> new ResourceNotFoundException("Post not found with id: " + postId)), PostDto.class);
    }

    public List<PostDto> getAllPostOfUser(Long userId) {
        log.info("Getting all posts for user: {}", userId);
        List<Post> posts = postRepository.findPostByUserId(userId);

        return posts.stream()
                .map(post -> modelMapper.map(post, PostDto.class))
                .toList();
    }
}
