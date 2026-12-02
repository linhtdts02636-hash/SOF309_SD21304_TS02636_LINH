# Nhật ký AI: Selenium POM & TestNG Framework

## 1. Ngữ cảnh & Mục tiêu

- Week 3 deliverable: a basic Selenium Page Object Model with JUnit 5 UI tests.
- Scope kept strictly to Week 3: no TestNG, no `@DataProvider`, no listeners, no failure-screenshot framework, no production-code changes.
- Target flows chosen for the POM:
  - Login (guest).
  - Register (guest).
  - Team creation (normal-user create flow).
  - Admin puzzle create + delete.
- Environment: live frontend at `http://localhost:5500`, backend at
  `http://localhost:8080/devclimb-backend/api/v1`, Chrome 158, Java 21, Maven 3.9.16.
- Data policy: reuse one admin account; create ordinary users on demand through the
  registration page so normal-user flows have their own accounts.
- Constraint: explicit waits only; no `Thread.sleep` in the committed tests.

## 2. Câu lệnh đã gửi cho AI (Prompt)

> Build the Week 3 Selenium POM for DevClimb only. Use JUnit 5 and explicit waits,
> do not add TestNG or touch production code. Cover login, register, normal-user
> team creation and admin puzzle create/delete. Reuse the admin account, create
> ordinary users through the UI, keep the test tree clean under `src/test`, and
> add concise English comments where the code is not self-explanatory. The admin
> password must not be written into logs or committed files.

## 3. Kết quả do AI sinh ra (Raw Output)

- Support layer: `TestConfig`, `DriverFactory`, `BaseUiTest`, `AccountFactory`.
- Page objects: `LoginPage`, `RegisterPage`, `TeamCreatePage`, `AdminPuzzlePage`.
- Tests: `LoginTest`, `RegisterTest`, `CrudTest`, `AdminPuzzleCrudTest`.
- Test tree was flattened to `src/test/java/{pages,tests,support}` (the original
  AI draft used the deeper `com/poly/sof309/ui/...` package).
- The raw draft assumed some values before verification: Vietnamese difficulty
  values, a `Java` language option, and immediate reads of error text.

## 4. Chỉnh sửa của Sinh viên & Lý do sửa

- **Flattened the package tree.** The draft nested everything under
  `com/poly/sof309/ui/...`; it was moved to `src/test/java/{pages,tests,support}`
  so the new test code stays clean at `src/test`.
- **Verified locators against the real DOM.** All ids/classes were checked in
  `login.html`, `register.html`, `team-create/index.html`, `dashboard.js`,
  `puzzle-table.js` and `popup.js` before use.
- **Fixed error-text race.** The pages show the error element before writing its
  text; waits now require non-blank text instead of visibility only.
- **Fixed click interception.** The site uses `scroll-behavior: smooth`, which made
  Selenium click before scrolling finished. Smooth scrolling is disabled in the
  test browser and long-page buttons are scrolled into view first.
- **Fixed dashboard readiness.** The dashboard hides `<body>` during its admin
  check and attaches button handlers only after loading data. The page object now
  waits for the body to be shown and the maintenance label to be populated.
- **Verified admin role.** `linhtdts02636@gmail.com` has `user_isadmin = true` in
  the database, so the admin flow can run against the real backend.
- **Corrected form values.** Difficulty uses `Easy/Medium/Hard`, and the available
  languages are `Python`, `Javascript`, `PHP`; the test uses `Easy` and `Python`.
- **Credential handling.** The admin email is recorded, the password is redacted
  and read from the gitignored `backend/src/test/resources/ui-test-credentials.properties`.

## 5. Minh chứng

- `mvn -q test` passes with the Week 2 controller tests and all four UI test
  classes.
- UI classes: `LoginTest`, `RegisterTest`, `CrudTest`, `AdminPuzzleCrudTest`.
- Chrome prints CDP version warnings (`Unable to find CDP implementation matching
  158`); these are warnings only and do not fail the tests.

## 6. Week 4 — TestNG upgrade

### 6.1 Context and objective

- Week 4 upgrades the Week 3 Selenium POM into a TestNG framework: groups,
  `dependsOnMethods`, `@DataProvider`, an `ITestListener` that saves failure
  screenshots, and a complete `testng.xml`.
- JUnit 5 stays in place for the controller unit tests; TestNG is used only for
  the UI suite.
- AI log choice: this file (`03_selenium_pom_ai.md`) because Week 4 is the
  continuation of the Selenium/UI framework line. `04_debug_logs_ai.md` is for
  stack-trace debugging (Week 5/Y6), `05` for CI/CD, and `06` for review. The
  Week 4 acceptance criteria also name `03`.

### 6.2 Prompt sent to AI

> Upgrade the Week 3 Selenium POM to TestNG only. Keep the JUnit 5 controller
> tests. Add smoke/regression groups, `dependsOnMethods` for the create-to-delete
> flow, a login `@DataProvider`, an `ITestListener` that saves a screenshot on
> failure, and a complete `testng.xml`. Do not change production code.

### 6.3 Raw AI output

- `pom.xml`: TestNG `7.10.2`, Surefire `3.2.5` with both
  `surefire-junit-platform` and `surefire-testng`, and `suiteXmlFiles` pointing
  to `testng.xml`.
- Support layer: `DriverManager` (ThreadLocal driver), `BaseTest`
  (`@BeforeMethod`/`@AfterMethod`, reachability skip, wait helpers), and
  `TestListener` (`onTestFailure` writes to `screenshots/`).
- `testng.xml`: sequential suite with a `Smoke` test then a `Regression` test,
  both using the listener.
- Converted UI tests:
  - `LoginTest`: `validLogins` (smoke) and `invalidLogins` (regression)
    data providers.
  - `RegisterTest` and `CrudTest`: TestNG assertions and groups.
  - `AdminPuzzleCrudTest`: dashboard smoke, split create/delete, delete depends
    on create.
- Removed the JUnit `BaseUiTest`; page objects were reused unchanged.

### 6.4 Student edits and reasons

- **Dual-provider Surefire instead of a separate module/profile.** This keeps
  `mvn test` as the single command and preserves the Week 2 JUnit 5 controller
  suite without adding another source root.
- **Two login data providers instead of one mixed group.** Valid login is
  `smoke`; wrong-password and nonexistent-email rows are `regression`, which
  keeps the group labels meaningful.
- **Split admin create/delete.** `deletePuzzle` uses
  `dependsOnMethods = "createPuzzle"` and a shared title field; a failed create
  skips the delete.
- **Listener safety.** The listener checks for a null driver, creates the
  screenshot directory with NIO, and does not add a Commons IO dependency.
- **Removed the TestNG warning.** `parallel="false"` was changed to
  `parallel="none"` after TestNG reported the old value as invalid.
- **Data verification.** The nonexistent-email row still produces
  `Wrong email or password`; no locked test account exists in the environment.
- **Manage-table race fixed.** A clean run exposed `deletePuzzle` failing with
  `Puzzle should exist before deletion`. The manage-puzzles popup starts an
  asynchronous first fetch; typing the search term before that fetch finished
  let the initial response overwrite the filtered table. `openManagePuzzles()`
  now waits for the first render (spinner gone, rows or empty state present)
  before `searchPuzzle()` types. The clean suite then passed.
- No production code was changed.

### 6.5 Evidence

- `mvn test` from `backend/` runs the JUnit 5 controller tests and the TestNG UI
  suite sequentially:
  - JUnit: 75 tests, 0 failures.
  - TestNG: 10 tests, 0 failures (2 smoke, 8 regression).
- `mvn -q clean test` also passed from a clean `target/`, confirming the
  manage-table readiness fix.
- A forced failure in `RegisterTest.passwordMismatchShowsClientSideError`
  produced
  `backend/screenshots/RegisterTest_passwordMismatchShowsClientSideError_<timestamp>.png`;
  the assertion was then reverted and the full suite re-ran green.
- Chrome's CDP version warnings remain benign.

---

## 7. Week 3 session record (2026-12-02)

### Week 3 — Selenium POM session log

- Date: 2026-12-02
- Branch: `feature/local-setup`
- Week: 3 (basic Selenium POM + JUnit 5)
- Recording starts at the message where the admin credentials were provided.

#### Decisions

- Week 3 only: no TestNG, no data providers, no listeners, no failure-screenshot
  framework, no production-code changes.
- Page objects target login, register, normal-user team creation, and admin puzzle
  create/delete.
- One admin account is reused. Ordinary users are created on demand through the
  registration page.
- Explicit waits only; committed tests do not use `Thread.sleep`.
- Test tree for the new code is flat: `src/test/java/{pages,tests,support}`.
- Admin email is recorded. Admin password is redacted and stored only in the
  gitignored `backend/src/test/resources/ui-test-credentials.properties`.
- Available languages confirmed by the user: Python, Javascript, PHP.

#### Conversation record

##### Admin credentials and environment

- User supplied the admin account: `linhtdts02636@gmail.com` / (password redacted).
- Firebase sign-in was validated successfully.
- Environment checks: frontend `http://localhost:5500` returned 200; backend
  `http://localhost:8080/devclimb-backend/api/v1` returned 26 puzzles with
  maintenance off; Chrome installed; Java 21; Maven 3.9.16.
- `Admin@Account/123456` was tested and rejected with
  `INVALID_LOGIN_CREDENTIALS`.

##### Scope and test-data policy

- User: do Week 3 work only.
- User: use a single account for testing; create ordinary user accounts through
  Selenium for normal-user features.
- User dismissed the earlier risk concerns.
- User asked for exact changes rather than a file list, then asked for a
  higher-level summary per file instead of full code.

##### Structure and comment preferences

- User: remove the deep `src/test` folder nest and keep it clean at `src/test`.
- User: add clear, concise English comments in modified/added files where the code
  is not self-explanatory.
- User: languages available are Python, Javascript and PHP.

#### Implementation

- Added support classes: `TestConfig`, `DriverFactory`, `BaseUiTest`,
  `AccountFactory`.
- Added page objects: `LoginPage`, `RegisterPage`, `TeamCreatePage`,
  `AdminPuzzlePage`.
- Added tests: `LoginTest`, `RegisterTest`, `CrudTest`, `AdminPuzzleCrudTest`.
- Removed the old disabled UI stubs under `com/poly/sof309/ui/`.
- Added the local credentials file and its `.gitignore` entry.

#### Verification and fixes

- Confirmed `linhtdts02636@gmail.com` has `user_isadmin = true` in the database.
- Fixed the error-message race: waits now require non-blank text.
- Fixed click interception caused by CSS smooth scrolling; the test browser
  disables smooth scrolling and long-page buttons are scrolled into view.
- Fixed dashboard readiness: wait for the body to be shown and for the
  maintenance label to be populated before clicking admin actions.
- Corrected form values: difficulty `Easy`, language `Python`.
- `mvn -q test` passes; Chrome's CDP version warnings are non-fatal.

#### Debugging detail: register and admin flows

##### Register flow

- First failure: `ElementClickInterceptedException` on the register submit button.
  The button was at `y=717` while the visible viewport was only `637px` tall.
  Cause: `reset.css` sets `html { scroll-behavior: smooth; }`, so Selenium scrolled
  and clicked before the smooth scroll finished. Fix: launch Chrome with
  `--disable-smooth-scrolling`.
- Second failure: `newUserCanRegister` timed out while still on
  `register.html`. A temporary `DebugProbeTest` opened the page, waited, filled the
  form, submitted, and printed the URL and `#registerError`. The probe reached
  `/user/home`, proving the flow worked when given time. The test was clicking
  before `core.js` finished injecting Firebase and `authService.js`, so the click
  handler did not have `register()` available yet.
- Fix: added `BaseUiTest.awaitDeps()`, which waits until `window.getMe` and
  `window.apiGet` are functions before interacting with a page.
- The temporary probe test was deleted after diagnosis.

##### Admin flow

- First failure: `waitForDashboard()` returned immediately because it only checked
  that `#btn-add-puzzle` existed in the DOM. The dashboard hides `<body>` while
  `checkAdminAuth()` runs, so `openAddPuzzle()` then timed out waiting for a
  clickable button.
- A temporary `DebugAdminTest` logged in, opened the dashboard, and printed body
  display, the maintenance label, the stats, and whether a JS click opened the
  popup over several seconds. It showed `body=none` at ~1.2s, body restored at
  ~2.2s, the label `MAINTENANCE: OFF` at ~3.3s, stats later, and a JS click did
  open the add-puzzle popup.
- A temporary `DebugDbTest` ran a read-only query and confirmed
  `linhtdts02636@gmail.com` has `user_isadmin = true`, ruling out a role problem.
- Fixes:
  - Wait for the body to be shown and for the maintenance label to be populated
    before using the dashboard.
  - Compare the maintenance label case-insensitively because CSS renders it in
    uppercase.
  - Scroll `#btn-add-puzzle` into view so the scroll-reveal card becomes visible.
  - Corrected form values to `Easy` and `Python` after verifying the options.
- Both temporary probe tests were deleted after diagnosis.

#### User responses

Recording rule: every user message in this session is kept here. Messages from
before the recording start are summarized because their verbatim text was not
captured. The admin password is always redacted.

##### Pre-recording messages (summarized, not verbatim)

- Provided the admin account `linhtdts02636@gmail.com` / (password redacted) and
  asked for recording to start from that point.
- Said to do Week 3 work only.
- Said to use one account for testing and create ordinary user accounts through
  Selenium for normal-user features.
- Dismissed the earlier risk concerns.
- Asked for exact changes rather than a bare file list.
- Asked to speak English and defined `dnr` (do not record that answer) and
  `dnrp` (do not record the entire prompt).

##### Recorded messages (verbatim)

1. > What did we do so far?
2. > not all the code. Just higher level summary for each file. Dont just give me
   > a list of files youre gonna change, and dont just dump all their code!
3. > sure, 2 things: remove the src/test/ deep folder nest, keep it clean at
   > src/test, Comment in english the files youre going to modify/add, with
   > clear, concise comments where it is not clear what the code does.
4. > Continue if you have next steps, or stop and ask for clarification if you
   > are unsure how to proceed.
5. > languages availables are Python, Javascript and PHP.
6. > Interesting back and forth on the register and admintest. What happened, and
   > how did you solve it with the probeTest? one thing, you also need to keep a
   > complete record of my responses into the doc.

#### Artifacts

- `backend/src/test/java/{pages,tests,support}`
- `backend/src/test/resources/ui-test-credentials.properties` (gitignored)
- `docs/ai-logs/03_selenium_pom_ai.md`
- `docs/TEST_CASES.md` (six UI cases marked `Pass (Automated)`)

## 8. Week 4 session record (2026-12-02)

### Week 4 — TestNG upgrade session log

- Date: 2026-12-02
- Branch: `feature/local-setup`
- Week: 4 (TestNG advanced: groups, data-driven login, failure screenshots)
- Recording resumed at the user's “brief me on the objective of week 4” prompt.
  Messages before that prompt remain unrecorded.
- Week 3 used JUnit 5 for the UI tests; Week 4 migrates only the UI suite to
  TestNG. The controller unit tests stay on JUnit 5.

#### Decisions

- Use `docs/ai-logs/03_selenium_pom_ai.md` for Week 4. The file numbering is by
  topic, not chronology: `03` is the Selenium/UI framework line, while `04` is
  reserved for stack-trace debugging, `05` for CI/CD, and `06` for review.
- Keep JUnit 5 controller tests and add TestNG only for UI tests.
- Run both in one Maven build with Surefire 3.2.5 using both
  `surefire-junit-platform` and `surefire-testng`.
- Put `testng.xml` at `backend/testng.xml`.
- Store failure screenshots in `backend/screenshots/`; ignore generated PNGs.
- Split admin puzzle create and delete; delete uses
  `dependsOnMethods = "createPuzzle"`.
- Use two login data providers: valid login (`smoke`) and invalid logins
  (`regression`).
- No production-code changes. No commit made yet.

#### Conversation record (verbatim from recording start)

1. > yeah lets continue with week 4. brief me on the objective of week 4?
2. > interesting. what was week 3's objective? did they not mention testNG? if
   > not, why did we use Junit + selenium?
3. > Right. But what did the doc expect from week 3? did they genuinely only
   > expect selenium pure? how would you even test with just selenium and no
   > assertions?
4. > sure..? also btw record since the prompt i told you to brief me.
   > I suppose we can let it slide then. Albeit, we're gonna have to update w3's
   > Junit e2e testing files in the /test to testNG. lets scope out for week 4
   > first.
5. > now that i notice it, this doesnt make much sense.
   > * `01_test_design_ai.md`: Dùng AI + RAG sinh Test Plan & Test Case.
   > * `02_junit_script_ai.md`: Dùng AI hỗ trợ viết Unit Test cho Controller.
   > * `03_selenium_pom_ai.md`: Dùng Cursor AI / GenAI sinh Page Object Model.
   > * `04_debug_logs_ai.md`: Nhật ký đưa stack trace lỗi cho AI phân tích và sửa.
   > * `05_github_actions_ai.md`: Dùng AI viết workflow CI/CD.
   > * `06_code_review_ai.md`: AI review và đề xuất tối ưu mã nguồn test.
   >
   > its not exactly chronologically. What do you say would be the appropriate
   > file to write on for this w4?
   >
   > anyway, now give me a precise plan.
6. > go on

#### Assistant summary

- Week 3 objective was the basic Selenium POM: page classes, locators separated
  from test classes, explicit `WebDriverWait`, and a local Chrome run. The guide
  did not name a runner for Week 3; JUnit 5 was already present from Week 2, so
  it was reused. Week 4 is the explicit TestNG upgrade.
- The Week 3 guide does expect assertions (`assert URL`, `assert success
  message`), so it is not literally “pure Selenium”; it simply leaves the runner
  unspecified.
- Week 4 plan: TestNG dependency, dual-provider Surefire, `testng.xml`,
  `DriverManager`, `BaseTest`, `TestListener`, converted UI tests, groups,
  data provider, create/delete dependency, screenshots, and verification.
- AI log recommendation: use `03_selenium_pom_ai.md`; do not use `04` as the
  primary Week 4 log.

#### Implementation

- `backend/pom.xml`: added TestNG `7.10.2`; configured Surefire `3.2.5` with
  `surefire-junit-platform`, `surefire-testng`, and `suiteXmlFiles`.
- `backend/testng.xml`: sequential suite with `Smoke` then `Regression`, group
  filters, and `support.TestListener`.
- Added `support/DriverManager`, `support/BaseTest`, and
  `support/TestListener`; removed `support/BaseUiTest`.
- Converted `tests/LoginTest`, `tests/RegisterTest`, `tests/CrudTest`, and
  `tests/AdminPuzzleCrudTest` to TestNG.
- `AdminPuzzleCrudTest`: dashboard smoke; `createPuzzle` regression;
  `deletePuzzle` regression with `dependsOnMethods = "createPuzzle"`.
- Added `backend/screenshots/.gitkeep` and ignored `backend/screenshots/*.png`.
- Updated `docs/TEST_CASES.md` statuses and added the Week 4 execution note.
- Appended the Week 4 section to `docs/ai-logs/03_selenium_pom_ai.md`.

#### Verification

- `mvn test` from `backend/` with FE/BE running:
  - JUnit 5 controllers: 75 tests, 0 failures.
  - TestNG UI suite: 10 tests, 0 failures (2 smoke, 8 regression).
- `mvn -q test -Dtest="*ControllerTest"` also succeeds, so the Week 2
  controller-test command remains valid alongside the TestNG suite.
- Forced failure check:
  - Temporarily changed the register password-mismatch assertion.
  - `TestListener` saved
    `backend/screenshots/RegisterTest_passwordMismatchShowsClientSideError_1796183275098.png`.
  - Reverted the assertion and re-ran the full suite green.
- Chrome CDP warnings (`Unable to find CDP implementation matching 158`) are
  benign.
- The expected `Judge0 submission failed` ERROR line still comes from the
  passing negative-path controller test.

#### Debugging: manage-puzzles race

- The first `mvn -q clean test` failed
  `AdminPuzzleCrudTest.deletePuzzle` with
  `Puzzle should exist before deletion expected [true] but found [false]`.
- `TestListener` saved
  `backend/screenshots/AdminPuzzleCrudTest_deletePuzzle_1796183742970.png`.
- Root cause: the manage-puzzles popup starts an asynchronous first fetch. The
  test typed the search term before that fetch finished, so the initial response
  overwrote the filtered table.
- Fix: `AdminPuzzlePage.openManagePuzzles()` now waits for the table container,
  the list spinner to disappear, and `.pt-row` or `.pt-empty` to render before
  `searchPuzzle()` types.
- Re-ran `mvn -q clean test` green: 75 JUnit 5 controller tests and 10 TestNG UI
  tests, 0 failures.

#### Artifacts

- `backend/pom.xml`
- `backend/testng.xml`
- `backend/src/test/java/support/{DriverManager,BaseTest,TestListener}.java`
- `backend/src/test/java/tests/{LoginTest,RegisterTest,CrudTest,AdminPuzzleCrudTest}.java`
- `backend/screenshots/` (runtime screenshots, gitignored)
- `docs/TEST_CASES.md`
- `docs/ai-logs/03_selenium_pom_ai.md`
- `docs/ai-logs/04_debug_logs_ai.md` (debugging cross-reference)
