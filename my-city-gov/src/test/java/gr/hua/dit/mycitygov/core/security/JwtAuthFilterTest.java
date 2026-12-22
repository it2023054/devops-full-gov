package gr.hua.dit.mycitygov.core.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

class JwtAuthFilterTest {

    private static final String SECRET = "test-secret-test-secret-test-secret-123";
    private static final String PROTECTED_PATH = "/api/v1/statistics/requests";

    private JwtService jwtService;
    private JwtAuthFilter filter;

    @BeforeEach
    void setUp() {
        jwtService = new JwtService(SECRET, "issuer", "audience", 60L);
        filter = new JwtAuthFilter(jwtService);
        SecurityContextHolder.clearContext();
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    private MockHttpServletRequest request(String path, String authorization) {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", path);
        request.setServletPath(path);
        if (authorization != null) {
            request.addHeader("Authorization", authorization);
        }
        return request;
    }

    @Test
    void validTokenGrantsRolesAsAuthorities() throws Exception {
        String token = jwtService.issue("client01", List.of("INTEGRATION_READ"));
        MockHttpServletResponse response = new MockHttpServletResponse();
        MockFilterChain chain = new MockFilterChain();

        filter.doFilter(request(PROTECTED_PATH, "Bearer " + token), response, chain);

        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        assertNotNull(auth);
        assertEquals("client01", auth.getName());
        assertTrue(auth.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_INTEGRATION_READ")));
        assertNotNull(chain.getRequest(), "The request must continue down the filter chain");
    }

    @Test
    void invalidTokenIsRejectedWith401() throws Exception {
        MockHttpServletResponse response = new MockHttpServletResponse();
        MockFilterChain chain = new MockFilterChain();

        filter.doFilter(request(PROTECTED_PATH, "Bearer not-a-real-token"), response, chain);

        assertEquals(401, response.getStatus());
        assertNull(SecurityContextHolder.getContext().getAuthentication());
        assertNull(chain.getRequest(), "The request must NOT continue after a failed authentication");
    }

    @Test
    void requestWithoutTokenIsNotAuthenticated() throws Exception {
        MockHttpServletResponse response = new MockHttpServletResponse();
        MockFilterChain chain = new MockFilterChain();

        filter.doFilter(request(PROTECTED_PATH, null), response, chain);

        assertNull(SecurityContextHolder.getContext().getAuthentication());
        assertNotNull(chain.getRequest(), "Authorization is left to Spring Security");
    }

    @Test
    void tokenEndpointIsNotFiltered() throws Exception {
        MockHttpServletResponse response = new MockHttpServletResponse();
        MockFilterChain chain = new MockFilterChain();

        filter.doFilter(request("/api/v1/auth/client-tokens", "Bearer garbage"), response, chain);

        assertNotEquals401(response);
        assertNotNull(chain.getRequest());
    }

    private void assertNotEquals401(MockHttpServletResponse response) {
        assertTrue(response.getStatus() != 401, "The token endpoint must not be blocked by the JWT filter");
    }
}
