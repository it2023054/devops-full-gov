package gr.hua.dit.nocgov.core.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

import gr.hua.dit.nocgov.core.model.Person;
import gr.hua.dit.nocgov.core.model.PersonType;
import gr.hua.dit.nocgov.core.model.ServiceType;
import jakarta.persistence.EntityManager;

@DataJpaTest(properties = {
        "spring.test.database.replace=none",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class PersonRepositoryTest extends AbstractPostgresRepositoryTest {

    @Autowired
    private PersonRepository personRepository;

    @Autowired
    private EntityManager entityManager;

    private Person person(String afm, String amka, PersonType type, Set<ServiceType> services) {
        return new Person(afm, amka, "Maria", "Papadopoulou", "6912345678", type, services);
    }

    /** Γράφει στη βάση και καθαρίζει την cache, ώστε το επόμενο find να διαβάσει από το Postgres. */
    private void flushAndClear() {
        entityManager.flush();
        entityManager.clear();
    }

    @Test
    void findByAfmReturnsSavedPerson() {
        personRepository.save(person("123456789", "01019012345", PersonType.CITIZEN, Set.of()));
        flushAndClear();

        Optional<Person> found = personRepository.findByAfm("123456789");

        assertTrue(found.isPresent());
        assertEquals("01019012345", found.get().getAmka());
        assertEquals(PersonType.CITIZEN, found.get().getType());
    }

    @Test
    void findByAfmReturnsEmptyWhenMissing() {
        assertTrue(personRepository.findByAfm("000000000").isEmpty());
    }

    @Test
    void serviceTypesArePersistedInTheirOwnTable() {
        personRepository.save(person("222222222", "02029012345", PersonType.EMPLOYEE,
                Set.of(ServiceType.SIDEWALK_OCCUPANCY_PERMIT, ServiceType.STREET_LIGHTING_ISSUE_REPORT)));
        flushAndClear();

        Person found = personRepository.findByAfm("222222222").orElseThrow();

        assertEquals(
                Set.of(ServiceType.SIDEWALK_OCCUPANCY_PERMIT, ServiceType.STREET_LIGHTING_ISSUE_REPORT),
                found.getServiceTypes());
    }

    @Test
    void duplicateAmkaIsRejected() {
        personRepository.save(person("333333333", "03039012345", PersonType.CITIZEN, Set.of()));
        flushAndClear();

        assertThrows(DataIntegrityViolationException.class, () ->
                personRepository.saveAndFlush(
                        person("444444444", "03039012345", PersonType.CITIZEN, Set.of())));
    }

    @Test
    void findAllReturnsEverySavedPerson() {
        personRepository.save(person("555555555", "05059012345", PersonType.CITIZEN, Set.of()));
        personRepository.save(person("666666666", "06069012345", PersonType.ADMIN, Set.of()));
        flushAndClear();

        assertEquals(2, personRepository.findAll().size());
    }

    @Test
    void deletedPersonIsNoLongerFound() {
        personRepository.save(person("777777777", "07079012345", PersonType.CITIZEN, Set.of()));
        flushAndClear();

        personRepository.deleteById("777777777");
        flushAndClear();

        assertFalse(personRepository.findByAfm("777777777").isPresent());
    }
}
