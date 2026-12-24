package gr.hua.dit.mycitygov.core.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.dao.DataIntegrityViolationException;

import gr.hua.dit.mycitygov.core.model.Appointment;
import gr.hua.dit.mycitygov.core.service.model.ServiceType;
import jakarta.persistence.EntityManager;

@DataJpaTest(properties = {
        "spring.test.database.replace=none",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class AppointmentRepositoryTest extends AbstractPostgresRepositoryTest {

    private static final LocalDateTime NINE = LocalDateTime.of(2027, 2, 1, 9, 0);
    private static final LocalDateTime TEN = LocalDateTime.of(2027, 2, 1, 10, 0);

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private EntityManager entityManager;

    private Appointment appointment(String afm, ServiceType type, LocalDateTime dateTime) {
        Appointment appointment = new Appointment();
        appointment.setCitizenAfm(afm);
        appointment.setServiceType(type);
        appointment.setDateTime(dateTime);
        return appointment;
    }

    private void flushAndClear() {
        entityManager.flush();
        entityManager.clear();
    }

    @Test
    void findByCitizenAfmReturnsOnlyThatCitizensAppointments() {
        appointmentRepository.save(appointment("111111111", ServiceType.SIDEWALK_OCCUPANCY_PERMIT, NINE));
        appointmentRepository.save(appointment("111111111", ServiceType.STREET_LIGHTING_ISSUE_REPORT, TEN));
        appointmentRepository.save(appointment("222222222", ServiceType.SIDEWALK_OCCUPANCY_PERMIT, NINE));
        flushAndClear();

        List<Appointment> result = appointmentRepository.findByCitizenAfm("111111111");

        assertEquals(2, result.size());
        assertTrue(result.stream().allMatch(a -> a.getCitizenAfm().equals("111111111")));
    }

    @Test
    void findByCitizenAfmReturnsEmptyForUnknownCitizen() {
        assertTrue(appointmentRepository.findByCitizenAfm("999999999").isEmpty());
    }

    @Test
    void findByServiceTypeInFiltersByServiceType() {
        appointmentRepository.save(appointment("111111111", ServiceType.SIDEWALK_OCCUPANCY_PERMIT, NINE));
        appointmentRepository.save(appointment("222222222", ServiceType.STREET_LIGHTING_ISSUE_REPORT, NINE));
        appointmentRepository.save(appointment("333333333", ServiceType.CERTIFICATE_OF_PERMANENT_RESIDENCE, NINE));
        flushAndClear();

        List<Appointment> result = appointmentRepository.findByServiceTypeIn(
                Set.of(ServiceType.SIDEWALK_OCCUPANCY_PERMIT, ServiceType.STREET_LIGHTING_ISSUE_REPORT));

        assertEquals(2, result.size());
        assertTrue(result.stream().noneMatch(
                a -> a.getServiceType() == ServiceType.CERTIFICATE_OF_PERMANENT_RESIDENCE));
    }

    @Test
    void findByServiceTypeInWithEmptySetReturnsNothing() {
        appointmentRepository.save(appointment("111111111", ServiceType.SIDEWALK_OCCUPANCY_PERMIT, NINE));
        flushAndClear();

        assertTrue(appointmentRepository.findByServiceTypeIn(Set.of()).isEmpty());
    }

    @Test
    void existsByCitizenAfmAndDateTimeDetectsDoubleBookingOfACitizen() {
        appointmentRepository.save(appointment("111111111", ServiceType.SIDEWALK_OCCUPANCY_PERMIT, NINE));
        flushAndClear();

        assertTrue(appointmentRepository.existsByCitizenAfmAndDateTime("111111111", NINE));
        assertFalse(appointmentRepository.existsByCitizenAfmAndDateTime("111111111", TEN));
        assertFalse(appointmentRepository.existsByCitizenAfmAndDateTime("222222222", NINE));
    }

    @Test
    void existsByServiceTypeAndDateTimeDetectsTakenSlot() {
        appointmentRepository.save(appointment("111111111", ServiceType.SIDEWALK_OCCUPANCY_PERMIT, NINE));
        flushAndClear();

        assertTrue(appointmentRepository.existsByServiceTypeAndDateTime(
                ServiceType.SIDEWALK_OCCUPANCY_PERMIT, NINE));
        assertFalse(appointmentRepository.existsByServiceTypeAndDateTime(
                ServiceType.SIDEWALK_OCCUPANCY_PERMIT, TEN));
        assertFalse(appointmentRepository.existsByServiceTypeAndDateTime(
                ServiceType.STREET_LIGHTING_ISSUE_REPORT, NINE));
    }

    @Test
    void newAppointmentIsNotAcceptedByDefault() {
        Appointment saved = appointmentRepository.save(
                appointment("111111111", ServiceType.SIDEWALK_OCCUPANCY_PERMIT, NINE));
        flushAndClear();

        Appointment reloaded = appointmentRepository.findById(saved.getId()).orElseThrow();

        assertFalse(reloaded.isAccepted());
    }

    @Test
    void appointmentWithoutCitizenAfmIsRejected() {
        Appointment invalid = appointment(null, ServiceType.SIDEWALK_OCCUPANCY_PERMIT, NINE);

        assertThrows(DataIntegrityViolationException.class,
                () -> appointmentRepository.saveAndFlush(invalid));
    }
}
