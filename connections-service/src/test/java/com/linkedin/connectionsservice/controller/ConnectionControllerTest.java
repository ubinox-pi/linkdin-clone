package com.linkedin.connectionsservice.controller;

import com.linkedin.connectionsservice.entity.Person;
import com.linkedin.connectionsservice.service.ConnectionService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ConnectionControllerTest {

    private ConnectionService connectionService;
    private ConnectionController connectionController;

    @BeforeEach
    void setUp() {
        connectionService = mock(ConnectionService.class);
        connectionController = new ConnectionController(connectionService);
    }

    @Test
    void getFirstDegreeConnectionsReturnsConnections() {
        List<Person> connections = List.of(Person.builder().userId(20L).name("User 20").build());
        when(connectionService.getFirstDegreeConnections(10L)).thenReturn(connections);

        ResponseEntity<List<Person>> response = connectionController.getFirstDegreeConnections(10L);

        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertEquals(connections, response.getBody());
    }

    @Test
    void sendConnectionRequestReturnsNoContent() {
        ResponseEntity<Void> response = connectionController.sendConnectionRequest(20L);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        verify(connectionService).sendConnectionRequest(20L);
    }

    @Test
    void acceptConnectionRequestDispatchesToAcceptServiceMethod() {
        ResponseEntity<Void> response = connectionController.acceptConnectionRequest(20L);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        verify(connectionService).acceptConnectionRequest(20L);
    }

    @Test
    void rejectConnectionRequestDispatchesToRejectServiceMethod() {
        ResponseEntity<Void> response = connectionController.rejectConnectionRequest(20L);

        assertEquals(HttpStatus.NO_CONTENT, response.getStatusCode());
        verify(connectionService).rejectConnectionRequest(20L);
    }
}
