package com.linkedin.connectionsservice.service;

/*
 * Copyright (c) 2026 Ramjee Prasad
 * Licensed under a custom Non-Commercial, Attribution, Share-Alike License.
 * See the LICENSE file in the project root for full license information.
 *
 * Project: linkdin-clone
 * Package: com.linkedin.connectionsservice.service
 * Created by: Ashish Kushwaha on 03-07-2026 19:59
 * File: PersonService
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
import com.linkedin.connectionsservice.repository.PersonRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class PersonService {

    private final PersonRepository personRepository;

    public void createPerson(Long id, String name) {
        log.info("Creating Person with id: {}, name: {}", id, name);
        personRepository.save(Person.builder()
                .userId(id)
                .name(name)
                .build());
    }
}
