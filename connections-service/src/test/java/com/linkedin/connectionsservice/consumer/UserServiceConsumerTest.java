package com.linkedin.connectionsservice.consumer;

import com.linkedin.commonevents.UserCreated;
import com.linkedin.connectionsservice.service.PersonService;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class UserServiceConsumerTest {

    @Test
    void handlePersonCreatedDelegatesToPersonService() {
        PersonService personService = mock(PersonService.class);
        UserServiceConsumer consumer = new UserServiceConsumer(personService);

        consumer.handlePersonCreated(new UserCreated(42L, "Ashish"));

        verify(personService).createPerson(42L, "Ashish");
    }
}
