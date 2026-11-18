package com.poly.sof309.controllers;

import controller.AdminAppealController;
import dao.AppealDao;
import dao.WarningDao;
import entity.Appeal;
import entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.Map;

import static com.poly.sof309.controllers.ControllerTestSupport.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AdminAppealControllerTest {

    AdminAppealController controller;
    AppealDao appealDao;
    WarningDao warningDao;

    @BeforeEach
    void setup() {
        controller = new AdminAppealController();
        appealDao = mock(AppealDao.class);
        warningDao = mock(WarningDao.class);
        inject(controller, "appealDao", appealDao);
        inject(controller, "warningDao", warningDao);
    }

    @ParameterizedTest
    @CsvSource({
            "'',400",
            "abc,400"
    })
    @DisplayName("Boundary: appeal id missing/invalid returns 400")
    void getAppeal_invalidId(String id, int expectedStatus) throws Exception {
        var req = mockRequest("/api/v1/admin/appeal", "GET");
        setQueryParam(req, "id", id);
        var res = mockResponse();
        controller.doGet(req, res.resp);
        assertEquals(expectedStatus, res.getStatus());
    }

    @Test
    @DisplayName("Review: unauthenticated admin session returns 401")
    void review_unauthenticated() throws Exception {
        var req = mockRequest("/api/v1/admin/appeal", "PUT");
        setQueryParam(req, "id", "1");
        setJsonBody(req, Map.of("status", "APPROVED"));
        var res = mockResponse();
        controller.doPut(req, res.resp);
        assertEquals(401, res.getStatus());
    }

    @ParameterizedTest
    @CsvSource({
            "PENDING",
            "approved",
            "''",
            "INVALID"
    })
    @DisplayName("Boundary: invalid review status returns 400")
    void review_invalidStatus(String status) throws Exception {
        Appeal appeal = new Appeal();
        appeal.setAppId(1);
        appeal.setAppStatus("PENDING");
        when(appealDao.findById(1)).thenReturn(appeal);

        var req = mockRequest("/api/v1/admin/appeal", "PUT");
        req.getSession().setAttribute("user", new User());
        setQueryParam(req, "id", "1");
        setJsonBody(req, Map.of("status", status == null ? "" : status.replace("''", "")));
        var res = mockResponse();
        controller.doPut(req, res.resp);

        assertEquals(400, res.getStatus());
    }

    @Test
    @DisplayName("Exception case: DAO throws runtime exception (assertThrows)")
    void list_daoException_assertThrows() throws Exception {
        when(appealDao.countByStatus(any())).thenThrow(new RuntimeException("db error"));
        var req = mockRequest("/api/v1/admin/appeals", "GET");
        var res = mockResponse();
        assertThrows(RuntimeException.class, () -> controller.doGet(req, res.resp));
    }
}