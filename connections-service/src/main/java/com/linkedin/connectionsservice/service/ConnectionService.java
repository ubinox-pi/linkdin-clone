package com.linkedin.connectionsservice.service;

/*
 * Copyright (c) 2026 Ramjee Prasad
 * Licensed under a custom Non-Commercial, Attribution, Share-Alike License.
 * See the LICENSE file in the project root for full license information.
 *
 * Project: linkdin-clone
 * Package: com.linkedin.connectionsservice.service
 * Created by: Ashish Kushwaha on 14-06-2026 16:26
 * File: ConnectionService
 *
 * This source code is intended for educational and non-commercial purposes only.
 * Redistribution and use in source and binary forms, with or without modification,
 * are permitted provided that the following conditions are met:
 *   - Attribution must be given to the original author.
 *   - The code must be shared under the same license.
 *   - Commercial use is strictly prohibited.
 *
 */

import com.linkedin.connectionsservice.auth.AuthContextHolder;
import com.linkedin.connectionsservice.entity.Person;
import com.linkedin.connectionsservice.repository.PersonRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class ConnectionService {

    private final PersonRepository personRepository;

    public List<Person> getFirstDegreeConnections(Long userId) {
        log.info("Getting first degree connections for user: {}", userId);
        return personRepository.getFirstDegreeConnections(userId);
    }

    public void sendConnectionRequest(Long receiverId) {
        Long senderId = AuthContextHolder.getCurrentUserId();
        log.info("Sending connection request from user {} to user {}", senderId, receiverId);

        if (senderId.equals(receiverId)) {
            log.warn("User {} attempted to send a connection request to themselves.", senderId);
            throw new RuntimeException("Cannot send connection request to yourself.");
        }

        if (personRepository.connectionRequestExists(senderId, receiverId)) {
            log.warn("User {} attempted to send a duplicate connection request to user {}.", senderId, receiverId);
            throw new RuntimeException("Connection request already sent.");
        }

        if (personRepository.alreadyConnected(senderId, receiverId)) {
            log.warn("User {} attempted to send a connection request to user {} who is already connected.", senderId, receiverId);
            throw new RuntimeException("You are already connected with this user.");
        }

        log.info("Sending connection request from user {} to user {}", senderId, receiverId);
        personRepository.addConnectionRequest(senderId, receiverId);
    }

    public void acceptConnectionRequest(Long senderId) {
        Long receiverId = AuthContextHolder.getCurrentUserId();
        log.info("Accepting connection request from user {} to user {}", senderId, receiverId);

        if (senderId.equals(receiverId)) {
            log.warn("User {} attempted to accept their own connection request.", senderId);
            throw new RuntimeException("Cannot accept your own connection request.");
        }

        if (!personRepository.connectionRequestExists(senderId, receiverId)) {
            log.warn("User {} attempted to accept a non-existent connection request from user {}.", receiverId, senderId);
            throw new RuntimeException("No connection request from this user.");
        }

        if (personRepository.alreadyConnected(senderId, receiverId)) {
            log.warn("User {} attempted to accept a connection request from user {} who is already connected.", receiverId, senderId);
            throw new RuntimeException("You are already connected with this user.");
        }

        log.info("Accepting connection request from user {} to user {}", senderId, receiverId);
        personRepository.acceptConnectionRequest(senderId, receiverId);
    }

    public void rejectConnectionRequest(Long senderId) {
        Long receiverId = AuthContextHolder.getCurrentUserId();
        log.info("Rejecting connection request from user {} to user {}", senderId, receiverId);

        if (senderId.equals(receiverId)) {
            log.warn("User {} attempted to reject their own connection request.", senderId);
            throw new RuntimeException("Cannot reject your own connection request.");
        }

        if (!personRepository.connectionRequestExists(senderId, receiverId)) {
            log.warn("User {} attempted to reject a non-existent connection request from user {}.", receiverId, senderId);
            throw new RuntimeException("No connection request from this user.");
        }

        log.info("Rejecting connection request from user {} to user {}", senderId, receiverId);
        personRepository.rejectConnectionRequest(senderId, receiverId);
    }
}
