---
id: 3
type: story
title: "Gerente organiza equipes atribuídas"
parent: epic-gestao-de-times-via-api-rest
covers: [REQ-14, REQ-17, REQ-18, REQ-19, REQ-20, REQ-21, REQ-22, REQ-23, REQ-24, REQ-25, REQ-26, REQ-35, REQ-37, REQ-38, REQ-40, REQ-42, REQ-50, REQ-54, REQ-55, REQ-58]
okrs: [OKR-1]
invariants: [INV-5, INV-7, INV-9, INV-11, INV-20]
context: ["pom.xml", "_bmad-output/epic-gestao-de-times-via-api-rest/epic-gestao-de-times-via-api-rest.md", "_bmad-output/epic-gestao-de-times-via-api-rest/prd-epic-gestao-de-times-via-api-rest/prd-epic-gestao-de-times-via-api-rest.md"]
after: [2]
refined: false
hitl: false
risk: high
---

# Gerente organiza equipes atribuídas

## Description

Um gerente cria, renomeia e exclui logicamente apenas suas equipes, seleciona funcionários ativos, controla membros e outros gerentes dentro do escopo permitido e recebe erros conforme o contrato da API.

## Requirements

- **REQ-14 — Create manager-owned team:** WHEN a manager creates a team, the API shall assign that manager to the team.
- **REQ-17 — Manager adds employee to team:** WHEN a manager adds an employee to an active team that the manager manages, the API shall add that employee to the team.
- **REQ-18 — Manager removes employee from team:** WHEN a manager removes an employee from an active team that the manager manages, the API shall remove that employee from the team.
- **REQ-19 — Employee team membership:** The API shall allow an active employee to belong to more than one team.
- **REQ-20 — Manager team membership:** The API shall allow a manager to belong to more than one team.
- **REQ-21 — Multiple managers per team:** The API shall not impose a product-defined maximum number of managers associated with a team.
- **REQ-22 — Manager adds team manager:** WHEN a manager adds another manager to a team that the acting manager manages, the API shall associate the other manager with that team.
- **REQ-23 — Manager removes team manager:** WHEN a manager removes another manager from a team that the acting manager manages, the API shall remove that manager's association with that team.
- **REQ-24 — Manager team visibility:** WHEN a manager requests teams, the API shall return only teams associated with that manager.
- **REQ-25 — Manager employee lookup:** WHEN a manager searches for employees to add to a team, the API shall return only active employees and their name, email, and phone number.
- **REQ-26 — Revoke access after team removal:** IF an employee is removed from a team, THEN the API shall deny that employee access to that team's resources.
- **REQ-35 (OKR-1) — Acceptance gate:** BEFORE release, the API acceptance suite shall pass all agreed employee CRUD and team/permission scenarios.
- **REQ-37 — Restrict manager team changes:** IF a manager renames, deletes, or changes employee or manager associations on a team that manager does not manage, THEN the API shall reject the request.
- **REQ-38 — Reject deleted employee assignment:** IF an employee is logically deleted, THEN the API shall reject an attempt to add that employee to a team.
- **REQ-40 — Restrict profile reads:** IF a non-admin requests an employee or manager record outside the manager employee lookup, THEN the API shall reject the request.
- **REQ-42 — Manager renames team:** WHEN a manager renames an active team that the manager manages, the API shall update the team name.
- **REQ-50 — Idempotent manager associations:** WHEN a manager requests an employee-team or manager-team association that already exists, the API shall return success and preserve one association.
- **REQ-54 — Consistent API errors:** WHEN the API rejects a request, the API shall return an HTTP status and a JSON error body with a consistent structure.
- **REQ-55 — No mutation retries:** The React application shall not automatically retry mutations.
- **REQ-58 — Retry transient reads:** The React application shall retry read requests only for API errors classified as transient.

## Invariants & Boundaries

- Binding invariants: `INV-5` (removed employee access), `INV-7` (manager team visibility), `INV-9` (manager assignment scope), `INV-11` (no manager cap), `INV-20` (manager employee lookup).
- Must not change: The story shall not grant a manager access to an unassociated team or expose fields outside the employee lookup.

## Verification

| Case / ID | Input / Condition | Expected Observable Output | Check Method |
| --- | --- | --- | --- |
| REQ-14 | Manager creates a team. | Team exists and the creating manager is assigned. | API acceptance test |
| REQ-17, REQ-18, REQ-26 | Manager adds and removes active employees on a managed team. | Membership changes and removed employee access ends. | API acceptance test |
| REQ-19–REQ-21 | Employees and managers belong to multiple teams and teams have multiple managers. | API preserves all associations without a product-defined manager limit. | API acceptance test |
| REQ-22, REQ-23 | Acting manager changes another manager on a managed team. | Association is added or removed. | API acceptance test |
| REQ-24 | Manager requests teams. | API returns only associated teams. | API acceptance test |
| REQ-25, REQ-40 | Manager searches employees or requests profile data. | API returns only active lookup fields for assignment or rejects non-lookup profile reads. | API negative and positive tests |
| REQ-37, REQ-38, REQ-42 | Manager changes an unmanaged team, adds a deleted employee, or renames a managed team. | Unmanaged and deleted-employee actions are rejected; managed rename succeeds. | API negative and positive tests |
| REQ-50 | Manager repeats an existing employee or manager association request. | The request succeeds and only one association remains. | API acceptance test |
| REQ-54–REQ-55, REQ-58 | API rejects a request and React handles the error. | The API returns a consistent JSON error body; React does not automatically retry mutations and retries reads only for errors classified as transient. | API contract and client integration tests |
| REQ-35 (OKR-1) | Acceptance suite completes. | 100% of agreed employee CRUD and team/permission scenarios pass. | API acceptance report |

Verify: Run the API acceptance suite as an associated manager and a non-associated manager, prove team visibility and lookup limits, mutate memberships and manager assignments, and report 100% OKR-1 scenario pass.

## References

- parent — _bmad-output/epic-gestao-de-times-via-api-rest/epic-gestao-de-times-via-api-rest.md
