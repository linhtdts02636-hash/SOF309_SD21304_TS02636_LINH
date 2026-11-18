package com.poly.sof309.controllers;

import com.google.firebase.auth.FirebaseToken;
import controller.AuthController;
import dao.UserDao;
import dao.WarningDao;
import entity.User;
import entity.Warning;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.sql.Timestamp;
import java.util.HashMap;
import java.util.Map;

import static com.poly.sof309.controllers.ControllerTestSupport.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class AuthControllerTest {

    static class TestableAuthController extends AuthController {
        FirebaseToken tokenToReturn;
        RuntimeException verifyException;
        @Override protected void initFirebase() { /* no-op */ }
        @Override protected FirebaseToken verifyToken(String idToken) {
            if (verifyException != null) throw verifyException;
            return tokenToReturn;
        }
        @Override public void service(jakarta.servlet.http.HttpServletRequest req, jakarta.servlet.http.HttpServletResponse resp)
                throws jakarta.servlet.ServletException, java.io.IOException {
            super.service(req, resp);
        }
    }

    TestableAuthController controller;
    UserDao userDao;
    WarningDao warningDao;

    @BeforeEach
    void setup() {
        controller = new TestableAuthController();
        userDao = mock(UserDao.class);
        warningDao = mock(WarningDao.class);
        inject(controller, "userDao", userDao);
        inject(controller, "warningDao", warningDao);
    }

    @ParameterizedTest
    @CsvSource({
            "'',login,400",
            "'   ',login,400",
            "'',register,400"
    })
    @DisplayName("Boundary: missing idToken returns 400")
    void boundary_missingIdToken(String idToken, String action, int expectedStatus) throws Exception {
        var req = mockRequest("/api/v1/auth/" + action, "POST");
        Map<String, Object> body = new HashMap<>();
        body.put("idToken", idToken);
        setJsonBody(req, body);
        var res = mockResponse();

        controller.service(req, res.resp);

        assertEquals(expectedStatus, res.getStatus());
        assertTrue(res.getBody().contains("idToken is required"));
    }

    @ParameterizedTest
    @CsvSource({
            "bad-token,Invalid Firebase token",
            "expired-token,Invalid Firebase token"
    })
    @DisplayName("Boundary/invalid token: login/register return 401 when verification fails")
    void boundary_invalidToken(String token, String message) throws Exception {
        controller.tokenToReturn = null;
        for (String action : new String[]{"login", "register"}) {
            var req = mockRequest("/api/v1/auth/" + action, "POST");
            setJsonBody(req, Map.of("idToken", token, "username", "user1"));
            var res = mockResponse();
            controller.service(req, res.resp);
            assertEquals(401, res.getStatus(), "action=" + action);
            assertTrue(res.getBody().contains(message));
        }
    }

    @Test
    @DisplayName("Login: user not found returns 404")
    void login_userNotFound() throws Exception {
        FirebaseToken token = mock(FirebaseToken.class);
        when(token.getUid()).thenReturn("uid-1");
        controller.tokenToReturn = token;
        when(userDao.findByUsername("ghost")).thenReturn(null);

        var req = mockRequest("/api/v1/auth/login", "POST");
        setJsonBody(req, Map.of("idToken", "ok", "username", "ghost"));
        var res = mockResponse();
        controller.service(req, res.resp);

        assertEquals(404, res.getStatus());
        assertTrue(res.getBody().contains("User not found"));
    }

    @Test
    @DisplayName("Register: duplicate username returns 409")
    void register_duplicateUsername() throws Exception {
        FirebaseToken token = mock(FirebaseToken.class);
        when(token.getUid()).thenReturn("uid-2");
        when(token.getEmail()).thenReturn("a@b.com");
        controller.tokenToReturn = token;
        when(userDao.findByFirebaseUid("uid-2")).thenReturn(null);
        when(userDao.findByUsername("taken")).thenReturn(new User());

        var req = mockRequest("/api/v1/auth/register", "POST");
        setJsonBody(req, Map.of("idToken", "ok", "username", "taken"));
        var res = mockResponse();
        controller.service(req, res.resp);

        assertEquals(409, res.getStatus());
        assertTrue(res.getBody().contains("Username already taken"));
    }

    @Test
    @DisplayName("Me: unauthenticated returns 401")
    void me_unauthenticated() throws Exception {
        var req = mockRequest("/api/v1/auth/me", "GET");
        var res = mockResponse();
        controller.service(req, res.resp);
        assertEquals(401, res.getStatus());
        assertTrue(res.getBody().contains("Not authenticated"));
    }

    @Test
    @DisplayName("Exception handling: verification exception is thrown (assertThrows)")
    void verifyToken_businessException_assertThrows() throws Exception {
        controller.verifyException = new RuntimeException("firebase down");
        var req = mockRequest("/api/v1/auth/login", "POST");
        setJsonBody(req, Map.of("idToken", "boom"));
        var res = mockResponse();

        assertThrows(RuntimeException.class, () -> controller.service(req, res.resp));
    }

    @ParameterizedTest
    @CsvSource({
            "u,uid-u",          // short username edge
            "username20chars1234,uid-long" // longer username sample
    })
    @DisplayName("Boundary username/register flow: valid token reaches register logic without 400/401")
    void boundary_usernameLengths(String username, String uid) throws Exception {
        FirebaseToken token = mock(FirebaseToken.class);
        when(token.getUid()).thenReturn(uid);
        when(token.getEmail()).thenReturn("x@y.com");
        controller.tokenToReturn = token;
        when(userDao.findByFirebaseUid(uid)).thenReturn(null);
        when(userDao.findByUsername(username.trim())).thenReturn(null);
        // create() may set id internally in real impl; we just verify no early validation error
        doAnswer(inv -> inv.getArgument(0)).when(userDao).create(any(User.class));

        var req = mockRequest("/api/v1/auth/register", "POST");
        setJsonBody(req, Map.of("idToken", "ok", "username", username));
        var res = mockResponse();
        controller.service(req, res.resp);

        assertNotEquals(400, res.getStatus());
        assertNotEquals(401, res.getStatus());
    }
}