package com.poly.sof309.controllers;

import controller.AdminTeamController;
import dao.TeamDao;
import dao.UserDao;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.Collections;

import static com.poly.sof309.controllers.ControllerTestSupport.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class AdminTeamControllerTest {

    AdminTeamController controller;
    TeamDao teamDao;
    UserDao userDao;

    @BeforeEach
    void setup() {
        controller = new AdminTeamController();
        teamDao = mock(TeamDao.class);
        userDao = mock(UserDao.class);
        inject(controller, "teamDao", teamDao);
        inject(controller, "userDao", userDao);
    }

    @ParameterizedTest
    @CsvSource({
            "0,1",
            "-1,1",
            "1,0",
            "1,999"
    })
    @DisplayName("Boundary pagination values handled for list teams")
    void listTeams_boundaryPagination(String page, String limit) throws Exception {
        when(teamDao.countFiltered(anyString())).thenReturn(0L);
        when(teamDao.findWithStats(anyInt(), anyInt(), any(), any(), any(), anyString())).thenReturn(Collections.emptyList());
        var req = mockRequest("/api/v1/admin/teams", "GET");
        setQueryParam(req, "page", page);
        setQueryParam(req, "limit", limit);
        setQueryParam(req, "status", "active");
        var res = mockResponse();
        controller.doGet(req, res.resp);
        assertEquals(200, res.getStatus());
        assertTrue(res.getBody().contains("\"pagination\""));
    }

    @Test
    @DisplayName("Get team: missing id/name returns 400")
    void getTeam_missingParams() throws Exception {
        var req = mockRequest("/api/v1/admin/team", "GET");
        var res = mockResponse();
        controller.doGet(req, res.resp);
        assertEquals(400, res.getStatus());
        assertTrue(res.getBody().contains("Provide id or name"));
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
        var req = mockRequest("/api/v1/admin/team/" + action, "PUT");
        setQueryParam(req, "id", id);
        var res = mockResponse();
        controller.doPut(req, res.resp);
        assertEquals(400, res.getStatus());
    }

    @Test
    @DisplayName("Exception case: DAO throws runtime exception (assertThrows)")
    void listTeams_daoException_assertThrows() throws Exception {
        when(teamDao.countFiltered(anyString())).thenThrow(new RuntimeException("db failure"));
        var req = mockRequest("/api/v1/admin/teams", "GET");
        var res = mockResponse();
        assertThrows(RuntimeException.class, () -> controller.doGet(req, res.resp));
    }
}