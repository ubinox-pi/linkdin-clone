package com.linkedin.postservice.controller;

import com.linkedin.postservice.service.PostLikesService;
import org.apache.coyote.BadRequestException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class PostLikeControllerTest {

    private PostLikesService postLikesService;
    private PostLikeController postLikeController;

    @BeforeEach
    void setUp() {
        postLikesService = mock(PostLikesService.class);
        postLikeController = new PostLikeController(postLikesService);
    }

    @Test
    void likePostReturnsNoContent() throws BadRequestException {
        ResponseEntity<Void> response = postLikeController.likePost(99L);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        verify(postLikesService).likePost(99L);
    }

    @Test
    void unlikePostReturnsNoContent() throws BadRequestException {
        ResponseEntity<Void> response = postLikeController.unlikePost(99L);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        verify(postLikesService).unlikePost(99L);
    }
}
