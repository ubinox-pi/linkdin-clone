package com.linkedin.commonevents;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class CommonEventsTest {

    @Test
    void userCreatedSupportsBuilderAndAccessors() {
        UserCreated event = UserCreated.builder()
                .id(10L)
                .name("Ashish")
                .build();

        assertEquals(10L, event.getId());
        assertEquals("Ashish", event.getName());

        event.setName("Ramjee");
        assertEquals("Ramjee", event.getName());
    }

    @Test
    void postCreatedCarriesOwnerRecipientAndContent() {
        PostCreated event = new PostCreated(1L, 2L, 3L, "New post");

        assertEquals(1L, event.getOwnerId());
        assertEquals(2L, event.getPostId());
        assertEquals(3L, event.getUserId());
        assertEquals("New post", event.getContent());
    }

    @Test
    void postLikedCarriesPostOwnerAndLiker() {
        PostLiked event = PostLiked.builder()
                .postId(11L)
                .ownerId(22L)
                .userId(33L)
                .build();

        assertEquals(11L, event.getPostId());
        assertEquals(22L, event.getOwnerId());
        assertEquals(33L, event.getUserId());
    }

    @Test
    void lombokDataProvidesEqualityAndDefaultConstructors() {
        UserCreated first = new UserCreated(1L, "User");
        UserCreated second = new UserCreated(1L, "User");
        UserCreated empty = new UserCreated();

        assertEquals(first, second);
        assertEquals(first.hashCode(), second.hashCode());
        assertNotEquals(new UserCreated(2L, "User"), first);
        assertNull(empty.getId());
        assertNull(empty.getName());
    }
}
