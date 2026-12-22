package gr.hua.dit.mycitygov.core.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.when;

import java.util.Optional;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import gr.hua.dit.mycitygov.core.model.Client;
import gr.hua.dit.mycitygov.core.repository.ClientRepository;

@ExtendWith(MockitoExtension.class)
class ClientDetailsServiceTest {

    @Mock
    private ClientRepository clientRepository;

    @InjectMocks
    private ClientDetailsService service;

    private Client client() {
        return new Client(1L, "client01", "s3cret", " integration_read , other_role ");
    }

    @Test
    void correctCredentialsReturnNormalizedRoles() {
        when(clientRepository.findByName("client01")).thenReturn(Optional.of(client()));

        Optional<ClientDetails> result = service.authenticate("client01", "s3cret");

        assertTrue(result.isPresent());
        assertEquals(Set.of("INTEGRATION_READ", "OTHER_ROLE"), result.get().roles());
    }

    @Test
    void wrongSecretIsRejected() {
        when(clientRepository.findByName("client01")).thenReturn(Optional.of(client()));

        assertTrue(service.authenticate("client01", "wrong").isEmpty());
    }

    @Test
    void unknownClientIsRejected() {
        when(clientRepository.findByName("nobody")).thenReturn(Optional.empty());

        assertTrue(service.authenticate("nobody", "whatever").isEmpty());
    }
}
