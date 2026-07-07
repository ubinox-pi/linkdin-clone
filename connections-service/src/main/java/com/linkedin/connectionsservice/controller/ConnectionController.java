package com.linkedin.connectionsservice.controller;

/*
 * Copyright (c) 2026 Ramjee Prasad
 * Licensed under a custom Non-Commercial, Attribution, Share-Alike License.
 * See the LICENSE file in the project root for full license information.
 *
 * Project: linkdin-clone
 * Package: com.linkedin.connectionsservice.controller
 * Created by: Ashish Kushwaha on 14-06-2026 16:27
 * File: ConnectionController
 *
 * This source code is intended for educational and non-commercial purposes only.
 * Redistribution and use in source and binary forms, with or without modification,
 * are permitted provided that the following conditions are met:
 *   - Attribution must be given to the original author.
 *   - The code must be shared under the same license.
 *   - Commercial use is strictly prohibited.
 *
 */

import com.linkedin.connectionsservice.entity.Person;
import com.linkedin.connectionsservice.service.ConnectionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/core")
@RequiredArgsConstructor
public class ConnectionController {

    private final ConnectionService connectionService;

    @GetMapping("/{userId}/first-degree")
    public ResponseEntity<List<Person>> getFirstDegreeConnections(
            @PathVariable Long userId
    ) {
        List<Person> connections = connectionService.getFirstDegreeConnections(userId);
        return new ResponseEntity<>(connections.stream().toList(), HttpStatus.OK);
    }

    @PostMapping("/request/{userId}")
    public ResponseEntity<Void> sendConnectionRequest(@PathVariable Long userId) {
        log.info("Sending connection request to user: {}", userId);
        connectionService.sendConnectionRequest(userId);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @PostMapping("/accept/{userId}")
    public ResponseEntity<Void> acceptConnectionRequest(@PathVariable Long userId) {
        log.info("Accepting connection request from user: {}", userId);
        connectionService.acceptConnectionRequest(userId);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }

    @PostMapping("/reject/{userId}")
    public ResponseEntity<Void> rejectConnectionRequest(@PathVariable Long userId) {
        log.info("Rejecting connection request from user: {}", userId);
        connectionService.rejectConnectionRequest(userId);
        return new ResponseEntity<>(HttpStatus.NO_CONTENT);
    }
}
