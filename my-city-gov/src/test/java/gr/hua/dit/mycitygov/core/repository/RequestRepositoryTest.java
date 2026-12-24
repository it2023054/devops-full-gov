package gr.hua.dit.mycitygov.core.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

import gr.hua.dit.mycitygov.core.model.Request;
import gr.hua.dit.mycitygov.core.model.RequestStatus;
import gr.hua.dit.mycitygov.core.service.model.ServiceType;
import jakarta.persistence.EntityManager;

@DataJpaTest(properties = {
        "spring.test.database.replace=none",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class RequestRepositoryTest extends AbstractPostgresRepositoryTest {

    @Autowired
    private RequestRepository requestRepository;

    @Autowired
    private EntityManager entityManager;

    private Request request(String afm, ServiceType type, RequestStatus status) {
        Request request = new Request();
        request.setCitizenAfm(afm);
        request.setServiceType(type);
        request.setStatus(status);
        request.setCreatedAt(LocalDateTime.of(2027, 1, 15, 12, 0));
        return request;
    }

    private void flushAndClear() {
        entityManager.flush();
        entityManager.clear();
    }

    @Test
    void findByCitizenAfmReturnsOnlyThatCitizensRequests() {
        requestRepository.save(request("111111111", ServiceType.SIDEWALK_OCCUPANCY_PERMIT, RequestStatus.SUBMITTED));
        requestRepository.save(request("111111111", ServiceType.STREET_LIGHTING_ISSUE_REPORT, RequestStatus.RECEIVED));
        requestRepository.save(request("222222222", ServiceType.SIDEWALK_OCCUPANCY_PERMIT, RequestStatus.SUBMITTED));
        flushAndClear();

        List<Request> result = requestRepository.findByCitizenAfm("111111111");

        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(r -> r.getCitizenAfm().equals("111111111")));
    }

    @Test
    void findByServiceTypeInFiltersByServiceType() {
        requestRepository.save(request("111111111", ServiceType.SIDEWALK_OCCUPANCY_PERMIT, RequestStatus.SUBMITTED));
        requestRepository.save(request("222222222", ServiceType.STREET_LIGHTING_ISSUE_REPORT, RequestStatus.SUBMITTED));
        flushAndClear();

        List<Request> result = requestRepository.findByServiceTypeIn(Set.of(ServiceType.STREET_LIGHTING_ISSUE_REPORT));

        assertEquals(1, result.size());
        assertEquals("222222222", result.get(0).getCitizenAfm());
    }

    @Test
    void findByServiceTypeInWithEmptySetReturnsNothing() {
        requestRepository.save(request("111111111", ServiceType.SIDEWALK_OCCUPANCY_PERMIT, RequestStatus.SUBMITTED));
        flushAndClear();

        assertTrue(requestRepository.findByServiceTypeIn(Set.of()).isEmpty());
    }

    @Test
    void optionalFieldsCanBeNull() {
        Request saved = requestRepository.save(
                request("111111111", ServiceType.SIDEWALK_OCCUPANCY_PERMIT, RequestStatus.SUBMITTED));
        flushAndClear();

        Request reloaded = requestRepository.findById(saved.getId()).orElseThrow();

        assertNull(reloaded.getNote());
        assertNull(reloaded.getResponse());
        assertNull(reloaded.getFileName());
    }

    @Test
    void statusAndTextFieldsRoundTrip() {
        Request request = request("111111111", ServiceType.SIDEWALK_OCCUPANCY_PERMIT, RequestStatus.IN_PROGRESS);
        request.setNote("Παρακαλώ επιτάχυνση");
        request.setResponse("Σε εξέλιξη");
        Request saved = requestRepository.save(request);
        flushAndClear();

        Request reloaded = requestRepository.findById(saved.getId()).orElseThrow();

        assertEquals(RequestStatus.IN_PROGRESS, reloaded.getStatus());
        assertEquals("Παρακαλώ επιτάχυνση", reloaded.getNote());
        assertEquals("Σε εξέλιξη", reloaded.getResponse());
    }

    @Test
    void requestWithoutStatusIsRejected() {
        Request invalid = request("111111111", ServiceType.SIDEWALK_OCCUPANCY_PERMIT, null);

        assertThrows(DataIntegrityViolationException.class, () -> requestRepository.saveAndFlush(invalid));
    }
}
