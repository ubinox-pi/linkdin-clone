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
            MATCH (personA:Person) -[:CONNECTED_TO]- (personB:Person)
            WHERE personA.userId = $userId
            RETURN personB
            """)
    List<Person> getFirstDegreeConnections(Long userId);

    @Query("""
            MATCH (p1:Person)-[r:REQUESTED_TO]->(p2:Person)
            WHERE p1.userId = $senderId AND p2.userId = $receiverId
            RETURN count(r) > 0
            """)
    boolean connectionRequestExists(Long senderId, Long receiverId);

    @Query("""
            MATCH (p1:Person)-[r:CONNECTED_TO]-(p2:Person)
            WHERE p1.userId = $senderId AND p2.userId = $receiverId
            RETURN count(r) > 0
            """)
    boolean alreadyConnected(Long senderId, Long receiverId);


    @Query("""
            MATCH (p1:Person), (p2:Person)
            WHERE p1.userId = $senderId AND p2.userId = $receiverId
            CREATE (p1)-[:REQUESTED_TO]->(p2)
            """)
    void addConnectionRequest(Long senderId, Long receiverId);

    @Query("""
            MATCH (p1:Person)-[r:REQUESTED_TO]->(p2:Person)
            WHERE p1.userId = $senderId AND p2.userId = $receiverId
            DELETE r
            CREATE (p1)-[:CONNECTED_TO]->(p2)
            """)
    void acceptConnectionRequest(Long senderId, Long receiverId);

    @Query("""
            MATCH (p1:Person)-[r:REQUESTED_TO]->(p2:Person)
            WHERE p1.userId = $senderId AND p2.userId = $receiverId
            DELETE r
            """)
    void rejectConnectionRequest(Long senderId, Long receiverId);

}
