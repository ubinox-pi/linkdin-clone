package com.linkedin.userservice.dto;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertTrue;

class UserDtoValidationTest {

    private Validator validator;

    @BeforeEach
    void setUp() {
        validator = Validation.buildDefaultValidatorFactory().getValidator();
    }

    @Test
    void signupRequestRequiresNameValidEmailAndPasswordLength() {
        SignupRequestDto request = new SignupRequestDto();
        request.setName("");
        request.setEmail("not-an-email");
        request.setPassword("123");

        Set<String> fields = validator.validate(request).stream()
                .map(ConstraintViolation::getPropertyPath)
                .map(Object::toString)
                .collect(Collectors.toSet());

        assertTrue(fields.contains("name"));
        assertTrue(fields.contains("email"));
        assertTrue(fields.contains("password"));
    }

    @Test
    void loginRequestRequiresValidEmailAndPassword() {
        LoginRequestDto request = new LoginRequestDto();
        request.setEmail("not-an-email");
        request.setPassword("");

        Set<String> fields = validator.validate(request).stream()
                .map(ConstraintViolation::getPropertyPath)
                .map(Object::toString)
                .collect(Collectors.toSet());

        assertTrue(fields.contains("email"));
        assertTrue(fields.contains("password"));
    }
}
