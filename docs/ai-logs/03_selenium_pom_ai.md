# Nhật ký AI: Sinh Page Object Model (Selenium)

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
