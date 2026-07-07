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

import com.linkedin.commonevents.PostCreated;
import com.linkedin.postservice.auth.AuthContextHolder;
import com.linkedin.postservice.client.ConnectionServiceClient;
import com.linkedin.postservice.client.UploaderServiceClient;
import com.linkedin.postservice.dto.PersonDto;
import com.linkedin.postservice.dto.PostCreateRequestDto;
import com.linkedin.postservice.dto.PostDto;
import com.linkedin.postservice.entity.Post;
import com.linkedin.postservice.exception.ResourceNotFoundException;
import com.linkedin.postservice.repository.PostRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.modelmapper.ModelMapper;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
public class PostService {
    private final PostRepository postRepository;
    private final ModelMapper modelMapper;
    private final ConnectionServiceClient connectionServiceClient;
    private final KafkaTemplate<Long, PostCreated> postCreatedKafkaTemplate;
    private final UploaderServiceClient uploaderServiceClient;

    public PostDto createPost(
            PostCreateRequestDto postCreateRequestDto,
            MultipartFile file
    ) {
        Long userId = AuthContextHolder.getCurrentUserId();
        String imageUrl = uploaderServiceClient.uploadFile(file).getBody();

        log.info("Creating post for user: {}", userId);
        Post post = modelMapper.map(postCreateRequestDto, Post.class);
        post.setUserId(userId);
        post.setImageUrl(imageUrl);
        post = postRepository.save(post);

        List<PersonDto> personDtoList = connectionServiceClient.getFirstDegreeConnections(userId);
        log.info("First degree connections for user: {} are: {}", userId, personDtoList);

        // sends notification to all the first degree connections
        for (PersonDto person : personDtoList) {
            PostCreated postCreated = new PostCreated(
                    userId,
                    post.getId(),
                    person.getId(),
                    post.getContent()
            );
            postCreatedKafkaTemplate.send("post-created", postCreated);
        }

        // TODO: Remove in future
        {
            PostCreated postCreated = new PostCreated(
                    userId,
                    post.getId(),
                    1L,
                    post.getContent()
            );
            postCreatedKafkaTemplate.send("post-created", postCreated);
        }

        return modelMapper.map(modelMapper.map(post, PostDto.class), PostDto.class);
    }

    public PostDto getPostById(Long postId) {
        log.info("Getting post by id: {}", postId);

        Long userId = AuthContextHolder.getCurrentUserId();

        // TODO: Remove in future
        // calls the Connections service from the post-service and pass the user id inside the headers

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
