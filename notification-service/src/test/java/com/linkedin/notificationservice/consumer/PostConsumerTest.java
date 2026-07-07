package com.linkedin.notificationservice.consumer;

import com.linkedin.commonevents.PostCreated;
import com.linkedin.commonevents.PostLiked;
import com.linkedin.notificationservice.entity.Notification;
import com.linkedin.notificationservice.service.NotificationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class PostConsumerTest {

    private NotificationService notificationService;
    private PostConsumer postConsumer;

    @BeforeEach
    void setUp() {
        notificationService = mock(NotificationService.class);
        postConsumer = new PostConsumer(notificationService);
    }

    @Test
    void consumePostCreatedCreatesNotificationForRecipientAboutOwner() {
        PostCreated event = new PostCreated(10L, 99L, 20L, "New post");

        postConsumer.consumePostCreated(event);

        ArgumentCaptor<Notification> notificationCaptor = ArgumentCaptor.forClass(Notification.class);
        verify(notificationService).addNotification(notificationCaptor.capture());
        Notification notification = notificationCaptor.getValue();
        assertEquals(20L, notification.getUserId());
        assertTrue(notification.getMessage().contains("10"));
        assertTrue(notification.getMessage().contains("99"));
    }

    @Test
    void consumePostLikedCreatesNotificationForOwnerAboutLiker() {
        PostLiked event = new PostLiked(99L, 10L, 20L);

        postConsumer.consumePostLiked(event);

        ArgumentCaptor<Notification> notificationCaptor = ArgumentCaptor.forClass(Notification.class);
        verify(notificationService).addNotification(notificationCaptor.capture());
        Notification notification = notificationCaptor.getValue();
        assertEquals(10L, notification.getUserId());
        assertTrue(notification.getMessage().contains("20"));
        assertTrue(notification.getMessage().contains("99"));
    }
}
