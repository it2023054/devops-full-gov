package gr.hua.dit.nocgov.core.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.web.server.ResponseStatusException;

import gr.hua.dit.nocgov.core.dto.PersonPhoneResponse;
import gr.hua.dit.nocgov.core.dto.PersonResponse;
import gr.hua.dit.nocgov.core.model.Person;
import gr.hua.dit.nocgov.core.model.PersonType;
import gr.hua.dit.nocgov.core.repository.PersonRepository;

@ExtendWith(MockitoExtension.class)
class PersonServiceTest {

    @Mock
    private PersonRepository personRepository;

    @InjectMocks
    private PersonService personService;

    private Person person(String afm, String phone) {
        return new Person(afm, "01019012345", "Maria", "Papadopoulou", phone, PersonType.CITIZEN, Set.of());
    }

    @Test
    void getPersonByAfmReturnsMappedResponse() {
        when(personRepository.findByAfm("123456789")).thenReturn(Optional.of(person("123456789", "6912345678")));

        PersonResponse response = personService.getPersonByAfm("123456789");

        assertEquals("123456789", response.afm());
        assertEquals("Maria", response.firstName());
        assertEquals(PersonType.CITIZEN, response.type());
    }

    @Test
    void getPersonByAfmThrowsNotFoundWhenMissing() {
        when(personRepository.findByAfm("000000000")).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> personService.getPersonByAfm("000000000"));

        assertEquals(404, ex.getStatusCode().value());
    }

    @Test
    void getPhoneByAfmReturnsPhone() {
        when(personRepository.findByAfm("123456789")).thenReturn(Optional.of(person("123456789", "6912345678")));

        PersonPhoneResponse response = personService.getPhoneByAfm("123456789");

        assertEquals("6912345678", response.phone());
    }

    @Test
    void getPhoneByAfmThrowsNotFoundWhenMissing() {
        when(personRepository.findByAfm("000000000")).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(ResponseStatusException.class,
                () -> personService.getPhoneByAfm("000000000"));

        assertEquals(404, ex.getStatusCode().value());
    }

    @Test
    void getAllPeopleReturnsAllMapped() {
        when(personRepository.findAll()).thenReturn(List.of(
                person("111111111", "6911111111"),
                person("222222222", "6922222222")));

        List<PersonResponse> result = personService.getAllPeople();

        assertEquals(2, result.size());
        assertEquals("111111111", result.get(0).afm());
        assertEquals("222222222", result.get(1).afm());
    }
}
