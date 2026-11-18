package com.poly.sof309.controllers;

import controller.PuzzleController;
import dao.PuzzleDao;
import entity.Puzzle;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.Collections;
import java.util.List;

import static com.poly.sof309.controllers.ControllerTestSupport.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

class PuzzleControllerTest {

    PuzzleController controller;
    PuzzleDao puzzleDao;

    @BeforeEach
    void setup() {
        controller = new PuzzleController();
        puzzleDao = mock(PuzzleDao.class);
        inject(controller, "puzzleDao", puzzleDao);
    }

    @ParameterizedTest
    @CsvSource({
            "abc,400",
            "'',200",
            "-1,404"
    })
    @DisplayName("Boundary/value checks: invalid id formats and not found")
    void getById_boundaryAndErrors(String id, int expectedStatus) throws Exception {
        var req = mockRequest("/api/v1/puzzles", "GET");
        setQueryParam(req, "id", id);
        when(puzzleDao.findById(anyInt())).thenReturn(null);
        when(puzzleDao.count(any(), any(), any())).thenReturn(0L);
        when(puzzleDao.findAll(anyInt(), anyInt(), any(), any(), any())).thenReturn(Collections.emptyList());
        var res = mockResponse();

        controller.doGet(req, res.resp);

        assertEquals(expectedStatus, res.getStatus());
    }

    @ParameterizedTest
    @CsvSource({
            "0,1,0,1",      // page lower bound -> normalized to 1
            "-5,1,0,1",
            "2,0,0,1",      // limit lower bound -> normalized to 1
            "1,500,0,1"     // limit upper bound -> capped at 100 (indirectly via no crash)
    })
    @DisplayName("Boundary pagination values are handled safely")
    void list_boundaryPagination(String page, String limit, long total, int normalizedPage) throws Exception {
        when(puzzleDao.count(any(), any(), any())).thenReturn(total);
        when(puzzleDao.findAll(anyInt(), anyInt(), any(), any(), any())).thenReturn(Collections.emptyList());

        var req = mockRequest("/api/v1/puzzles", "GET");
        setQueryParam(req, "page", page);
        setQueryParam(req, "limit", limit);
        var res = mockResponse();

        controller.doGet(req, res.resp);

        assertEquals(200, res.getStatus());
        assertTrue(res.getBody().contains("\"pagination\""));
    }

    @Test
    @DisplayName("Error/exception case: DAO runtime exception propagates (assertThrows)")
    void list_daoThrows_assertThrows() throws Exception {
        when(puzzleDao.count(any(), any(), any())).thenThrow(new RuntimeException("db error"));
        var req = mockRequest("/api/v1/puzzles", "GET");
        var res = mockResponse();

        assertThrows(RuntimeException.class, () -> controller.doGet(req, res.resp));
    }
}