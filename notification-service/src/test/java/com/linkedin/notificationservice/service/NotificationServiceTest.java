package com.linkedin.notificationservice.service;

import com.linkedin.notificationservice.entity.Notification;
import com.linkedin.notificationservice.repository.NotificationRepository;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class NotificationServiceTest {

    @Test
    void addNotificationPersistsNotification() {
        NotificationRepository notificationRepository = mock(NotificationRepository.class);
        NotificationService notificationService = new NotificationService(notificationRepository);
        Notification notification = Notification.builder()
                .userId(42L)
                .message("Message")
                .build();

        notificationService.addNotification(notification);

        verify(notificationRepository).save(notification);
    }
}
