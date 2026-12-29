---
title: "Administrador provisiona equipes"
ticket: "2"
status: built
interactive: true
review: "medium"
baseline_revision: "8c186f76b152b08f4fabf625d6c49135612d9bf3"
---

## Verification & AC Proof

| ID | Implementation (file:line) | Executed Test / Command | Observed Result |
| --- | --- | --- | --- |
| REQ-12 | TeamService create and active manager validation | ./mvnw -Dtest=TeamApiIntegrationTests test | PASS: named team requires and associates one or more active managers |
| REQ-13 | TeamService create without admin association | ./mvnw -Dtest=TeamApiIntegrationTests test | PASS: admin is not added as manager |
| REQ-15 | AdminTeamController and TeamService addEmployee | ./mvnw -Dtest=TeamApiIntegrationTests test | PASS: active employee is associated with active team |
| REQ-16 | AdminTeamController and TeamService removeEmployee | ./mvnw -Dtest=TeamApiIntegrationTests test | PASS: employee association is removed |
| REQ-27 | TeamService delete preserves record | ./mvnw -Dtest=TeamApiIntegrationTests test | PASS: team remains in database with active=false |
| REQ-28 | TeamReadController and TeamService getForUser | ./mvnw -Dtest=TeamApiIntegrationTests test | PASS: associated manager receives inactive team summary |
| REQ-29 | Public manager mutation is not exposed; TeamService requireActive protects admin mutation | ./mvnw -Dtest=TeamApiIntegrationTests test | PASS: active-team mutation rules reject inactive team changes |
| REQ-30 | TeamService getForUser and TeamAccessException | ./mvnw -Dtest=TeamApiIntegrationTests test | PASS: associated employee is denied inactive-team access |
| REQ-31 | PersonService delete and TeamService toResponse | ./mvnw -Dtest=TeamApiIntegrationTests test | PASS: employee membership remains in managerless active team |
| REQ-32 | TeamReadController and membership access | ./mvnw -Dtest=TeamApiIntegrationTests test | PASS: membership continuity is preserved |
| REQ-33 | TeamService addManager | ./mvnw -Dtest=TeamApiIntegrationTests test | PASS: admin assigns replacement manager |
| REQ-41 | TeamService rename | ./mvnw -Dtest=TeamApiIntegrationTests test | PASS: active team name changes |
| REQ-45 | TeamService restore and membership preservation | ./mvnw -Dtest=TeamApiIntegrationTests test | PASS: inactive team reactivates with associations |
| REQ-48 | AdminTeamController get and TeamService toResponse | ./mvnw -Dtest=TeamApiIntegrationTests test | PASS: admin reads full inactive team |
| REQ-49 | TeamMembershipRepository lookup plus activate/idempotent removal | ./mvnw -Dtest=TeamApiIntegrationTests test | PASS: repeated employee and manager associations remain unique |
| REQ-52 | TeamCreateRequest and TeamRenameRequest validation | ./mvnw -Dtest=TeamApiIntegrationTests test | PASS: blank team names are rejected |
| INV-2 | TeamMembership and TeamService manager associations | ./mvnw -Dtest=TeamApiIntegrationTests test | PASS: shared manager retains associations across teams |
| INV-3 | TeamMembership and TeamService employee associations | ./mvnw -Dtest=TeamApiIntegrationTests test | PASS: employee retains associations across teams |
| INV-4 | TeamCreateRequest and TeamService create loop | ./mvnw -Dtest=TeamApiIntegrationTests test | PASS: multiple managers are preserved without a product cap |
| INV-6 | Team entity active flag and delete/restore operations | ./mvnw -Dtest=TeamApiIntegrationTests test | PASS: logical deletion preserves team record |
| INV-8 | TeamSummaryResponse for associated inactive manager read | ./mvnw -Dtest=TeamApiIntegrationTests test | PASS: inactive manager read exposes only summary fields |
| INV-12 | TeamService requireActive | ./mvnw -Dtest=TeamApiIntegrationTests test | PASS: inactive-team mutation is rejected |
| INV-13 | TeamService getForUser employee branch | ./mvnw -Dtest=TeamApiIntegrationTests test | PASS: employee access to inactive team is forbidden |
| INV-14 | AdminTeamController membership operations | ./mvnw -Dtest=TeamApiIntegrationTests test | PASS: admin adds and removes employees on active teams |
| INV-18 | TeamService managerless team administration | ./mvnw -Dtest=TeamApiIntegrationTests test | PASS: admin reads and assigns a replacement manager |
| INV-19 | TeamMembership continuity and TeamService toResponse | ./mvnw -Dtest=TeamApiIntegrationTests test | PASS: managerless team preserves employee membership and access |
| OKR-1 | Team API integration scenarios | ./mvnw test | PASS: 14 tests, 0 failures, 0 errors; team acceptance scenarios pass |

## Review

- Executed level: medium.
- Reviewer: independent code-review subagent fallback on the session model.
- Verdict: two verified findings fixed and re-review returned Clean.
- Verified fixes:
  - active employee and manager reads use a summary projection without exposing member profiles;
  - null list elements in managerIds are rejected by validation;
  - membership OpenAPI responses document 400 and 404 cases.
- Coverage: TeamService, team and membership entities/repositories, controllers, exception handling, OpenAPI, integration tests, and key person/authentication callers were checked. No remaining findings.
