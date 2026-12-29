---
title: "Administrador gerencia pessoas"
ticket: "1"
status: built
interactive: true
review: "medium"
baseline_revision: "8b31410b726b8a51f8b12d1524d77cae92543f17"
---

## Verification & AC Proof

| ID | Implementation (file:line) | Executed Test / Command | Observed Result |
| --- | --- | --- | --- |
| REQ-01 | `src/main/java/com/ntr/MSForm/people/api/AdminPersonController.java:28` | `./mvnw test`; `PeopleApiIntegrationTests.employeeCrudAndRestoreOnlyReturnsPriorMembershipsOnActiveTeams` | Employee create returned 201 with persisted fields. |
| REQ-02 | `src/main/java/com/ntr/MSForm/people/api/AdminPersonController.java:33` | `./mvnw test`; employee CRUD integration case | Read returned the stored employee fields. |
| REQ-03 | `src/main/java/com/ntr/MSForm/people/api/AdminPersonController.java:38` | `./mvnw test`; employee CRUD integration case | Update returned the stored new phone number. |
| REQ-04 | `src/main/java/com/ntr/MSForm/people/PersonService.java:60` | `./mvnw test`; employee CRUD integration case | Deleted employee record remained present and inactive. |
| REQ-05 | `src/main/java/com/ntr/MSForm/people/PersonService.java:70` | `./mvnw test`; employee CRUD integration case | All active employee team links became inactive. |
| REQ-06 | `src/main/java/com/ntr/MSForm/security/SecurityConfiguration.java:63` | `./mvnw test`; `PeopleApiIntegrationTests.logicallyDeletedEmployeeCannotUseAnAlreadyIssuedToken` | Existing employee token received 401 after deletion. |
| REQ-07 | `src/main/java/com/ntr/MSForm/people/api/AdminPersonController.java:54` | `./mvnw test`; `PeopleApiIntegrationTests.managerCrudUsesManagerRoleAndRestoresItsTeamAssignment` | Manager create returned 201 and role `MANAGER`. |
| REQ-08 | `src/main/java/com/ntr/MSForm/people/api/AdminPersonController.java:59` | `./mvnw test`; manager CRUD integration case | Manager read returned the created record. |
| REQ-09 | `src/main/java/com/ntr/MSForm/people/api/AdminPersonController.java:64` | `./mvnw test`; manager CRUD integration case | Manager update persisted the new name and phone. |
| REQ-10 | `src/main/java/com/ntr/MSForm/people/PersonService.java:60` | `./mvnw test`; manager CRUD integration case | Deleted manager record remained present and inactive. |
| REQ-11 | `src/main/java/com/ntr/MSForm/people/PersonService.java:70` | `./mvnw test`; manager CRUD integration case | Manager team links became inactive on logical deletion. |
| REQ-34 | `src/main/java/com/ntr/MSForm/auth/TokenService.java:29` | `./mvnw test`; `PeopleApiIntegrationTests.loginProducesDatabaseIdentityAndInvalidCredentialsAreRejected` | JWT subject matched the database ID and `roles` contained `ADMIN`. |
| REQ-36 | `src/main/java/com/ntr/MSForm/security/SecurityConfiguration.java:122` | `./mvnw test`; `PeopleApiIntegrationTests.managerCannotWritePeopleAndItsExistingTokenStopsWorkingAfterDeletion` | Manager received 403 for create, update, and delete on both people routes. |
| REQ-39 | `src/main/java/com/ntr/MSForm/security/SecurityConfiguration.java:122` | `./mvnw test`; login and authorization integration cases | Admin bearer token was accepted; manager bearer token was rejected for admin operations. |
| REQ-43 | `src/main/java/com/ntr/MSForm/people/PersonService.java:75` | `./mvnw test`; employee CRUD integration case | Employee became active after restore. |
| REQ-44 | `src/main/java/com/ntr/MSForm/people/PersonService.java:75` | `./mvnw test`; manager CRUD integration case | Manager became active after restore. |
| REQ-46 | `src/main/java/com/ntr/MSForm/people/PersonService.java:82` | `./mvnw test`; employee CRUD integration case | Restore reactivated only links to active teams; manual removals stayed inactive. |
| REQ-47 | `src/main/java/com/ntr/MSForm/people/PersonService.java:82` | `./mvnw test`; manager CRUD integration case | Restore reactivated the active-team assignment and left the inactive-team assignment inactive. |
| REQ-51 | `src/main/java/com/ntr/MSForm/people/api/PersonRequest.java:7` | `./mvnw test`; `PeopleApiIntegrationTests.employeeAndManagerCreateAndUpdateRejectInvalidRequiredFields`; employee and manager CRUD cases | Create and update returned structured 400 for missing/blank name, missing/blank/invalid email, and missing/blank phone on both roles; valid fields were accepted for both roles. |
| REQ-53 | `src/main/java/com/ntr/MSForm/security/SecurityConfiguration.java:63` | `./mvnw test`; `PeopleApiIntegrationTests.managerCannotWritePeopleAndItsExistingTokenStopsWorkingAfterDeletion` | Existing manager token received 401 on its next protected request after deletion. |
| REQ-56 | `src/main/java/com/ntr/MSForm/auth/TokenService.java:26` | `./mvnw test`; login integration case | Valid seeded admin credentials produced a bearer token with database ID and role. |
| REQ-57 | `src/main/java/com/ntr/MSForm/auth/AuthService.java:28` | `./mvnw test`; login integration case | Invalid password returned 401 and no token. |
| INV-1 | `src/main/java/com/ntr/MSForm/people/PersonService.java:60` | `./mvnw test`; employee CRUD integration case | Employee row was preserved with inactive status. |
| INV-10 | `src/main/java/com/ntr/MSForm/auth/TokenService.java:29` | `./mvnw test`; login integration case | Token carried the database ID in `sub` and the database role in `roles`. |
| INV-15 | `src/main/java/com/ntr/MSForm/teams/TeamMembership.java:65` | `./mvnw test`; employee CRUD integration case | Deletion ended all active employee team links. |
| INV-16 | `src/main/java/com/ntr/MSForm/security/SecurityConfiguration.java:63` | `./mvnw test`; deleted employee token integration case | Existing token for an inactive employee was rejected with 401. |
| INV-17 | `src/main/java/com/ntr/MSForm/people/PersonService.java:60` | `./mvnw test`; manager CRUD integration case | Manager row was preserved with inactive status. |
| OKR-1 | Employee and manager API tests in `src/test/java/com/ntr/MSForm/PeopleApiIntegrationTests.java` | `./mvnw test` | **NOT VERIFIED** as the release gate: this story's tests pass, but the complete agreed team and permission acceptance suite/report spans other stories. |
| Acceptance — seeded API suite | API and persistence paths above | `./mvnw test` (Spring Boot random-port API tests with seeded H2 records) | 11 tests passed, including sign-in, employee/manager CRUD, validation, deletion, restoration, and role rejection; the PostgreSQL live run and full release report remain **NOT VERIFIED**. |

## Review

- Level: medium; three independent code-review passes covered auth/security, person lifecycle/persistence, and cross-component contracts.
- Verdict: one medium finding was confirmed and fixed. A database violation of the named email uniqueness constraint now maps to the existing 409 conflict response; unit tests exercise concurrent create/update and an HTTP test covers duplicate email.
- Rejected findings: none.
- Remaining scope gap: OKR-1's complete release acceptance report depends on team-management stories outside this story.
- Follow-up review (2026-12-29): direct review of the single-file test diff and its request-validation contract found no defects; no additional findings were rejected.

## Rulings

- Ruling: Keep production code unchanged - required-field validation already exists and the verified gap was API test coverage - if validation behavior changes later, the expanded integration test will detect regressions.
- Ruling: One `Person` row has one role - this keeps employee and manager authorization explicit while sharing authentication - if users need multiple roles later, extend the schema and token claims.
- Ruling: Deletion retains association history and marks links removed by person deletion - this restores only prior links to active teams and does not revive manual removals - if product semantics differ, revise the membership state model.
- Ruling: JWTs expire after 15 minutes - this limits exposure while preserving the approved bearer-token contract - if clients need a different lifetime, change the token policy.

## Code Review

### 2026-12-29

**Code review complete.** 0 `decision-needed`, 2 `patch`, 0 `defer`, 0 rejected.

- [x] [Review][Patch] Manager read remains untested [src/test/java/com/ntr/MSForm/PeopleApiIntegrationTests.java:187]
- [x] [Review][Patch] Required-field validation coverage is incomplete [src/test/java/com/ntr/MSForm/PeopleApiIntegrationTests.java:349]
