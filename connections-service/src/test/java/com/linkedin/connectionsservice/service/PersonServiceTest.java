package com.linkedin.connectionsservice.service;

import com.linkedin.connectionsservice.entity.Person;
import com.linkedin.connectionsservice.repository.PersonRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

class PersonServiceTest {

    private PersonRepository personRepository;
    private PersonService personService;

    @BeforeEach
    void setUp() {
        personRepository = mock(PersonRepository.class);
        personService = new PersonService(personRepository);
    }

    @Test
    void createPersonPersistsPersonWithUserIdAndName() {
        personService.createPerson(42L, "Ashish");

        ArgumentCaptor<Person> personCaptor = ArgumentCaptor.forClass(Person.class);
        verify(personRepository).save(personCaptor.capture());
        assertEquals(42L, personCaptor.getValue().getUserId());
        assertEquals("Ashish", personCaptor.getValue().getName());
    }
}
