package com.linkedin.postservice.service;

import com.linkedin.commonevents.PostCreated;
import com.linkedin.postservice.auth.AuthContextTestUtils;
import com.linkedin.postservice.client.ConnectionServiceClient;
import com.linkedin.postservice.client.UploaderServiceClient;
import com.linkedin.postservice.dto.PersonDto;
import com.linkedin.postservice.dto.PostCreateRequestDto;
import com.linkedin.postservice.dto.PostDto;
import com.linkedin.postservice.entity.Post;
import com.linkedin.postservice.exception.ResourceNotFoundException;
import com.linkedin.postservice.repository.PostRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.atLeast;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PostServiceTest {

    @Mock
    private PostRepository postRepository;

    @Mock
    private ConnectionServiceClient connectionServiceClient;

    @Mock
    private KafkaTemplate<Long, PostCreated> postCreatedKafkaTemplate;

    @Mock
    private UploaderServiceClient uploaderServiceClient;

    @Mock
    private MultipartFile file;

    private PostService postService;

    @BeforeEach
    void setUp() {
        postService = new PostService(
                postRepository,
                new ModelMapper(),
                connectionServiceClient,
                postCreatedKafkaTemplate,
                uploaderServiceClient
        );
        AuthContextTestUtils.setCurrentUserId(10L);
    }

    @AfterEach
    void tearDown() {
        AuthContextTestUtils.clear();
    }

    @Test
    void createPostStoresCurrentUserImageUrlAndPublishesToConnections() {
        PostCreateRequestDto request = new PostCreateRequestDto();
        request.setContent("Hello LinkedIn");
        when(uploaderServiceClient.uploadFile(file)).thenReturn(ResponseEntity.ok("https://cdn.example/post.png"));
        when(connectionServiceClient.getFirstDegreeConnections(10L)).thenReturn(List.of(person(20L), person(30L)));
        when(postRepository.save(any(Post.class))).thenAnswer(invocation -> {
            Post post = invocation.getArgument(0);
            post.setId(99L);
            post.setCreatedAt(LocalDateTime.of(2026, 7, 7, 10, 0));
            return post;
        });

        PostDto result = postService.createPost(request, file);

        assertEquals(99L, result.getId());
        assertEquals(10L, result.getUserId());
        assertEquals("Hello LinkedIn", result.getContent());

        ArgumentCaptor<Post> postCaptor = ArgumentCaptor.forClass(Post.class);
        verify(postRepository).save(postCaptor.capture());
        assertEquals(10L, postCaptor.getValue().getUserId());
        assertEquals("https://cdn.example/post.png", postCaptor.getValue().getImageUrl());

        ArgumentCaptor<PostCreated> eventCaptor = ArgumentCaptor.forClass(PostCreated.class);
        verify(postCreatedKafkaTemplate, atLeast(2)).send(eq("post-created"), eventCaptor.capture());
        List<PostCreated> events = eventCaptor.getAllValues();
        assertTrue(events.stream().anyMatch(event ->
                event.getOwnerId().equals(10L)
                        && event.getPostId().equals(99L)
                        && event.getUserId().equals(20L)
                        && event.getContent().equals("Hello LinkedIn")));
        assertTrue(events.stream().anyMatch(event ->
                event.getOwnerId().equals(10L)
                        && event.getPostId().equals(99L)
                        && event.getUserId().equals(30L)
                        && event.getContent().equals("Hello LinkedIn")));
    }

    @Test
    void getPostByIdReturnsMappedPost() {
        Post post = Post.builder()
                .id(55L)
                .content("Existing post")
                .userId(10L)
                .createdAt(LocalDateTime.of(2026, 7, 7, 10, 0))
                .build();
        when(postRepository.findById(55L)).thenReturn(Optional.of(post));

        PostDto result = postService.getPostById(55L);

        assertEquals(55L, result.getId());
        assertEquals("Existing post", result.getContent());
        assertEquals(10L, result.getUserId());
    }

    @Test
    void getPostByIdThrowsWhenPostDoesNotExist() {
        when(postRepository.findById(55L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> postService.getPostById(55L));
    }

    @Test
    void getAllPostOfUserMapsRepositoryResults() {
        when(postRepository.findPostByUserId(10L)).thenReturn(List.of(
                Post.builder().id(1L).content("First").userId(10L).build(),
                Post.builder().id(2L).content("Second").userId(10L).build()
        ));

        List<PostDto> results = postService.getAllPostOfUser(10L);

        assertEquals(2, results.size());
        assertEquals("First", results.get(0).getContent());
        assertEquals("Second", results.get(1).getContent());
    }

    private static PersonDto person(Long id) {
        PersonDto person = new PersonDto();
        person.setId(id);
        person.setName("User " + id);
        return person;
    }
}
