package com.linkedin.connectionsservice.consumer;

/*
 * Copyright (c) 2026 Ramjee Prasad
 * Licensed under a custom Non-Commercial, Attribution, Share-Alike License.
 * See the LICENSE file in the project root for full license information.
 *
 * Project: linkdin-clone
 * Package: com.linkedin.connectionsservice.consumer
 * Created by: Ashish Kushwaha on 03-07-2026 19:57
 * File: UserServiceConsumer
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
import com.linkedin.connectionsservice.service.PersonService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;

@Slf4j
@Service
public class UserServiceConsumer {

    private final PersonService personService;

    public UserServiceConsumer(PersonService personService) {
        this.personService = personService;
    }

    @KafkaListener(topics = "user-created", containerFactory = "userCreatedKafkaListenerContainerFactory")
    public void handlePersonCreated(UserCreated userCreated) {
        log.info("Received UserCreated event: {}", userCreated);
        personService.createPerson(userCreated.getId(), userCreated.getName());

    }

}
