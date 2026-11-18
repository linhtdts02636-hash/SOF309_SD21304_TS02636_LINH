package com.poly.sof309.controllers;

import controller.AdminWarningController;
import dao.WarningDao;
import entity.User;
import entity.Warning;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.Map;

import static com.poly.sof309.controllers.ControllerTestSupport.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class AdminWarningControllerTest {

    AdminWarningController controller;
    WarningDao warningDao;

    @BeforeEach
    void setup() {
        controller = new AdminWarningController();
        warningDao = mock(WarningDao.class);
        inject(controller, "warningDao", warningDao);
    }

    @ParameterizedTest
    @CsvSource({
            "'',400,reason is required",
            "'   ',400,reason is required"
    })
    @DisplayName("Boundary: create warning requires non-empty reason")
    void create_missingReason(String reason, int expectedStatus, String msg) throws Exception {
        var req = mockRequest("/api/v1/admin/warning", "POST");
        req.getSession().setAttribute("user", new User());
        setJsonBody(req, Map.of("reason", reason, "userId", 1, "startDate", "2026-01-01", "endDate", "2026-01-02"));
        var res = mockResponse();

        controller.doPost(req, res.resp);

        assertEquals(expectedStatus, res.getStatus());
        assertTrue(res.getBody().contains(msg));
    }

    @Test
    @DisplayName("Boundary: create warning requires userId or teamId")
    void create_missingTarget() throws Exception {
        var req = mockRequest("/api/v1/admin/warning", "POST");
        req.getSession().setAttribute("user", new User());
        setJsonBody(req, Map.of("reason", "r", "startDate", "2026-01-01", "endDate", "2026-01-02"));
        var res = mockResponse();
        controller.doPost(req, res.resp);
        assertEquals(400, res.getStatus());
        assertTrue(res.getBody().contains("Provide userId or teamId"));
    }

    @ParameterizedTest
    @CsvSource({
            "2026/01/01,2026-01-02",
            "01-01-2026,2026-01-02",
            "2026-13-01,2026-01-02"
    })
    @DisplayName("Boundary: invalid date format returns 400 for non-instant warning")
    void create_invalidDateFormat(String start, String end) throws Exception {
        var req = mockRequest("/api/v1/admin/warning", "POST");
        req.getSession().setAttribute("user", new User());
        setJsonBody(req, Map.of("reason", "late", "userId", 5, "startDate", start, "endDate", end));
        var res = mockResponse();
        controller.doPost(req, res.resp);
        assertEquals(400, res.getStatus());
        assertTrue(res.getBody().contains("Invalid date format"));
    }

    @ParameterizedTest
    @CsvSource({
            "'',400",
            "abc,400"
    })
    @DisplayName("Boundary: warning id missing/invalid on get/delete returns 400")
    void idBoundary(String id, int expectedStatus) throws Exception {
        var getReq = mockRequest("/api/v1/admin/warning", "GET");
        setQueryParam(getReq, "id", id);
        var getRes = mockResponse();
        controller.doGet(getReq, getRes.resp);
        assertEquals(expectedStatus, getRes.getStatus());

        var delReq = mockRequest("/api/v1/admin/warning", "DELETE");
        setQueryParam(delReq, "id", id);
        var delRes = mockResponse();
        controller.doDelete(delReq, delRes.resp);
        assertEquals(expectedStatus, delRes.getStatus());
    }

    @Test
    @DisplayName("Exception case: DAO throws runtime exception (assertThrows)")
    void list_daoException_assertThrows() throws Exception {
        when(warningDao.count()).thenThrow(new RuntimeException("db error"));
        var req = mockRequest("/api/v1/admin/warnings", "GET");
        var res = mockResponse();
        assertThrows(RuntimeException.class, () -> controller.doGet(req, res.resp));
    }
}