---
title: "Gerente organiza equipes atribuídas"
ticket: 3
source: "_bmad-output/epic-gestao-de-times-via-api-rest/tickets/story-gerente-organiza-equipes-atribuidas.md"
status: built
interactive: true
review: "medium"
baseline_revision: "89656e5c85735745e3401f763faff8af1b03e627"
---

## Summary

Implemented manager-owned team operations and manager employee lookup in the MSForm API. Manager mutations now verify that the acting JWT subject is an active manager associated with the target team.

Patch 2 restored the ticket dependency frontmatter to `after: [2]`; the previously malformed `after:2]` token was corrected.

## Verification & AC Proof

| ID | Implementation (file:line) | Executed Test / Command | Observed Result |
| --- | --- | --- | --- |
| REQ-14 | ManagerTeamController.create / TeamService.createForManager | `./mvnw -Dtest=TeamApiIntegrationTests test` | Manager-created team is assigned to the acting manager. |
| REQ-17, REQ-18, REQ-26 | ManagerTeamController employee endpoints / TeamService add/remove methods | `./mvnw test`; TeamApiIntegrationTests HTTP flows | Active employee membership changes and removed membership becomes inactive. |
| REQ-19–REQ-21 | TeamMembershipRepository / TeamService addManager | `./mvnw test` | Multiple memberships and multiple manager associations remain preserved; no manager cap exists. |
| REQ-22, REQ-23 | ManagerTeamController manager endpoints / TeamService add/remove methods | `./mvnw test`; TeamApiIntegrationTests HTTP flows | Acting manager can add/remove another manager only on the managed team. |
| REQ-24 | ManagerTeamController.list / TeamService.listForManager | TeamApiIntegrationTests HTTP flow | Non-associated manager receives no team from the list. |
| REQ-25, REQ-40 | ManagerEmployeeLookupController / PersonService.lookupActiveEmployees | TeamApiIntegrationTests HTTP flow | Lookup returns active employee name, email, and phone only; manager admin-profile read is forbidden. |
| REQ-37, REQ-38, REQ-42 | TeamService.requireManagedTeamForUpdate / addPerson / renameForManager | TeamApiIntegrationTests HTTP flows | Unmanaged rename and deleted-employee assignment are rejected; managed rename succeeds. |
| REQ-50 | TeamService.addPerson / add employee and manager manager endpoints | TeamApiIntegrationTests HTTP flows | Repeated associations succeed and preserve one membership row. |
| REQ-54 | ApiExceptionHandler / SecurityConfiguration | `./mvnw test` | API rejects with structured JSON API errors. |
| REQ-55 | No React application is present in this repository | NOT VERIFIED | No React mutation implementation exists here. |
| REQ-58 | No React application is present in this repository | NOT VERIFIED | No React read retry implementation exists here. |
| REQ-35 (OKR-1) | TeamApiIntegrationTests and project acceptance-style integration suite | `./mvnw test` | 15 tests passed; 100% of the repository's complete Maven suite passed, but external React scenarios are not present here. |

## Review

- Executed level: medium.
- Independent two-pass result: one verified finding; repeated DELETE on an inactive team was allowed. Fixed in `TeamService.deleteForManager` with `requireActive(team)`.
- Contract gaps: OpenAPI documentation now includes 400 and 401 responses for manager mutations.
- Coverage: changed services, controllers, repositories, security, OpenAPI, and team integration tests were reviewed.
- Patch 2 closeout review: zero verified findings. The ticket frontmatter is valid YAML, `after: [2]` is restored, and the ticket/result metadata remains consistent.
