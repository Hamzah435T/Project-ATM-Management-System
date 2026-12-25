# ATM Management System — Assessment requirements 6–9

**Project base:** supplied Phase2 project. **Supplement:** Phase3 `SystemAndPerformanceTest.java` and the GUI deposit validation change. **Reference:** public repository `IbraheemAbdullah2005/ATM-Management-System-main` was reviewed for feature/structure comparison; its README describes Java Swing, JDBC/MySQL, account creation, login, edit profile, deposit/withdraw, balance, history and PIN verification. No unverified results or external code are presented as team execution.

**Evidence status:** implementation and test design are included. The build and database tests were not executable in the preparation environment (Maven and Docker are unavailable); therefore all runtime results, measured performance, manual GUI results, AI interaction records beyond the actual project-analysis interaction, team participation and release sign-off remain pending. Do not submit these as completed executions.

## 6. System testing

The `test/ATM/SystemAndPerformanceTest.java` suite defines ten database-backed end-to-end scenarios, one regression confirmation test and one performance workload. Each test recreates a deterministic starting state in the isolated `atm_test` schema and prints starting/final stored-state snapshots. The suite uses synthetic `example.test` users only.

| ID | Scenario | Expected stored-state/result | Mode | Status in this package |
|---|---|---|---|---|
| SYS-01 | Load existing synthetic accounts | Reload balances 500, 100, 0 | Automated DB integration | Implemented; not executed |
| SYS-02 | Correct, wrong and unknown login | Only correct ID/PIN succeeds; no data mutation | Automated DB integration | Implemented; not executed |
| SYS-03 | Deposit 40 | Reloaded balance 540; ledger row +40 | Automated DB integration | Implemented; not executed |
| SYS-04 | Withdraw 75 | Reloaded balance 425; ledger row -75 | Automated DB integration | Implemented; not executed |
| SYS-05 | Read two accounts' histories | Each history contains only its own rows | Automated DB integration | Implemented; not executed |
| SYS-06 | Change PIN | Old PIN rejected; new PIN accepted | Automated DB integration | Implemented; not executed |
| SYS-07 | Cross-user isolation | Other balances/history unchanged | Automated DB integration | Implemented; not executed |
| SYS-08 | Unknown account/orphan transaction | Login rejected; FK prevents orphan row | Automated DB integration | Implemented; not executed |
| SYS-09 | Deposit/withdraw/deposit sequence | Balance equals ledger sum (650) | Automated DB integration | Implemented; not executed |
| SYS-10 | Over-balance withdrawal | Exception; balance/history unchanged | Automated DB integration | Implemented; not executed |
| PERF-01 | 100 sequential transactions + history read | Final balance 750; 101 rows; transaction loop <3000ms; history read <150ms | Automated measurable workload | Implemented; not executed |

**Performance acceptance criterion:** use the dedicated local MySQL 8 `atm_test` database, synthetic account 1000001, 50 deposits of 10.00 and 50 withdrawals of 5.00, sequentially persisted. Acceptance: total loop below 3,000 ms, history query below 150 ms, final balance 750.00, 101 rows. These are target thresholds, not measured outcomes. Capture machine/OS/CPU, Java/MySQL versions and raw Maven output.

**Starting state per test:** users `(1000001,500.00)`, `(1000002,100.00)`, `(1000003,0.00)`; transactions `(1,+500.00,1000001)` and `(2,+100.00,1000002)`. The JUnit setup resets these rows before every test; console output includes starting and final `users`/`transactions` snapshots.

**Manual vs automated:** deterministic authentication, persistence, isolation, ledger and workload assertions are automated for repeatability. Swing screen navigation, dialogs, keyboard focus, cancel/retry, logout/session behavior and visual recovery require a human because JDBC tests do not drive the GUI. Record manual outcomes only after a team member performs them in `evidence/manual-test-record.md`.

## 7. Confirmation and regression

**Baseline:** Phase2 `src/ATM/Operation.java` parsed the amount and entered the Deposit branch without a GUI-level guard for zero, negative or non-finite amounts. The `BankingOperations` business layer already rejects non-positive/non-finite values.

**Controlled change (not labelled an original defect):** ported the Phase3 validation idea into the Phase2 Swing handler and strengthened it to reject non-finite values as well as `<=0` before transaction creation/database writes. User-facing message: `Amount must be a positive finite number`.

**Impact:** positive valid deposits retain the existing workflow; invalid deposits return before persistence. Business-layer validation remains defense-in-depth. Known residual: `Double.parseDouble` can still throw for non-numeric text; this change does not add parse-error recovery.

**Fix confirmation:** run `REG-01` and manual GUI attempts with `0`, `-1`, `NaN`, alphabetic text and a valid positive amount. Verify invalid attempts do not change balance or transaction count, and valid input does. Status: not executed here.

**Ten earlier regression candidates** (pre-existing Phase2 tests; run against both pristine Phase2 and changed code):
1. `BankingOperationsTest.depositIncreasesBalanceAndCreatesPositiveTransaction`
2. `BankingOperationsTest.depositRejectsZeroWithoutChangingBalance`
3. `BankingOperationsTest.depositRejectsNegativeAmountWithoutChangingBalance`
4. `BankingOperationsTest.withdrawReducesBalanceAndCreatesNegativeTransaction`
5. `BankingOperationsTest.withdrawAllowsExactAvailableBalance`
6. `BankingOperationsTest.withdrawRejectsAmountAboveBalanceWithoutChangingBalance`
7. `DatabaseIntegrationTest.createAccountThenRetrieveAllPersistedFields`
8. `DatabaseIntegrationTest.loginAcceptsCorrectPinAndRejectsWrongOrUnknownCredentials`
9. `DatabaseIntegrationTest.updateBalancePersistsAcrossUserReload`
10. `DatabaseIntegrationTest.saveDepositAndReadItBackAsDepositHistoryRow`

Run `mvn test` on pristine Phase2 and then on this tree with identical JDK/MySQL settings. Preserve baseline/after logs, SQL snapshots and `git diff`. No pass rates or timings are claimed until those commands are actually run.

**AI regression priority hypothesis:** prioritize REG-01, SYS-03, SYS-04 and SYS-09 because the change is in the deposit flow and financial consistency matters; next SYS-02, SYS-06, SYS-07 and SYS-08 for access/isolation; PERF-01 is lower direct impact because only the GUI input guard changed. The team must compare this ranking to its own risk analysis and record accepted/modified/rejected decisions; this is not a measured AI accuracy result.

## 8. AI and testing-tool evaluation

**Tools in this preparation:** ChatGPT (GPT-6, session date 2026-12-15) was used to inspect the supplied archives, compare Phase2/Phase3 source, identify the Phase3 deposit guard, and design/author the system-test and evidence structure. Maven/JUnit 5 is the selected automated testing skill/framework; no third-party plugin or external testing integration is claimed as used.

| Interaction | Context/prompt | Output | Human verification/decision | Evidence/status |
|---|---|---|---|---|
| AI-01 | User requested comparison of two ATM repositories and Phase2/Phase3 against requirements 6–9 | Identified Phase3 system-test class and GUI deposit guard; surfaced gaps in regression, evidence, AI and demo | Source archive and GitHub README/diff inspected; analysis accepted as starting point | This report and commit diff; actual conversation date 2026-12-15 |
| AI-02 | Team to ask AI to critique the final ten system scenarios against source paths | To be recorded verbatim by team | Team checks each path/assertion; accept/modify/reject | Pending — attach prompt, output and transcript |
| AI-03 | Team to ask AI to analyze an actual failing test or defect candidate | Must be based on a real captured failure; do not invent | Reproduce independently and document decision | Pending — attach raw failure output and decision |
| AI-04 | Team to request regression ranking after controlled change | Compare AI order with team risk ranking | Validate against code impact; document disagreements | Pending — attach prompt/output and final ranking |

**Before/after example:** before this preparation, the supplied Phase2 and Phase3 archives were separate and Phase2 had no `SystemAndPerformanceTest.java`; after, Phase2 includes SYS-01..SYS-10 and PERF-01 test definitions, plus the GUI guard. This is a code/artifact comparison, not evidence of a measured time saving. Time saved is **not quantified** because no timed manual baseline was collected. If claiming savings, time the same scoped task manually and with AI, including human review.

Use synthetic data only. Never paste credentials, real customer data, PINs or production database dumps into AI tools.

## 9. Client report and demonstration

**Current release recommendation:** not ready for unconditional release until the pending execution evidence and manual checks are completed.

**Suggested live demo:** (1) successful/wrong PIN login, (2) balance/history, (3) valid deposit/withdraw with DB reload, (4) zero/negative/invalid input recovery, (5) over-balance rejection, (6) PIN update and account isolation, (7) show raw system/regression/performance outputs and AI validation. Use synthetic accounts.

**Unresolved risks from code review:** non-numeric amount parsing may throw; SQL statements are assembled with string concatenation; PIN values are stored as integer fields; balance and transaction writes are not visibly wrapped in one atomic DB transaction; no automated GUI/session-timeout test is included. These are review findings requiring prioritization, not claims of exploitation.

**Three-member participation record — fill with actual names and evidence:**

| Member | Live demo role | Contribution/commit evidence | Actual participation/date |
|---|---|---|---|
| Member 1: ______ | Login/account/balance | ______ | ______ |
| Member 2: ______ | Deposit/withdrawal/invalid input + DB snapshots | ______ | ______ |
| Member 3: ______ | Regression/performance/AI/risk + release recommendation | ______ | ______ |

Do not claim a member participated unless they actually present. Attach recording/screenshots, logs, DB snapshots, PR/commit links and client feedback.

## Run instructions

1. Install JDK 17+, Maven 3.9+ and Docker Compose.
2. From project root run `docker compose up -d mysql`.
3. Run `mvn -Datm.test.user=root -Datm.test.password=root123 test` (or set `ATM_TEST_USER`/`ATM_TEST_PASSWORD`).
4. The integration tests create/use only `atm_test`; do not change their URL to the production `atm` schema.
5. Save raw logs and completed evidence templates under `docs/evidence/`.

The supplied environment for preparing this package did not have Maven or Docker, so no Java test execution is represented as completed.
