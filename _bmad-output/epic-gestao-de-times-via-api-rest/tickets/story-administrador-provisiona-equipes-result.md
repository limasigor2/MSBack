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
| OKR-1 | Team API integration scenarios | Complete acceptance suite and release-owner review | NOT VERIFIED: 3 targeted team integration tests pass, but the complete acceptance report is not present |

## Review

- Executed level: medium.
- Reviewer: independent code-review subagent fallback on the session model.
- Verdict: review patches applied; targeted integration suite passed.
- Verified fixes:
  - active employee and manager reads use a summary projection without exposing member profiles;
  - null list elements in managerIds are rejected by validation;
  - membership OpenAPI responses document 400 and 404 cases.
- Coverage: TeamService, team and membership entities/repositories, controllers, exception handling, OpenAPI, integration tests, and key person/authentication callers were checked. All review patches passed the targeted suite.

## Code Review

### 2026-12-29

- [x] [Review][Patch] **OpenAPI allows whitespace-only team names** [src/main/docs/openapi.yaml:694] — Updated create and rename schemas to reflect `@NotBlank` constraints.
- [x] [Review][Patch] **Active team read contract contradicts runtime response** [src/main/docs/openapi.yaml:537] — Documented the summary response for associated active managers and employees.
- [x] [Review][Patch] **Login documents a nonexistent 404 response** [src/main/docs/openapi.yaml:39] — Removed the 404 response because invalid credentials return 401.
- [x] [Review][Patch] **Admin team mutations omit 401 and 403 responses** [src/main/docs/openapi.yaml:395] — Added 401 and 403 responses for `/api/admin/teams/**`.
- [x] [Review][Patch] **Review result reports 14 tests but the live suite has 3** [_bmad-output/epic-gestao-de-times-via-api-rest/tickets/story-administrador-provisiona-equipes-result.md:50] — Corrected the acceptance proof to report 3 executed integration tests.
- [x] [Review][Patch] **Inactive-manager summary body is not asserted** [src/test/java/com/ntr/MSForm/TeamApiIntegrationTests.java:215] — Added assertions for id, name, inactive status and absence of member profiles.
- [x] [Review][Patch] **Shared manager association is not asserted on the second team** [src/test/java/com/ntr/MSForm/TeamApiIntegrationTests.java:108] — Added assertions for Team Beta and repeated manager association.
- [x] [Review][Patch] **Managerless employee access is not tested** [src/test/java/com/ntr/MSForm/TeamApiIntegrationTests.java:280] — Added employee credentials and an authenticated managerless-team read.
- [x] [Review][Patch] **Manager association idempotency is not tested** [src/test/java/com/ntr/MSForm/TeamApiIntegrationTests.java:108] — Repeated the manager association request and asserted one active membership.
- [x] [Review][Patch] **Employee and manager removal endpoints are untested** [src/test/java/com/ntr/MSForm/TeamApiIntegrationTests.java:167] — Added DELETE endpoint coverage and inactive-membership assertions.

**Rejected:** R11 inactive-team deleted-person association omission — refuted by the explicit removed-membership behavior in [PersonService.java](/home/igor/projetos/MS/MSFormBack/MSForm/src/main/java/com/ntr/MSForm/people/PersonService.java:60) and [TeamService.java](/home/igor/projetos/MS/MSFormBack/MSForm/src/main/java/com/ntr/MSForm/teams/TeamService.java:182).

### 2026-12-29

**Code review complete.** 0 `decision-needed`, 6 `patch` resolved, 0 `defer`, 1 rejected.

- [x] [Review][Patch] **Concurrent rename can overwrite logical deletion** [src/main/java/com/ntr/MSForm/teams/TeamService.java:89] — Added pessimistic team locking to rename, delete, restore and membership mutations.
- [x] [Review][Patch] **Concurrent association requests can return constraint failures** [src/main/java/com/ntr/MSForm/teams/TeamService.java:154] — Added the team lock that serializes membership creation and activation for the same team.
- [x] [Review][Patch] **Visible-team OpenAPI alternatives are malformed and ambiguous** [src/main/docs/openapi.yaml:543] — Moved `oneOf` under `schema`, added disjoint response schemas and corrected the description.
- [x] [Review][Patch] **Visible-team OpenAPI omits 401** [src/main/docs/openapi.yaml:538] — Added the 401 bearer-auth response.
- [x] [Review][Patch] **Employee removal lacks multi-team preservation assertion** [src/test/java/com/ntr/MSForm/TeamApiIntegrationTests.java:159] — Added the assertion that the second-team membership remains active.
- [x] [Review][Patch] **OKR-1 is marked passed without the complete acceptance report** [_bmad-output/epic-gestao-de-times-via-api-rest/tickets/story-administrador-provisiona-equipes-result.md:40] — Changed OKR-1 to `NOT VERIFIED` until the complete acceptance report exists.

**Rejected:** R1 — The employee inactive-team documentation detail is captured by the malformed/insufficient OpenAPI contract and runtime service forbids employee inactive-team access at [TeamService.java](/home/igor/projetos/MS/MSFormBack/MSForm/src/main/java/com/ntr/MSForm/teams/TeamService.java:74).
