package lk.sliit.visionacademy.sports_academy_management.config;

import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.junit.jupiter.api.Assertions.*;

class AuthInterceptorTest {
    private final AuthInterceptor interceptor = new AuthInterceptor();

    @Test
    void redirectsAnonymousPageRequestsToLogin() throws Exception {
        var request = new MockHttpServletRequest("GET", "/players");
        var response = new MockHttpServletResponse();
        assertFalse(interceptor.preHandle(request, response, new Object()));
        assertEquals("/login", response.getRedirectedUrl());
    }

    @Test
    void returnsUnauthorizedForAnonymousApiRequests() throws Exception {
        var request = new MockHttpServletRequest("GET", "/api/players");
        var response = new MockHttpServletResponse();
        assertFalse(interceptor.preHandle(request, response, new Object()));
        assertEquals(401, response.getStatus());
    }

    @Test
    void allowsCoachToReadScopedPlayerRecords() throws Exception {
        var request = new MockHttpServletRequest("GET", "/api/players");
        request.getSession().setAttribute("user", "coach");
        request.getSession().setAttribute("role", "COACH");
        var response = new MockHttpServletResponse();
        assertTrue(interceptor.preHandle(request, response, new Object()));
    }

    @Test
    void deniesCoachPlayerWrites() throws Exception {
        var request = new MockHttpServletRequest("POST", "/api/players");
        request.getSession().setAttribute("user", "coach");
        request.getSession().setAttribute("role", "COACH");
        var response = new MockHttpServletResponse();
        assertFalse(interceptor.preHandle(request, response, new Object()));
        assertEquals(403, response.getStatus());
    }

    @Test
    void deniesFeesAndParentAdministrationToPlayerAccounts() throws Exception {
        for (String path : new String[]{"/fee-structures", "/payments/view", "/api/payments", "/parents"}) {
            var request = new MockHttpServletRequest("GET", path);
            request.getSession().setAttribute("user", "player");
            request.getSession().setAttribute("role", "PLAYER");
            var response = new MockHttpServletResponse();
            assertFalse(interceptor.preHandle(request, response, new Object()), path);
            assertEquals(403, response.getStatus(), path);
        }
    }

    @Test
    void allowsPlayerToReadOnlyTheirPlayerModuleApis() throws Exception {
        var request = new MockHttpServletRequest("GET", "/api/players");
        request.getSession().setAttribute("user", "player");
        request.getSession().setAttribute("role", "PLAYER");
        assertTrue(interceptor.preHandle(request, new MockHttpServletResponse(), new Object()));
    }

    @Test
    void permitsAdminToUsePlayerAdministration() throws Exception {
        var request = new MockHttpServletRequest("GET", "/api/players");
        request.getSession().setAttribute("user", "admin");
        request.getSession().setAttribute("role", "ADMIN");
        assertTrue(interceptor.preHandle(request, new MockHttpServletResponse(), new Object()));
    }
}
