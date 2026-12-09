# Nhật ký AI: Phân tích & sửa lỗi từ stack trace/log

## 1. Ngữ cảnh & Mục tiêu

- Week 4 TestNG UI suite. A clean run failed
  `AdminPuzzleCrudTest.deletePuzzle` with
  `Puzzle should exist before deletion expected [true] but found [false]`.
- Goal: find the race in the admin manage-puzzles flow, fix the test, and keep
  the JUnit 5 controller suite and TestNG UI suite green.
- The primary Week 4 AI log is `03_selenium_pom_ai.md`; this file records the
  debugging cross-reference.

## 2. Câu lệnh đã gửi cho AI (Prompt)

> Stack trace from `mvn -q clean test`:
> `tests.AdminPuzzleCrudTest.deletePuzzle:52 Puzzle should exist before deletion
> expected [true] but found [false]`.
> `createPuzzle` passed. Analyze why the manage-puzzles table does not contain
> the created title during `deletePuzzle`, and propose a Selenium fix that does
> not use `Thread.sleep`.

## 3. Kết quả do AI sinh ra (Raw Output)

- Test result: `Tests run: 10, Failures: 1, Errors: 0, Skipped: 0`.
- Assertion location: `AdminPuzzleCrudTest.java:52`.
- Screenshot saved by `TestListener`:
  `backend/screenshots/AdminPuzzleCrudTest_deletePuzzle_<timestamp>.png`.
- Observation: `createPuzzle` succeeded, but `deletePuzzle` searched the manage
  table and did not find the title.

## 4. Chỉnh sửa của Sinh viên & Lý do sửa

- **Root cause:** the manage-puzzles popup starts an asynchronous first fetch in
  `dashboard.js` (`loadManagePuzzles(1)`). The test typed the search term before
  that fetch finished, so the initial response overwrote the filtered table.
- **Fix:** `AdminPuzzlePage.openManagePuzzles()` now waits for
  `#manage-puzzles-table`, waits for the spinner
  `#spinner-pt-list-manage-puzzles-table` to disappear, and waits for either
  `.pt-row` or `.pt-empty` to render before `searchPuzzle()` types.
- **Evidence:** `mvn -q clean test` passed from a clean `target/`:
  JUnit 5 controllers 75 tests and TestNG UI suite 10 tests, 0 failures.
- The failure screenshot remains in `backend/screenshots/` as local evidence and
  is ignored by git.

## 5. Week 5 local CI verification

- Prompt: local pre-CI verification was requested before pushing Week 5.
- **Local smoke flake:** the first rerun skipped `AdminPuzzleCrudTest` because
  `BaseTest.httpOk` used a 2-second timeout and the backend was briefly slow
  after login. Fix: 5-second connect/read timeouts with three attempts.
- **Final local evidence:** TestNG smoke `total=2, passed=2, failed=0,
  skipped=0`; 9 controller test classes ran with 0 failures.
