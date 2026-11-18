# AI Log: JUnit Controller Unit Tests (Week 2 / Y3)

## 1. Context & Objective
- Objective: Plan and implement Week 2 tasks for controller unit tests (JUnit 5), including `@ParameterizedTest` + `@CsvSource` for boundary/form validation cases and `assertThrows()` (or equivalent exception/error handling verification as specified) for business-rule/error scenarios.
- Scope notes (to be refined by implementation): Controller-level tests in the backend test source, run via Maven from `backend/`, aiming for `mvn test` pass as required.

## 2. Prompts Sent to AI

### Prompt 1

#### AI Questions (for context)
**1) Scope and target controllers**
1. Which specific controllers in this project should be unit tested for Week 2? (Examples in `backend/src/main/java/controller/`: `AuthController`, `AdminUserController`, `AdminPuzzleController`, `AdminWarningController`, `AdminAppealController`, `AdminTeamController`, `SubmissionController`, `PuzzleController`, etc.)
2. How many controllers/test classes are expected for “Xong Y3” in your assignment (minimum count or a specific list)?
3. Should tests focus only on request/validation/business-logic paths inside controllers (with mocked dependencies/servlet APIs), or include integration-style behavior that touches DB/services?

**2) “Form boundary” tests (`@ParameterizedTest` + `@CsvSource`)**
4. This backend is largely servlet/API-based (JSON/query params) rather than a traditional HTML form-binding controller. What do you mean by **“Form boundary”** here?
   - Validation/boundary cases for login/register inputs?
   - Admin create/update payload fields (e.g. puzzle/user/warning/appeal/team fields)?
   - Query/path/body parameter boundaries?
5. Which exact fields and boundary rules should be tested with `@CsvSource` (e.g. username/email/password length, empty/null, score ranges, date ranges, pagination/ID values), and for which endpoints/methods?
6. What are the expected outcomes for invalid boundary inputs in this codebase (HTTP status/error message, thrown exception, or specific return/response behavior)?

**3) Exception testing (`assertThrows()`)**
7. Which **business-rule exceptions** must be tested with `assertThrows()` (specific exception classes and scenarios)?
8. If the current controllers return error responses instead of throwing exceptions, do you want me to:
   - test existing thrown exceptions only (if any),
   - refactor/add logic to throw specific business exceptions for testability, or
   - treat “exception/business error” more broadly (please specify)?

**4) Project/test structure and execution**
9. What is the correct test location/module for this repo: `backend/src/test/java/.../controllers/` (recommended given current backend Maven layout) or another path?
10. Which package/name should the test classes use (e.g. matching controller package, or `com.poly.sof309.controllers` as in existing sample artifacts)?
11. For `mvn test` to reach **100% Pass**, from which directory should it be run (`backend/` or repo root), and is it acceptable to:
   - mock Firebase/DB/Judge0/external dependencies,
   - exclude/adjust existing unrelated tests if they are environment-dependent,
   - or must all existing tests in the project also pass unchanged?

**5) Logging/documentation**
12. You wrote “File `docs/ai-logs/01_test_design_ai.md`” in the Week 2 bullets, but the README maps JUnit work to `02_junit_script_ai.md`. Should Week 2 be logged in **`docs/ai-logs/02_junit_script_ai.md`**?
13. When I log your answers (after you switch out of Plan mode), do you want me to record them as a numbered list only (chronological, no extensions, excluding `dnr`) as we did for Week 1?

#### Student Answers (recorded)
> 1. no integration needed, the rest of what you listed is fine.
> 2. boundary as in boundary value analysis for forms.
> 3. all you listed should be tested.
> 4. itd be a HTTP status along side a message on frontend.
> 5. treat error codes as exception honestly. Like 500 would count as an "exception"
> 6. its correct.
> 7. dont listen to the filepath of the instructor README, duh.
> 8. backend. If you need real objects to work with, mocking it with mockito would be fine.
> 9. yeah sure

## 3. AI Raw Output
- Updated Week 1 AI log to include AI questions for context alongside recorded student answers.
- Recorded Week 2 Prompt 1 (AI questions + student answers, excluding dnr-marked items, chronologically numbered).
- Planned and implemented Week 2 backend controller unit tests (JUnit 5) in `backend/src/test/java/com/poly/sof309/controllers/`:
  - Added `ControllerTestSupport.java` (request/response/session mocks, JSON body helpers, reflection-based dependency injection).
  - Added/updated test classes: `AuthControllerTest`, `PuzzleControllerTest`, `SubmissionControllerTest`, `AdminPuzzleControllerTest`, `AdminUserControllerTest`, `AdminWarningControllerTest`, `AdminAppealControllerTest`, `AdminTeamControllerTest` (kept `SampleControllerTest`).
  - Used `@ParameterizedTest` + `@CsvSource` for boundary/value analysis cases (e.g. missing/blank tokens, invalid/missing IDs, pagination boundaries, score boundaries, username boundary samples, invalid status/date formats, oversized submission code).
  - Used `assertThrows(...)` for exception/error propagation cases (e.g. token verification/runtime exceptions, DAO/runtime failures, malformed request body parsing exception) and covered HTTP error-status cases (including 5xx/4xx scenarios) as specified.
  - Added Mockito test dependencies in `backend/pom.xml` (`mockito-core`, `mockito-junit-jupiter`).
  - Performed minimal controller refactors for unit-testability/mocking: made controller dependencies package-accessible for injection, exposed/wrapped selected static/external calls (`AuthController` Firebase verification/init hook, `SubmissionController` Judge0/sleep hooks), and made servlet handler methods publicly invokable from the test package where needed.
  - Fixed implementation issues found during testing to align behavior and validation with tested boundaries (e.g. blank idToken handling in auth, stricter `yyyy-MM-dd` date parsing/validation in admin warning create/update).
- Executed Maven tests from `backend/`: `mvn -q test` completed successfully (all tests passed, 1 skipped).

## 4. Student Edits & Rationale
- Edits made: Student provided scope/constraints and answers (recorded above, excluding dnr-marked items), including use of Mockito for backend unit tests, boundary value analysis focus, treatment of error codes (e.g. 500) as exception/error cases, and execution in `backend`.
- Rationale: Keep tests controller-focused (no integration), satisfy Week 2 requirements (`@ParameterizedTest`/`@CsvSource`, `assertThrows`, `mvn test` pass), and ensure boundary/error scenarios are verifiable with mocked dependencies and minimal production-code refactoring.