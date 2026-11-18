package com.poly.sof309.controllers;

import controller.SubmissionController;
import dao.ProgressDao;
import dao.PuzzleDao;
import dao.TestcaseDao;
import dao.UserTrophyDao;
import entity.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import static com.poly.sof309.controllers.ControllerTestSupport.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SubmissionControllerTest {

    static class TestableSubmissionController extends SubmissionController {
        RuntimeException submitException;
        @Override public void init() { /* skip template loading from classpath in unit tests */ }
        @Override protected List<Map<String, Object>> submitToJudge0(List<Map<String, Object>> submissions) throws Exception {
            if (submitException != null) throw submitException;
            return List.of();
        }
        @Override protected Map<String, Object> fetchJudge0Result(String tokenStr) { return Map.of("submissions", List.of()); }
        @Override protected void sleepBeforePoll() { /* no-op */ }
    }

    TestableSubmissionController controller;
    TestcaseDao testcaseDao;
    ProgressDao progressDao;
    PuzzleDao puzzleDao;
    UserTrophyDao userTrophyDao;

    @BeforeEach
    void setup() throws Exception {
        controller = new TestableSubmissionController();
        controller.init();
        testcaseDao = mock(TestcaseDao.class);
        progressDao = mock(ProgressDao.class);
        puzzleDao = mock(PuzzleDao.class);
        userTrophyDao = mock(UserTrophyDao.class);
        inject(controller, "testcaseDao", testcaseDao);
        inject(controller, "progressDao", progressDao);
        inject(controller, "puzzleDao", puzzleDao);
        inject(controller, "userTrophyDao", userTrophyDao);
        // clear static rate limit map and ensure template available for lang 1 (judge0 71)
        @SuppressWarnings("unchecked")
        ConcurrentHashMap<Integer, Long> map = (ConcurrentHashMap<Integer, Long>) getStaticField(SubmissionController.class, "LAST_SUBMIT");
        map.clear();
        @SuppressWarnings("unchecked")
        Map<Integer, String> templates = (Map<Integer, String>) getStaticField(SubmissionController.class, "TEMPLATES");
        templates.put(71, "{FUNCT}");
    }

    private User sessionUser(int id) {
        User u = new User();
        u.setUserId(id);
        return u;
    }

    @Test
    @DisplayName("Auth boundary: unauthenticated submit returns 401")
    void submit_unauthenticated() throws Exception {
        var req = mockRequest("/api/v1/submit", "POST");
        setJsonBody(req, Map.of("puz_id", 1, "lang_id", 1, "user_code", "print(1)", "function_name", "f"));
        var res = mockResponse();
        controller.doPost(req, res.resp);
        assertEquals(401, res.getStatus());
    }

    @ParameterizedTest
    @CsvSource({
            "100001,400",   // over limit
            "100500,400"
    })
    @DisplayName("Boundary: source code length over 100KB returns 400")
    void submit_codeTooLarge(int length, int expectedStatus) throws Exception {
        String code = "a".repeat(length);
        var req = mockRequest("/api/v1/submit", "POST");
        req.getSession().setAttribute("user", sessionUser(10));
        setJsonBody(req, Map.of("puz_id", 1, "lang_id", 1, "user_code", code, "function_name", "f"));
        var res = mockResponse();
        controller.doPost(req, res.resp);
        assertEquals(expectedStatus, res.getStatus());
        assertTrue(res.getBody().contains("Source code too large"));
    }

    @Test
    @DisplayName("Boundary: no testcases returns 404")
    void submit_noTestcases() throws Exception {
        when(testcaseDao.getTestcasesByPuzzleId(1)).thenReturn(List.of());
        var req = mockRequest("/api/v1/submit", "POST");
        req.getSession().setAttribute("user", sessionUser(11));
        setJsonBody(req, Map.of("puz_id", 1, "lang_id", 1, "user_code", "print(1)", "function_name", "f"));
        var res = mockResponse();
        controller.doPost(req, res.resp);
        assertEquals(404, res.getStatus());
        assertTrue(res.getBody().contains("No test cases found"));
    }

    @Test
    @DisplayName("Error/exception case: Judge0 submission failure returns 500")
    void submit_judge0Failure_returns500() throws Exception {
        entity.Testcase tc = new entity.Testcase();
        tc.setTcInput("1");
        tc.setTcOutput("1");
        when(testcaseDao.getTestcasesByPuzzleId(1)).thenReturn(List.of(tc));
        controller.submitException = new RuntimeException("judge0 down");

        var req = mockRequest("/api/v1/submit", "POST");
        req.getSession().setAttribute("user", sessionUser(12));
        setJsonBody(req, Map.of("puz_id", 1, "lang_id", 1, "user_code", "print(1)", "function_name", "f"));
        var res = mockResponse();

        controller.doPost(req, res.resp);

        assertEquals(500, res.getStatus());
        assertTrue(res.getBody().contains("Judge0 submission failed"));
    }

    @Test
    @DisplayName("Exception case: malformed body causes parsing exception (assertThrows)")
    void submit_malformedBody_assertThrows() throws Exception {
        var req = mockRequest("/api/v1/submit", "POST");
        req.getSession().setAttribute("user", sessionUser(13));
        setRawBody(req, "{not-json");
        var res = mockResponse();
        assertThrows(Exception.class, () -> controller.doPost(req, res.resp));
    }
}