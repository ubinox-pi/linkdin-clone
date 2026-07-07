package com.linkedin.connectionsservice.service;

import com.linkedin.connectionsservice.auth.AuthContextTestUtils;
import com.linkedin.connectionsservice.entity.Person;
import com.linkedin.connectionsservice.repository.PersonRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class ConnectionServiceTest {

    private PersonRepository personRepository;
    private ConnectionService connectionService;

    @BeforeEach
    void setUp() {
        personRepository = mock(PersonRepository.class);
        connectionService = new ConnectionService(personRepository);
        AuthContextTestUtils.setCurrentUserId(10L);
    }

    @AfterEach
    void tearDown() {
        AuthContextTestUtils.clear();
    }

    @Test
    void getFirstDegreeConnectionsDelegatesToRepository() {
        List<Person> connections = List.of(Person.builder().userId(20L).name("User 20").build());
        when(personRepository.getFirstDegreeConnections(10L)).thenReturn(connections);

        List<Person> result = connectionService.getFirstDegreeConnections(10L);

        assertEquals(connections, result);
    }

    @Test
    void sendConnectionRequestCreatesRequestWhenAllowed() {
        when(personRepository.connectionRequestExists(10L, 20L)).thenReturn(false);
        when(personRepository.alreadyConnected(10L, 20L)).thenReturn(false);

        connectionService.sendConnectionRequest(20L);

        verify(personRepository).addConnectionRequest(10L, 20L);
    }

    @Test
    void sendConnectionRequestRejectsSelfRequest() {
        assertThrows(RuntimeException.class, () -> connectionService.sendConnectionRequest(10L));

        verify(personRepository, never()).addConnectionRequest(10L, 10L);
    }

    @Test
    void sendConnectionRequestRejectsDuplicateRequest() {
        when(personRepository.connectionRequestExists(10L, 20L)).thenReturn(true);

        assertThrows(RuntimeException.class, () -> connectionService.sendConnectionRequest(20L));

        verify(personRepository, never()).addConnectionRequest(10L, 20L);
    }

    @Test
    void sendConnectionRequestRejectsAlreadyConnectedUsers() {
        when(personRepository.connectionRequestExists(10L, 20L)).thenReturn(false);
        when(personRepository.alreadyConnected(10L, 20L)).thenReturn(true);

        assertThrows(RuntimeException.class, () -> connectionService.sendConnectionRequest(20L));

        verify(personRepository, never()).addConnectionRequest(10L, 20L);
    }

    @Test
    void acceptConnectionRequestAcceptsExistingRequest() {
        when(personRepository.connectionRequestExists(20L, 10L)).thenReturn(true);
        when(personRepository.alreadyConnected(20L, 10L)).thenReturn(false);

        connectionService.acceptConnectionRequest(20L);

        verify(personRepository).acceptConnectionRequest(20L, 10L);
    }

    @Test
    void acceptConnectionRequestRejectsMissingRequest() {
        when(personRepository.connectionRequestExists(20L, 10L)).thenReturn(false);

        assertThrows(RuntimeException.class, () -> connectionService.acceptConnectionRequest(20L));

        verify(personRepository, never()).acceptConnectionRequest(20L, 10L);
    }

    @Test
    void acceptConnectionRequestRejectsAlreadyConnectedUsers() {
        when(personRepository.connectionRequestExists(20L, 10L)).thenReturn(true);
        when(personRepository.alreadyConnected(20L, 10L)).thenReturn(true);

        assertThrows(RuntimeException.class, () -> connectionService.acceptConnectionRequest(20L));

        verify(personRepository, never()).acceptConnectionRequest(20L, 10L);
    }

    @Test
    void rejectConnectionRequestDeletesExistingRequest() {
        when(personRepository.connectionRequestExists(20L, 10L)).thenReturn(true);

        connectionService.rejectConnectionRequest(20L);

        verify(personRepository).rejectConnectionRequest(20L, 10L);
    }

    @Test
    void rejectConnectionRequestRejectsMissingRequest() {
        when(personRepository.connectionRequestExists(20L, 10L)).thenReturn(false);

        assertThrows(RuntimeException.class, () -> connectionService.rejectConnectionRequest(20L));

        verify(personRepository, never()).rejectConnectionRequest(20L, 10L);
    }
}
