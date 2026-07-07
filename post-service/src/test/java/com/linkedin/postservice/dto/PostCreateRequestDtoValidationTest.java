package com.linkedin.postservice.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PostCreateRequestDtoValidationTest {

    private Validator validator;

    @BeforeEach
    void setUp() {
        validator = Validation.buildDefaultValidatorFactory().getValidator();
    }

    @Test
    void contentMustNotBeBlank() {
        PostCreateRequestDto request = new PostCreateRequestDto();
        request.setContent("");

        Set<ConstraintViolation<PostCreateRequestDto>> violations = validator.validate(request);

        assertEquals(1, violations.size());
        assertEquals("content", violations.iterator().next().getPropertyPath().toString());
    }
}
