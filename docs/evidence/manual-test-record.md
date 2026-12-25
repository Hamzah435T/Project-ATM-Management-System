# Manual GUI and session test record

**Status: NOT RUN.** Complete during a live run; do not pre-fill outcomes.

| ID | Action | Expected | Actual result | Stored-state evidence | Tester/date |
|---|---|---|---|---|---|
| MAN-01 | Login with valid synthetic ID/PIN | Dashboard opens for that account | Pending | Pending | Pending |
| MAN-02 | Login with wrong PIN | Error shown; remain unauthenticated | Pending | Pending | Pending |
| MAN-03 | Deposit 0 and negative amount | Validation dialog; no DB mutation | Pending | Pending | Pending |
| MAN-04 | Deposit non-numeric text | Controlled recovery; record if current parser throws | Pending | Pending | Pending |
| MAN-05 | Deposit positive amount | Balance and ledger update after reload | Pending | Pending | Pending |
| MAN-06 | Withdraw above balance | Rejected; balance/history unchanged | Pending | Pending | Pending |
| MAN-07 | Navigate history then return/cancel | UI recovers without cross-account data | Pending | Pending | Pending |
| MAN-08 | Logout/close and attempt back navigation | No protected screen remains accessible | Pending | Pending | Pending |
| MAN-09 | Change PIN and retry old/new PIN | Old rejected; new accepted | Pending | Pending | Pending |
| MAN-10 | Idle/session behavior | Record actual behavior; no timeout is assumed | Pending | Pending | Pending |

Attach screenshots/video and before/after SQL snapshots with synthetic data only.
