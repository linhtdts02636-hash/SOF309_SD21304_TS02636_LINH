# AI Log: Test Plan & Test Case Design (RAG)

## 1. Context & Objective
- Objective: Design and fill in `docs/TEST_PLAN.md` and `docs/TEST_CASES.md` for the DevClimb (legacy) project based on repository documentation and user-provided inputs.
- Current stage: Gather requirements for the Test Plan, draft the Test Plan first, and present it for review before proceeding to Test Cases.

## 2. Prompts Sent to AI

### Prompt 1

#### AI Questions (for context)
**1) Project/scope information**
1. **Project name** and **student information** (full name, student ID, class/code) to include in the Test Plan/Test Cases?
2. What is your main testing/submission objective? (e.g., follow Y1–Y6 of SOF309, or only need Test Plan/Test Cases for a smaller scope first)

**2) System scope & specifications**
3. Should the Test Plan/Test Cases follow **the current DevClimb project in this repo** or **another personal web app/simplified version** you will integrate into `src/main/`? (if different, provide stack, local URL, main features)
4. If following DevClimb: do you want to **update `docs/SPECIFICATIONS.md`** to match DevClimb before/in parallel with the Test Plan, or keep the current spec and only create Test Plan/Test Cases based on your chosen scope?
5. Which modules/features are **in-scope** (priority) for testing? (e.g. login/register/OAuth, browse puzzles, solve/submit code, contests, teams, profile, admin dashboard/CRUD management, announcements, maintenance/warnings/appeals, etc.)
6. What specific **CRUD** functionality do you want in the Test Plan/Test Cases (which entity/object, for which role: user/admin, and on UI or API or both)?

**3) Environment, accounts & data**
7. **Test environment** to use: local (`localhost`/ports, how backend+frontend are run), staging/online, or both? (confirm your actual setup)
8. Do you have **test accounts** for roles (guest/user/admin, or OAuth test accounts) and sample data (puzzles/contests/teams)? If available, I can use labels/anonymized references in docs (no real passwords); if not, what test data assumptions should be used?
9. Are external dependencies (Firebase, Judge0, Cloudflare R2, Aiven DB, internet) stable in your test environment? Should these be treated as risks/assumptions in the Test Plan?

**4) Test types, tools & criteria**
10. Which test levels/tools should the Test Plan cover per the course flow? (JUnit 5 controller unit tests, Selenium UI + POM/TestNG, CI GitHub Actions, manual test cases, etc.) How detailed should each part be?
11. **Browser/OS** and execution mode (headed/headless, CI Ubuntu) to include in scope?
12. What **entry/exit criteria, suspension/resumption, risks, deliverables, schedule/timeline (weeks 1–6 or condensed)** should be documented? Any mandatory rubric/teacher requirements beyond repo documents?

#### Student Answers (recorded)
> 1. skip this question lol, no personal info. Albeit proj name is Devclimb (legacy)
> 2. Priority: Auth, puzzle API, admin CRUDs
> 3. both
> 4. mhmm... Admin@Account (name and email) 123456 (password)
> 5. Yes it is a concern.
> 6. Sure.
> 7. Window 11
> 8. >= 95% tc pass with no severe defects, do it in 4 weeks.

### Prompt 2

#### AI Questions (for context)
1. **Admin CRUD target(s):** Which admin-managed entity/entities should be covered (e.g. puzzles, contests, users, teams, announcements, trophies, warnings) and which operations (Create/Read/Update/Delete) for each?
2. **Puzzle API target(s):** Which endpoint(s)/actions should be tested (e.g. list, get by id/slug, submit/check behavior exposed via API)?
3. **Auth scope:** Which auth flows/pages/endpoints to include (login only, register, etc.)?
4. **Specific API paths/pages (if known):** Provide any known paths/base routes or key UI pages; otherwise I can infer from the codebase and document assumptions in the test cases.

#### Student Answers (recorded)
> 1. users: puzzles, teams, users, warnings, appeals, all full CRUD operations
> 2. mainly just the submission endpoint. Others would be nice too. Another important API to test is the auth.
> 3. all of them

## 3. AI Raw Output
- Created the 6 AI log files in `docs/ai-logs/` as requested.
- Collected Test Plan inputs from the user (with AI questions included for context).
- Drafted `docs/TEST_PLAN.md` based on the provided answers and project documentation, then revised it to Vietnamese (UTF-8) as requested.
- Collected Test Case scope inputs from the user (with AI questions included for context) and inferred API endpoints/UI pages from repository documentation and source code to draft `docs/TEST_CASES.md`.

## 4. Student Edits & Rationale
- Edits made: Removed non-relevant/dnr-marked prompt content from the log, kept recorded answers as chronological lists without extension, and added AI questions for context to support instructor review.
- Rationale: Keep the log focused, traceable, and easy to understand in relation to the student's answers.