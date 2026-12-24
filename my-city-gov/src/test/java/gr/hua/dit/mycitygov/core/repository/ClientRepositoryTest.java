package gr.hua.dit.mycitygov.core.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import gr.hua.dit.mycitygov.core.model.Client;
import jakarta.persistence.EntityManager;

@DataJpaTest(properties = {
        "spring.test.database.replace=none",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class ClientRepositoryTest extends AbstractPostgresRepositoryTest {

    @Autowired
    private ClientRepository clientRepository;

    @Autowired
    private EntityManager entityManager;

    private void flushAndClear() {
        entityManager.flush();
        entityManager.clear();
    }

    @Test
    void findByNameReturnsSavedClientWithItsRoles() {
        clientRepository.save(new Client(null, "client01", "s3cret", "INTEGRATION_READ,OTHER"));
        flushAndClear();

        Optional<Client> found = clientRepository.findByName("client01");

        assertTrue(found.isPresent());
        assertEquals("s3cret", found.get().getSecret());
        assertEquals("INTEGRATION_READ,OTHER", found.get().getRolesCsv());
    }

    @Test
    void findByNameReturnsEmptyForUnknownClient() {
        assertTrue(clientRepository.findByName("nobody").isEmpty());
    }
}
