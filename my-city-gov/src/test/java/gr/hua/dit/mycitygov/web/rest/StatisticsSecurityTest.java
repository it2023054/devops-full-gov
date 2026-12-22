package gr.hua.dit.mycitygov.web.rest;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;

import gr.hua.dit.mycitygov.core.service.StatisticsService;

/**
 * Ελέγχει τα @PreAuthorize του StatisticsController: μόνο ο ρόλο INTEGRATION_READ
 * έχει πρόσβαση στα στατιστικά. Χρησιμοποιεί μικρό Spring context (χωρίς βάση).
 */
@SpringJUnitConfig(StatisticsSecurityTest.TestConfig.class)
class StatisticsSecurityTest {

    @Configuration
    @EnableMethodSecurity
    static class TestConfig {
        @Bean
        StatisticsService statisticsService() {
            return Mockito.mock(StatisticsService.class);
        }

        @Bean
        StatisticsController statisticsController(StatisticsService statisticsService) {
            return new StatisticsController(statisticsService);
        }
    }

    @Autowired
    private StatisticsController controller;

    @AfterEach
    void clearSecurityContext() {
        SecurityContextHolder.clearContext();
    }

    /** Όπως κάνει το JwtAuthFilter: ο ρόλος "X" γίνεται authority "ROLE_X". */
    private void authenticateWithRoles(String... roles) {
        List<GrantedAuthority> authorities = Arrays.stream(roles)
                .map(role -> (GrantedAuthority) new SimpleGrantedAuthority("ROLE_" + role))
                .toList();
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken("client01", null, authorities));
    }

    @Test
    void clientWithIntegrationReadCanReadRequestStatistics() {
        authenticateWithRoles("INTEGRATION_READ");

        assertDoesNotThrow(() -> controller.getRequestStatistics());
    }

    @Test
    void clientWithIntegrationReadCanReadAppointmentStatistics() {
        authenticateWithRoles("INTEGRATION_READ");

        assertDoesNotThrow(() -> controller.getAppointmentsStatistics());
    }

    @Test
    void clientWithOtherRoleIsDenied() {
        authenticateWithRoles("SOME_OTHER_ROLE");

        assertThrows(AccessDeniedException.class, () -> controller.getRequestStatistics());
        assertThrows(AccessDeniedException.class, () -> controller.getAppointmentsStatistics());
    }

    @Test
    void clientWithNoRolesIsDenied() {
        authenticateWithRoles();

        assertThrows(AccessDeniedException.class, () -> controller.getRequestStatistics());
    }

    @Test
    void unauthenticatedCallIsRejected() {
        assertThrows(AuthenticationException.class, () -> controller.getRequestStatistics());
    }
}
