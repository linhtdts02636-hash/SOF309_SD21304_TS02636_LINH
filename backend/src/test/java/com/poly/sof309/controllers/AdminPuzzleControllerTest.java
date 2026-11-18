package com.poly.sof309.controllers;

import controller.AdminPuzzleController;
import dao.ContestDao;
import dao.LanguageDao;
import dao.PuzzleDao;
import entity.Puzzle;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.Map;

import static com.poly.sof309.controllers.ControllerTestSupport.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyInt;
import static org.mockito.Mockito.*;

class AdminPuzzleControllerTest {

    AdminPuzzleController controller;
    PuzzleDao puzzleDao;
    LanguageDao languageDao;
    ContestDao contestDao;

    @BeforeEach
    void setup() {
        controller = new AdminPuzzleController();
        puzzleDao = mock(PuzzleDao.class);
        languageDao = mock(LanguageDao.class);
        contestDao = mock(ContestDao.class);
        inject(controller, "puzzleDao", puzzleDao);
        inject(controller, "languageDao", languageDao);
        inject(controller, "contestDao", contestDao);
    }

    @ParameterizedTest
    @CsvSource({
            "'',400",
            "'   ',400"
    })
    @DisplayName("Boundary: create puzzle rejects empty title")
    void create_emptyTitle(String title, int expectedStatus) throws Exception {
        var req = mockRequest("/api/v1/admin/puzzle", "POST");
        setJsonBody(req, Map.of("title", title, "content", "c", "functionName", "f", "difficulty", "Easy", "score", 10));
        var res = mockResponse();

        controller.doPost(req, res.resp);

        assertEquals(expectedStatus, res.getStatus());
        assertTrue(res.getBody().contains("title is required"));
    }

    @ParameterizedTest
    @CsvSource({
            "abc,400",
            "'',400"
    })
    @DisplayName("Boundary: get/delete/update puzzle invalid or missing id returns 400")
    void invalidOrMissingId(String id, int expectedStatus) throws Exception {
        // GET detail
        var getReq = mockRequest("/api/v1/admin/puzzle", "GET");
        setQueryParam(getReq, "id", id);
        var getRes = mockResponse();
        controller.doGet(getReq, getRes.resp);
        assertEquals(expectedStatus, getRes.getStatus());

        // DELETE
        var delReq = mockRequest("/api/v1/admin/puzzle", "DELETE");
        setQueryParam(delReq, "id", id);
        var delRes = mockResponse();
        controller.doDelete(delReq, delRes.resp);
        assertEquals(expectedStatus, delRes.getStatus());

        // PUT
        var putReq = mockRequest("/api/v1/admin/puzzle", "PUT");
        setQueryParam(putReq, "id", id);
        setJsonBody(putReq, Map.of("title", "t"));
        var putRes = mockResponse();
        controller.doPut(putReq, putRes.resp);
        assertEquals(expectedStatus, putRes.getStatus());
    }

    @ParameterizedTest
    @CsvSource({
            "0", "1", "100", "9999"
    })
    @DisplayName("Boundary score values accepted on create without validation error")
    void create_scoreBoundaries(String score) throws Exception {
        var req = mockRequest("/api/v1/admin/puzzle", "POST");
        setJsonBody(req, Map.of(
                "title", "Puzzle " + score,
                "content", "content",
                "functionName", "solve",
                "difficulty", "Easy",
                "score", Integer.parseInt(score)
        ));
        var res = mockResponse();

        controller.doPost(req, res.resp);

        assertEquals(200, res.getStatus());
        verify(puzzleDao, times(1)).create(any(Puzzle.class));
    }

    @Test
    @DisplayName("Update: not found returns 404")
    void update_notFound() throws Exception {
        when(puzzleDao.findById(99)).thenReturn(null);
        var req = mockRequest("/api/v1/admin/puzzle", "PUT");
        setQueryParam(req, "id", "99");
        setJsonBody(req, Map.of("title", "new"));
        var res = mockResponse();

        controller.doPut(req, res.resp);

        assertEquals(404, res.getStatus());
    }

    @Test
    @DisplayName("Exception case: DAO throws runtime exception (assertThrows)")
    void list_daoException_assertThrows() throws Exception {
        when(puzzleDao.count(any(), any(), any())).thenThrow(new RuntimeException("db down"));
        var req = mockRequest("/api/v1/admin/puzzles", "GET");
        var res = mockResponse();

        assertThrows(RuntimeException.class, () -> controller.doGet(req, res.resp));
    }
}