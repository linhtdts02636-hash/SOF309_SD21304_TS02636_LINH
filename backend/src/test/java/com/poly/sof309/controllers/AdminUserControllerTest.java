package com.poly.sof309.controllers;

import controller.AdminUserController;
import dao.UserDao;
import entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.Collections;

import static com.poly.sof309.controllers.ControllerTestSupport.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AdminUserControllerTest {

    AdminUserController controller;
    UserDao userDao;

    @BeforeEach
    void setup() {
        controller = new AdminUserController();
        userDao = mock(UserDao.class);
        inject(controller, "userDao", userDao);
    }

    @ParameterizedTest
    @CsvSource({
            "0,1",
            "-1,1",
            "1,0",
            "1,999"
    })
    @DisplayName("Boundary pagination/status params handled for list users")
    void listUsers_boundaryPagination(String page, String limit) throws Exception {
        when(userDao.countActive(any())).thenReturn(0L);
        when(userDao.findActiveAll(anyInt(), anyInt(), any())).thenReturn(Collections.emptyList());
        var req = mockRequest("/api/v1/admin/users", "GET");
        setQueryParam(req, "page", page);
        setQueryParam(req, "limit", limit);
        setQueryParam(req, "status", "active");
        var res = mockResponse();

        controller.doGet(req, res.resp);

        assertEquals(200, res.getStatus());
        assertTrue(res.getBody().contains("\"pagination\""));
    }

    @Test
    @DisplayName("Get user: missing identifier returns 400")
    void getUser_missingIdentifier() throws Exception {
        var req = mockRequest("/api/v1/admin/user", "GET");
        var res = mockResponse();
        controller.doGet(req, res.resp);
        assertEquals(400, res.getStatus());
        assertTrue(res.getBody().contains("Provide id, username, or email"));
    }

    @Test
    @DisplayName("Get user: not found returns 404")
    void getUser_notFound() throws Exception {
        when(userDao.findById(123)).thenReturn(null);
        var req = mockRequest("/api/v1/admin/user", "GET");
        setQueryParam(req, "id", "123");
        var res = mockResponse();
        controller.doGet(req, res.resp);
        assertEquals(404, res.getStatus());
    }

    @ParameterizedTest
    @CsvSource({
            "ban,''",
            "ban,abc",
            "reactivate,''",
            "reactivate,abc"
    })
    @DisplayName("Boundary/invalid id for ban/reactivate returns 400")
    void banReactivate_invalidId(String action, String id) throws Exception {
        var req = mockRequest("/api/v1/admin/user/" + action, "PUT");
        setQueryParam(req, "id", id);
        var res = mockResponse();
        controller.doPut(req, res.resp);
        assertEquals(400, res.getStatus());
    }

    @Test
    @DisplayName("Exception case: DAO throws runtime exception (assertThrows)")
    void listUsers_daoException_assertThrows() throws Exception {
        when(userDao.countActive(any())).thenThrow(new RuntimeException("db failure"));
        var req = mockRequest("/api/v1/admin/users", "GET");
        setQueryParam(req, "status", "active");
        var res = mockResponse();
        assertThrows(RuntimeException.class, () -> controller.doGet(req, res.resp));
    }
}