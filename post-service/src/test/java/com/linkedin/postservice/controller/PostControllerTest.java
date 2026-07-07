package com.linkedin.postservice.controller;

import com.linkedin.postservice.dto.PostCreateRequestDto;
import com.linkedin.postservice.dto.PostDto;
import com.linkedin.postservice.service.PostService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PostControllerTest {

    private PostService postService;
    private PostController postController;

    @BeforeEach
    void setUp() {
        postService = mock(PostService.class);
        postController = new PostController(postService);
    }

    @Test
    void createPostReturnsCreatedPost() {
        PostCreateRequestDto request = new PostCreateRequestDto();
        MultipartFile file = mock(MultipartFile.class);
        PostDto postDto = postDto(99L, "Content", 10L);
        when(postService.createPost(request, file)).thenReturn(postDto);

        ResponseEntity<PostDto> response = postController.createPost(request, file);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertSame(postDto, response.getBody());
        verify(postService).createPost(request, file);
    }

    @Test
    void getPostReturnsPost() {
        PostDto postDto = postDto(99L, "Content", 10L);
        when(postService.getPostById(99L)).thenReturn(postDto);

        ResponseEntity<PostDto> response = postController.getPost(99L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(postDto, response.getBody());
    }

    @Test
    void getAllPostOfUserReturnsPosts() {
        List<PostDto> posts = List.of(postDto(1L, "First", 10L), postDto(2L, "Second", 10L));
        when(postService.getAllPostOfUser(10L)).thenReturn(posts);

        ResponseEntity<List<PostDto>> response = postController.getAllPostOfUser(10L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertSame(posts, response.getBody());
    }

    private static PostDto postDto(Long id, String content, Long userId) {
        PostDto dto = new PostDto();
        dto.setId(id);
        dto.setContent(content);
        dto.setUserId(userId);
        return dto;
    }
}
