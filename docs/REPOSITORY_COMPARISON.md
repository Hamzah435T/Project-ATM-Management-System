# Repository comparison notes

Reviewed sources:
- Reference repository: https://github.com/IbraheemAbdullah2005/ATM-Management-System-main (public README and repository tree).
- Target repository/project: https://github.com/Hamzah435T/Project-ATM-Management-System/tree/main/ATM-Management-System-Phase2-Updated and the supplied Phase2 ZIP.
- Phase3 supplement: supplied `ATM-Management-System-Phase3-Updated.zip`.

## What is supported by the inspected material

The reference repository README describes a Java Swing + MySQL/JDBC ATM with account creation, ID/PIN login, profile editing, deposits, withdrawals, balance inquiry, transaction history, PIN verification, and negative-balance protection. Its tree includes `src/ATM`, `test/ATM`, `phase three`, `database`, `lib`, screenshots, Maven metadata and Compose configuration.

The supplied Phase2 project has the corresponding ATM source modules (`Login`, `Main`, `UserData`, `Balance`, `Operation`, `Transactions`, database access classes), MySQL schema/Compose files, Maven configuration, screenshots and four test classes: `BankingOperationsTest`, `DatabaseIntegrationTest`, `UserTest`, and `TransactionTest`. The Phase2 source already includes business-layer validation for positive finite deposit/withdrawal amounts.

The supplied Phase3 project retains the Phase2 project and adds `SystemAndPerformanceTest.java`; its material includes tests for PIN update, account isolation, orphan transaction prevention, ledger reconciliation, over-balance withdrawal, invalid deposit values and a 100-transaction performance workload. Its `Operation.java` adds a GUI-level check for deposit amounts less than or equal to zero.

## Gaps addressed in this integration

| Gap in supplied Phase2 archive | Evidence in Phase3/reference | Integration in this branch |
|---|---|---|
| No dedicated SYS-01..SYS-10 end-to-end database suite | Phase3 supplied system-test class, but its supplied class only contained SYS-06..SYS-10 plus REG/PERF | Added explicit SYS-01..SYS-10 and state snapshots in `test/ATM/SystemAndPerformanceTest.java` |
| No documented performance workload/threshold | Phase3 had a 100-transaction workload | Retained and documented 100 operations, <3000ms transaction loop, <150ms history read, expected balance/row count |
| GUI Deposit branch had no explicit non-positive guard | Phase3 `Operation.java` added `amountIn <= 0` check | Ported and extended to reject non-finite values too |
| No consolidated requirements 6–9 evidence pack | Neither inspected README establishes completion of the rubric evidence | Added test/regression/AI/demo report and evidence templates |
| Maven JDBC dependency did not match the bundled Connector/J jar | Bundled jar is Connector/J 9.2.0 | Aligned Maven dependency to 9.2.0 |

## Limits

The public reference README is feature documentation, not proof of its runtime test results or rubric compliance. The supplied Phase3 ZIP is also not proof that tests were executed during this preparation. Runtime execution, performance measurements, manual GUI/session checks, AI interactions beyond the actual project-analysis work, and three-member participation remain pending and are labelled accordingly.
