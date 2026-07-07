package com.linkedin.postservice.service;

import com.linkedin.commonevents.PostLiked;
import com.linkedin.postservice.auth.AuthContextTestUtils;
import com.linkedin.postservice.entity.Post;
import com.linkedin.postservice.entity.PostLikes;
import com.linkedin.postservice.repository.PostLikeRepository;
import com.linkedin.postservice.repository.PostRepository;
import org.apache.coyote.BadRequestException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PostLikesServiceTest {

    @Mock
    private PostLikeRepository postLikeRepository;

    @Mock
    private PostRepository postRepository;

    @Mock
    private KafkaTemplate<Long, PostLiked> kafkaTemplate;

    private PostLikesService postLikesService;

    @BeforeEach
    void setUp() {
        postLikesService = new PostLikesService(postLikeRepository, postRepository, kafkaTemplate);
        AuthContextTestUtils.setCurrentUserId(10L);
    }

    @AfterEach
    void tearDown() {
        AuthContextTestUtils.clear();
    }

    @Test
    void likePostStoresLikeAndPublishesNotificationEvent() throws BadRequestException {
        when(postRepository.findById(99L)).thenReturn(Optional.of(Post.builder()
                .id(99L)
                .userId(20L)
                .content("Post")
                .build()));
        when(postLikeRepository.existsByUserIdAndPostId(10L, 99L)).thenReturn(false);

        postLikesService.likePost(99L);

        ArgumentCaptor<PostLikes> likeCaptor = ArgumentCaptor.forClass(PostLikes.class);
        verify(postLikeRepository).save(likeCaptor.capture());
        assertEquals(10L, likeCaptor.getValue().getUserId());
        assertEquals(99L, likeCaptor.getValue().getPostId());

        ArgumentCaptor<PostLiked> eventCaptor = ArgumentCaptor.forClass(PostLiked.class);
        verify(kafkaTemplate).send(eq("post-liked"), eventCaptor.capture());
        assertEquals(99L, eventCaptor.getValue().getPostId());
        assertEquals(20L, eventCaptor.getValue().getOwnerId());
        assertEquals(10L, eventCaptor.getValue().getUserId());
    }

    @Test
    void likePostRejectsDuplicateLike() {
        when(postRepository.findById(99L)).thenReturn(Optional.of(Post.builder()
                .id(99L)
                .userId(20L)
                .build()));
        when(postLikeRepository.existsByUserIdAndPostId(10L, 99L)).thenReturn(true);

        assertThrows(BadRequestException.class, () -> postLikesService.likePost(99L));

        verify(postLikeRepository, never()).save(any());
        verify(kafkaTemplate, never()).send(eq("post-liked"), any(PostLiked.class));
    }

    @Test
    void unlikePostDeletesExistingLike() throws BadRequestException {
        when(postRepository.findById(99L)).thenReturn(Optional.of(Post.builder().id(99L).build()));
        when(postLikeRepository.existsByUserIdAndPostId(10L, 99L)).thenReturn(true);

        postLikesService.unlikePost(99L);

        verify(postLikeRepository).deletePostLikesByUserIdAndPostId(10L, 99L);
    }

    @Test
    void unlikePostRejectsWhenUserHasNotLikedPost() {
        when(postRepository.findById(99L)).thenReturn(Optional.of(Post.builder().id(99L).build()));
        when(postLikeRepository.existsByUserIdAndPostId(10L, 99L)).thenReturn(false);

        assertThrows(BadRequestException.class, () -> postLikesService.unlikePost(99L));

        verify(postLikeRepository, never()).deletePostLikesByUserIdAndPostId(10L, 99L);
    }
}
