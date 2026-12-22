package gr.hua.dit.mycitygov.web.ui;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Set;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.springframework.ui.ConcurrentModel;
import org.springframework.ui.Model;
import org.springframework.web.server.ResponseStatusException;

import gr.hua.dit.mycitygov.core.service.AdminService;
import gr.hua.dit.mycitygov.core.service.CitizenService;
import gr.hua.dit.mycitygov.core.service.EmployeeService;
import gr.hua.dit.mycitygov.core.service.PersonSessionService;
import gr.hua.dit.mycitygov.core.service.StorageService;
import gr.hua.dit.mycitygov.core.service.model.Person;
import gr.hua.dit.mycitygov.core.service.model.PersonType;

/**
 * Ελέγχει ότι κάθε ρόλος (ADMIN / EMPLOYEE / CITIZEN) μπαίνει ΜΟΝΟ στο δικό του
 * τμήμα της εφαρμογής. Οι controllers ελέγχουν τον ρόλο στη μέθοδο checkLogin().
 */
class UiRoleAccessTest {

    private PersonSessionService session;
    private AdminController adminController;
    private CitizenController citizenController;
    private EmployeeController employeeController;

    @BeforeEach
    void setUp() {
        session = mock(PersonSessionService.class);
        adminController = new AdminController(session, mock(AdminService.class));
        citizenController = new CitizenController(session, mock(CitizenService.class), mock(StorageService.class));
        employeeController = new EmployeeController(session, mock(EmployeeService.class));
    }

    private void loginAs(PersonType type) {
        Person person = new Person("123456789", "01019012345", "Maria", "Papadopoulou",
                "6912345678", type, Set.of());
        when(session.getLoggedInPerson()).thenReturn(person);
    }

    private void assertNotFound(Runnable action) {
        ResponseStatusException ex = assertThrows(ResponseStatusException.class, action::run);
        assertEquals(404, ex.getStatusCode().value());
    }

    @ParameterizedTest
    @EnumSource(PersonType.class)
    void adminAreaIsOpenOnlyToAdmins(PersonType type) {
        loginAs(type);
        Model model = new ConcurrentModel();

        if (type == PersonType.ADMIN) {
            assertDoesNotThrow(() -> adminController.checkLogin(model));
        } else {
            assertNotFound(() -> adminController.checkLogin(model));
        }
    }

    @ParameterizedTest
    @EnumSource(PersonType.class)
    void employeeAreaIsOpenOnlyToEmployees(PersonType type) {
        loginAs(type);
        Model model = new ConcurrentModel();

        if (type == PersonType.EMPLOYEE) {
            assertDoesNotThrow(() -> employeeController.checkLogin(model));
        } else {
            assertNotFound(() -> employeeController.checkLogin(model));
        }
    }

    @ParameterizedTest
    @EnumSource(PersonType.class)
    void citizenAreaIsOpenOnlyToCitizens(PersonType type) {
        loginAs(type);
        Model model = new ConcurrentModel();

        if (type == PersonType.CITIZEN) {
            assertDoesNotThrow(() -> citizenController.checkLogin(model));
        } else {
            assertNotFound(() -> citizenController.checkLogin(model));
        }
    }

    @Test
    void nobodyLoggedInCannotEnterAnyArea() {
        when(session.getLoggedInPerson()).thenReturn(null);
        Model model = new ConcurrentModel();

        assertNotFound(() -> adminController.checkLogin(model));
        assertNotFound(() -> employeeController.checkLogin(model));
        assertNotFound(() -> citizenController.checkLogin(model));
    }
}
