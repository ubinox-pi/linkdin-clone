package com.linkedin.uploaderservice.controller;

import com.linkedin.uploaderservice.service.UploaderService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.multipart.MultipartFile;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class UploaderControllerTest {

    private UploaderService uploaderService;
    private UploaderController uploaderController;

    @BeforeEach
    void setUp() {
        uploaderService = mock(UploaderService.class);
        uploaderController = new UploaderController(uploaderService);
    }

    @Test
    void uploadFileReturnsCreatedUrl() {
        MultipartFile file = mock(MultipartFile.class);
        when(uploaderService.uploadFile(file)).thenReturn("https://cdn.example/file.png");

        ResponseEntity<String> response = uploaderController.uploadFile(file);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertEquals("https://cdn.example/file.png", response.getBody());
        verify(uploaderService).uploadFile(file);
    }
}
