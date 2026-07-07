package com.linkedin.connectionsservice.repository;

import org.junit.jupiter.api.Test;
import org.springframework.data.neo4j.repository.query.Query;

import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PersonRepositoryQueryTest {

    @Test
    void firstDegreeConnectionsQueryUsesConnectionRelationshipAndPersonLabel() throws Exception {
        String query = queryOn("getFirstDegreeConnections", Long.class);

        assertTrue(query.contains(":Person"));
        assertTrue(query.contains("CONNECTED_TO"));
    }

    @Test
    void connectionRequestQueriesUseBoundReceiverIdParameter() throws Exception {
        String requestExists = queryOn("connectionRequestExists", Long.class, Long.class);
        String alreadyConnected = queryOn("alreadyConnected", Long.class, Long.class);
        String addRequest = queryOn("addConnectionRequest", Long.class, Long.class);

        assertTrue(requestExists.contains("$receiverId"));
        assertTrue(alreadyConnected.contains("$receiverId"));
        assertTrue(addRequest.contains("$receiverId"));
        assertFalse(requestExists.contains("= receiverId"));
        assertFalse(alreadyConnected.contains("= receiverId"));
        assertFalse(addRequest.contains("= receiverId"));
    }

    @Test
    void rejectConnectionRequestDeletesPendingRequestRelationship() throws Exception {
        String query = queryOn("rejectConnectionRequest", Long.class, Long.class);

        assertTrue(query.contains("REQUESTED_TO"));
        assertFalse(query.contains("CONNECTED_TO"));
    }

    private static String queryOn(String methodName, Class<?>... parameterTypes) throws Exception {
        Method method = PersonRepository.class.getMethod(methodName, parameterTypes);
        return method.getAnnotation(Query.class).value();
    }
}
