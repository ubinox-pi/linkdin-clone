package com.linkedin.userservice.controller;

import com.linkedin.userservice.dto.LoginRequestDto;
import com.linkedin.userservice.dto.SignupRequestDto;
import com.linkedin.userservice.dto.UserDto;
import com.linkedin.userservice.service.UserService;
import org.apache.coyote.BadRequestException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class UserControllerTest {

    private UserService userService;
    private UserController userController;

    @BeforeEach
    void setUp() {
        userService = mock(UserService.class);
        userController = new UserController(userService);
    }

    @Test
    void signupReturnsCreatedUser() throws BadRequestException {
        SignupRequestDto request = new SignupRequestDto();
        UserDto userDto = new UserDto();
        userDto.setName("Ashish");
        userDto.setEmail("ashish@example.com");
        when(userService.signup(request)).thenReturn(userDto);

        ResponseEntity<UserDto> response = userController.signup(request);

        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        assertSame(userDto, response.getBody());
        verify(userService).signup(request);
    }

    @Test
    void loginReturnsToken() throws BadRequestException {
        LoginRequestDto request = new LoginRequestDto();
        when(userService.login(request)).thenReturn("jwt-token");

        ResponseEntity<String> response = userController.login(request);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals("jwt-token", response.getBody());
        verify(userService).login(request);
    }
}
