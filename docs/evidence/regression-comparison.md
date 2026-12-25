# Baseline vs after regression record

**Status: NOT RUN.** Execute against a clean baseline checkout of the original Phase2 archive and this changed tree using the same JDK, MySQL version and isolated `atm_test` schema.

| Metric | Phase2 baseline | Enhanced after | Evidence |
|---|---|---|---|
| Commit/archive identifier | Pending | Pending | Pending |
| `mvn test` total/pass/fail/error | Pending | Pending | Raw logs |
| Ten named regression tests | Pending | Pending | Surefire reports |
| SYS-01..SYS-10 | Not in Phase2 | Pending execution | Surefire reports |
| PERF-01 transaction/query time | Pending | Pending | `performance-run.md` |
| Deposit GUI guard | No explicit non-positive guard | Controlled guard added | `git diff` |
| Stored-state snapshots | Pending | Pending | SQL text files |

Do not report improvement percentages until both runs exist.
