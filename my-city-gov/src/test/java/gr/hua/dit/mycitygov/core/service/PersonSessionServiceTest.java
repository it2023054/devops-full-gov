package gr.hua.dit.mycitygov.core.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;

import gr.hua.dit.mycitygov.core.service.model.Person;
import gr.hua.dit.mycitygov.core.service.model.PersonType;

class PersonSessionServiceTest {

    private PersonSessionService service;

    @BeforeEach
    void setUp() {
        service = new PersonSessionService(new MockHttpSession());
    }

    private Person person(PersonType type) {
        return new Person("123456789", "01019012345", "Maria", "Papadopoulou",
                "6912345678", type, Set.of());
    }

    @Test
    void nobodyIsLoggedInInitially() {
        assertFalse(service.isLoggedIn());
        assertFalse(service.isLoggedIn(PersonType.CITIZEN));
        assertNull(service.getLoggedInPerson());
    }

    @Test
    void loggedInPersonMatchesOnlyTheirOwnType() {
        service.setLoggedInPerson(person(PersonType.CITIZEN));

        assertTrue(service.isLoggedIn());
        assertTrue(service.isLoggedIn(PersonType.CITIZEN));
        assertFalse(service.isLoggedIn(PersonType.EMPLOYEE));
        assertFalse(service.isLoggedIn(PersonType.ADMIN));
    }

    @Test
    void logoutClearsThePerson() {
        service.setLoggedInPerson(person(PersonType.ADMIN));

        service.logout();

        assertFalse(service.isLoggedIn());
        assertNull(service.getLoggedInPerson());
    }
}
