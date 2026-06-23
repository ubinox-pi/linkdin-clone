package com.linkedin.userservice.service;

/*
 * Copyright (c) 2026 Ramjee Prasad
 * Licensed under a custom Non-Commercial, Attribution, Share-Alike License.
 * See the LICENSE file in the project root for full license information.
 *
 * Project: linkdin-clone
 * Package: com.linkdin.userservice.service
 * Created by: Ashish Kushwaha on 13-06-2026 18:51
 * File: UserService
 *
 * This source code is intended for educational and non-commercial purposes only.
 * Redistribution and use in source and binary forms, with or without modification,
 * are permitted provided that the following conditions are met:
 *   - Attribution must be given to the original author.
 *   - The code must be shared under the same license.
 *   - Commercial use is strictly prohibited.
 *
 */

import com.linkedin.commonevents.UserCreated;
import com.linkedin.userservice.dto.LoginRequestDto;
import com.linkedin.userservice.dto.SignupRequestDto;
import com.linkedin.userservice.dto.UserDto;
import com.linkedin.userservice.entity.User;
import com.linkedin.userservice.exception.ResourceNotFoundException;
import com.linkedin.userservice.repository.UserRepository;
import com.linkedin.userservice.security.JWTService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.coyote.BadRequestException;
import org.modelmapper.ModelMapper;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final UserRepository userRepository;
    private final ModelMapper modelMapper;
    private final PasswordEncoder passwordEncoder;
    private final JWTService jwtService;
    private final KafkaTemplate<Long, UserCreated> userCreatedKafkaTemplate;

    public UserDto signup(SignupRequestDto signupRequestDto) throws BadRequestException {

        boolean exists = userRepository.existsByEmail(signupRequestDto.getEmail());
        if (exists) throw new BadRequestException("User already exists with email: " + signupRequestDto.getEmail());

        User user = modelMapper.map(signupRequestDto, User.class);
        user.setPassword(passwordEncoder.encode(signupRequestDto.getPassword()));
        user = userRepository.save(user);

        UserCreated userCreated = UserCreated.builder()
                .id(user.getId())
                .name(user.getName())
                .build();

        userCreatedKafkaTemplate.send("user-created", userCreated);
        return modelMapper.map(user, UserDto.class);
    }

    public String login(LoginRequestDto loginRequestDto) throws BadRequestException {
        User user = userRepository.findUserByEmail(loginRequestDto.getEmail())
                .orElseThrow(() -> new ResourceNotFoundException("User not found with email: " + loginRequestDto.getEmail()));
        if (passwordEncoder.matches(loginRequestDto.getPassword(), user.getPassword())) {
            return jwtService.generateAccessToken(user);
        } else {
            throw new BadRequestException("Invalid password");
        }
    }
}
