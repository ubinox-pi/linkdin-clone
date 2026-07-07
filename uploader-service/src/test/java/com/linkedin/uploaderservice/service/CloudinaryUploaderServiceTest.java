package com.linkedin.uploaderservice.service;

import com.cloudinary.Cloudinary;
import org.junit.jupiter.api.Test;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CloudinaryUploaderServiceTest {

    @Test
    void uploadFileWrapsIOExceptionFromMultipartFile() throws IOException {
        Cloudinary cloudinary = mock(Cloudinary.class);
        MultipartFile file = mock(MultipartFile.class);
        IOException ioException = new IOException("cannot read");
        when(file.getBytes()).thenThrow(ioException);
        CloudinaryUploaderService uploaderService = new CloudinaryUploaderService(cloudinary);

        RuntimeException exception = assertThrows(RuntimeException.class, () -> uploaderService.uploadFile(file));

        assertEquals(ioException, exception.getCause());
    }
}
