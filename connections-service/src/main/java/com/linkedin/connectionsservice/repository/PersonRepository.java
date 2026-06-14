package com.linkedin.connectionsservice.repository;

import com.linkedin.connectionsservice.entity.Person;
import org.springframework.data.neo4j.repository.Neo4jRepository;
import org.springframework.data.neo4j.repository.query.Query;

import java.util.List;
import java.util.Optional;

/*
 * Copyright (c) 2026 Ramjee Prasad
 * Licensed under a custom Non-Commercial, Attribution, Share-Alike License.
 * See the LICENSE file in the project root for full license information.
 *
 * Project: linkdin-clone
 * Package: com.linkedin.connectionsservice.repository
 * Created by: Ashish Kushwaha on 14-06-2026 16:18
 * File: PersonRepository
 *
 * This source code is intended for educational and non-commercial purposes only.
 * Redistribution and use in source and binary forms, with or without modification,
 * are permitted provided that the following conditions are met:
 *   - Attribution must be given to the original author.
 *   - The code must be shared under the same license.
 *   - Commercial use is strictly prohibited.
 *
 */
public interface PersonRepository extends Neo4jRepository<Person, Long> {

    Optional<Person> findByUserId(Long userId);

    @Query("""
            MATCH (personA:Person) -[:CONNECTED]- (personB:Person)
            WHERE personA.userId = $userId
            RETURN personB
            """)
    List<Person> getFirstDegreeConnections(Long userId);

}
