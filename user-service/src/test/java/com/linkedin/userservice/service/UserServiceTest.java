package com.linkedin.userservice.service;

import com.linkedin.commonevents.UserCreated;
import com.linkedin.userservice.dto.LoginRequestDto;
import com.linkedin.userservice.dto.SignupRequestDto;
import com.linkedin.userservice.dto.UserDto;
import com.linkedin.userservice.entity.User;
import com.linkedin.userservice.exception.ResourceNotFoundException;
import com.linkedin.userservice.repository.UserRepository;
import com.linkedin.userservice.security.JWTService;
import org.apache.coyote.BadRequestException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.modelmapper.ModelMapper;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.eq;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JWTService jwtService;

    @Mock
    private KafkaTemplate<Long, UserCreated> userCreatedKafkaTemplate;

    private UserService userService;

    @BeforeEach
    void setUp() {
        userService = new UserService(
                userRepository,
                new ModelMapper(),
                passwordEncoder,
                jwtService,
                userCreatedKafkaTemplate
        );
    }

    @Test
    void signupSavesEncodedUserAndPublishesEvent() throws BadRequestException {
        SignupRequestDto request = signupRequest();
        when(userRepository.existsByEmail("ashish@example.com")).thenReturn(false);
        when(passwordEncoder.encode("secret123")).thenReturn("encoded-password");
        when(userRepository.save(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(77L);
            return user;
        });

        UserDto result = userService.signup(request);

        assertEquals("Ashish", result.getName());
        assertEquals("ashish@example.com", result.getEmail());

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        assertEquals("Ashish", userCaptor.getValue().getName());
        assertEquals("ashish@example.com", userCaptor.getValue().getEmail());
        assertEquals("encoded-password", userCaptor.getValue().getPassword());

        ArgumentCaptor<UserCreated> eventCaptor = ArgumentCaptor.forClass(UserCreated.class);
        verify(userCreatedKafkaTemplate).send(eq("user-created"), eventCaptor.capture());
        assertEquals(77L, eventCaptor.getValue().getId());
        assertEquals("Ashish", eventCaptor.getValue().getName());
    }

    @Test
    void signupRejectsExistingEmail() {
        SignupRequestDto request = signupRequest();
        when(userRepository.existsByEmail("ashish@example.com")).thenReturn(true);

        assertThrows(BadRequestException.class, () -> userService.signup(request));

        verify(userRepository, never()).save(any());
        verifyNoInteractions(passwordEncoder, userCreatedKafkaTemplate);
    }

    @Test
    void loginReturnsTokenWhenPasswordMatches() throws BadRequestException {
        LoginRequestDto request = loginRequest();
        User user = User.builder()
                .id(15L)
                .email("ashish@example.com")
                .password("encoded-password")
                .build();
        when(userRepository.findUserByEmail("ashish@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("secret123", "encoded-password")).thenReturn(true);
        when(jwtService.generateAccessToken(user)).thenReturn("jwt-token");

        String token = userService.login(request);

        assertEquals("jwt-token", token);
    }

    @Test
    void loginRejectsUnknownUser() {
        LoginRequestDto request = loginRequest();
        when(userRepository.findUserByEmail("ashish@example.com")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> userService.login(request));
    }

    @Test
    void loginRejectsInvalidPassword() {
        LoginRequestDto request = loginRequest();
        User user = User.builder()
                .id(15L)
                .email("ashish@example.com")
                .password("encoded-password")
                .build();
        when(userRepository.findUserByEmail("ashish@example.com")).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("secret123", "encoded-password")).thenReturn(false);

        assertThrows(BadRequestException.class, () -> userService.login(request));

        verifyNoInteractions(jwtService);
    }

    private static SignupRequestDto signupRequest() {
        SignupRequestDto request = new SignupRequestDto();
        request.setName("Ashish");
        request.setEmail("ashish@example.com");
        request.setPassword("secret123");
        return request;
    }

    private static LoginRequestDto loginRequest() {
        LoginRequestDto request = new LoginRequestDto();
        request.setEmail("ashish@example.com");
        request.setPassword("secret123");
        return request;
    }
}
