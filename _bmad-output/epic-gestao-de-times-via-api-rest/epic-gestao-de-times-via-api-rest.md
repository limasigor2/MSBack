---
tracker_id: ""
type: epic
title: "Gestão de times via API REST"
parent: ""
covers: []
okrs: ["OKR-1"]
invariants: ["INV-1","INV-2","INV-3","INV-4","INV-5","INV-6","INV-7","INV-8","INV-9","INV-10","INV-11","INV-12","INV-13","INV-14","INV-15","INV-16","INV-17","INV-18","INV-19","INV-20"]
sources:
  - "_bmad-output/epic-gestao-de-times-via-api-rest/prd-epic-gestao-de-times-via-api-rest/prd-epic-gestao-de-times-via-api-rest.md"
companions: []
after: []
refined: false
risk: high
---

# Gestão de times via API REST

## Description

O épico entrega a base inicial de gestão de pessoas, equipes e permissões para a aplicação interna React por meio de uma API REST. A capacidade inclui exclusão lógica e restauração, vínculos de equipe, escopo de gerentes, autenticação gerenciada pela aplicação e decisões de acesso por papel.

## Outcome

Um administrador ou gerente autenticado consegue provisionar pessoas e organizar equipes por meio da API, com 100% dos cenários acordados de CRUD e permissões passando no relatório de aceitação antes do release.

## OKRs

| ID | Measure | Baseline | Passable | Good | Excellent | How Measured | Owning Stories |
| --- | --- | --- | --- | --- | --- | --- | --- |
| OKR-1 | 100% dos cenários acordados de CRUD de funcionários e permissões de equipe passam | Não definido | 100% | 100% | 100% | Relatório de testes de aceitação da API revisado pelo responsável pelo release | ST-1, ST-2, ST-3 |

## Invariants

- **INV-1 — Logical employee deletion:** WHEN an employee is logically deleted, the API shall preserve the employee record.
- **INV-2 — Multiple teams per manager:** The API shall allow a manager to belong to more than one team.
- **INV-3 — Multiple teams per employee:** The API shall allow an employee to belong to more than one team.
- **INV-4 — Multiple managers per team:** The API shall allow a team to have more than one manager.
- **INV-5 — Removed employee access:** IF an employee is removed from a team, THEN the API shall deny that employee access to that team's resources.
- **INV-6 — Logical team deletion:** WHEN an admin or manager logically deletes a team, the API shall preserve the team record.
- **INV-7 — Manager team visibility:** WHEN a manager requests teams, the API shall return only teams associated with that manager.
- **INV-8 — Inactive team visibility:** WHEN a manager associated with an inactive team requests that team, the API shall show only its identifier, name, and inactive status.
- **INV-9 — Manager assignment scope:** WHEN a manager changes managers for a team, the API shall permit the change only on a team that the acting manager manages.
- **INV-10 — Role-bearing identity:** WHEN the API receives an authenticated request, the API shall identify the user by database ID and roles in the authentication token.
- **INV-11 — No manager cap:** The API shall not impose a product-defined maximum number of managers per team.
- **INV-12 — Inactive team manager mutation:** IF a team is logically deleted, THEN the API shall reject changes by its associated managers.
- **INV-13 — Inactive team employee access:** IF a team is logically deleted, THEN the API shall deny employee access to that team.
- **INV-14 — Admin membership management:** WHEN an admin manages membership, the API shall allow the admin to add or remove any employee on any active team.
- **INV-15 — Deleted employee membership:** IF an employee is logically deleted, THEN the API shall remove that employee from all teams.
- **INV-16 — Deleted employee access:** IF an employee is logically deleted, THEN the API shall deny that employee access.
- **INV-17 — Logical manager deletion:** WHEN an admin logically deletes a manager, the API shall preserve the manager record.
- **INV-18 — Managerless team administration:** IF an active team has no active manager, THEN the API shall allow an admin to manage that team.
- **INV-19 — Managerless team continuity:** IF an active team has no active manager, THEN the API shall preserve employee membership and access.
- **INV-20 — Manager employee lookup:** WHEN a manager searches employees for team assignment, the API shall return only active employees and their name, email, and phone number.

## Requirements

- **REQ-01 — Create employee:** WHEN an admin creates an employee, the API shall create an employee record.
- **REQ-02 — Read employee:** WHEN an admin requests an employee record, the API shall return that employee record.
- **REQ-03 — Update employee:** WHEN an admin updates an employee, the API shall update that employee record.
- **REQ-04 — Delete employee logically:** WHEN an admin deletes an employee, the API shall mark the employee as deleted and preserve the employee record.
- **REQ-05 — Remove deleted employee memberships:** IF an employee is logically deleted, THEN the API shall remove that employee from all teams.
- **REQ-06 — Deny deleted employee access:** IF an employee is logically deleted, THEN the API shall deny that employee access.
- **REQ-07 — Create manager:** WHEN an admin creates a manager, the API shall create a manager record.
- **REQ-08 — Read manager:** WHEN an admin requests a manager record, the API shall return that manager record.
- **REQ-09 — Update manager:** WHEN an admin updates a manager, the API shall update that manager record.
- **REQ-10 — Delete manager logically:** WHEN an admin deletes a manager, the API shall mark the manager as deleted and preserve the manager record.
- **REQ-11 — Remove deleted manager assignments:** IF a manager is logically deleted, THEN the API shall remove that manager from all teams.
- **REQ-12 — Create admin-owned team:** WHEN an admin creates a team, the API shall require assignment of one or more managers.
- **REQ-13 — Do not assign admin automatically:** WHEN an admin creates a team, the API shall not assign the admin to that team automatically.
- **REQ-14 — Create manager-owned team:** WHEN a manager creates a team, the API shall assign that manager to the team.
- **REQ-15 — Admin adds employee to team:** WHEN an admin adds an employee to an active team, the API shall add that employee to the team.
- **REQ-16 — Admin removes employee from team:** WHEN an admin removes an employee from an active team, the API shall remove that employee from the team.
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
- **REQ-27 — Delete team logically:** WHEN an admin or associated manager deletes a team, the API shall mark the team as inactive and preserve the team record.
- **REQ-28 — Read inactive team:** WHEN a manager associated with an inactive team requests that team, the API shall return only the team's identifier, name, and inactive status.
- **REQ-29 — Reject inactive team manager changes:** IF a team is inactive, THEN the API shall reject changes by its associated managers.
- **REQ-30 — Deny employee access to inactive team:** IF a team is inactive, THEN the API shall deny employee access to that team.
- **REQ-31 — Managerless team membership:** IF an active team has no active manager, THEN the API shall preserve employee membership.
- **REQ-32 — Managerless team access:** IF an active team has no active manager, THEN the API shall preserve employee access.
- **REQ-33 — Admin assigns replacement manager:** IF an active team has no active manager, THEN the API shall allow an admin to assign one or more managers to that team.
- **REQ-34 — Identify authenticated user:** WHEN the API receives an authenticated request, the API shall identify the user by database ID and roles in the authentication token.
- **REQ-35 (OKR-1) — Acceptance gate:** BEFORE release, the API acceptance suite shall pass all agreed employee CRUD and team/permission scenarios.
- **REQ-36 — Restrict employee and manager writes:** IF a non-admin creates, updates, or deletes an employee or manager, THEN the API shall reject the request.
- **REQ-37 — Restrict manager team changes:** IF a manager renames, deletes, or changes employee or manager associations on a team that manager does not manage, THEN the API shall reject the request.
- **REQ-38 — Reject deleted employee assignment:** IF an employee is logically deleted, THEN the API shall reject an attempt to add that employee to a team.
- **REQ-39 — Authorize by token role:** WHEN a user requests a protected action, the API shall authorize the action according to the user's role in the authentication token.
- **REQ-40 — Restrict profile reads:** IF a non-admin requests an employee or manager record outside the manager employee lookup, THEN the API shall reject the request.
- **REQ-41 — Admin renames team:** WHEN an admin renames an active team, the API shall update the team name.
- **REQ-42 — Manager renames team:** WHEN a manager renames an active team that the manager manages, the API shall update the team name.
- **REQ-43 — Restore employee:** WHEN an admin restores a logically deleted employee, the API shall mark that employee as active.
- **REQ-44 — Restore manager:** WHEN an admin restores a logically deleted manager, the API shall mark that manager as active.
- **REQ-45 — Restore team:** WHEN an admin restores an inactive team, the API shall mark that team as active and preserve its existing associations.
- **REQ-46 — Restore employee memberships:** WHEN an admin restores an employee, the API shall restore that employee's prior team memberships only for active teams.
- **REQ-47 — Restore manager assignments:** WHEN an admin restores a manager, the API shall restore that manager's prior team assignments only for active teams.
- **REQ-48 — Admin reads inactive team:** WHEN an admin requests an inactive team, the API shall return the full team record, including its associations.
- **REQ-49 — Idempotent admin associations:** WHEN an admin requests an employee-team or manager-team association that already exists, the API shall return success and preserve one association.
- **REQ-50 — Idempotent manager associations:** WHEN a manager requests an employee-team or manager-team association that already exists, the API shall return success and preserve one association.
- **REQ-51 — Required person fields:** WHEN the API creates or updates an employee or manager, the API shall require a name, email address, and phone number.
- **REQ-52 — Required team name:** WHEN the API creates or renames a team, the API shall require a team name.
- **REQ-53 — Invalidate deleted manager tokens:** IF an admin logically deletes a manager, THEN the API shall reject that manager's already-issued token on the next protected request.
- **REQ-54 — Consistent API errors:** WHEN the API rejects a request, the API shall return an HTTP status and a JSON error body with a consistent structure.
- **REQ-55 — No mutation retries:** The React application shall not automatically retry mutations.
- **REQ-56 — Application credential sign-in:** WHEN a user submits valid application-managed credentials, MSForm shall issue a token with that user's database ID and roles.
- **REQ-57 — Reject invalid credentials:** IF a user submits invalid credentials, THEN MSForm shall reject token issuance.
- **REQ-58 — Retry transient reads:** The React application shall retry read requests only for API errors classified as transient.

## Story Coverage Matrix

| Story | Chunky Vertical Slice | Requirements Covered | Binding Invariants | OKRs Moved |
| --- | --- | --- | --- | --- |
| **ST-1** | Admin creates, reads, updates, logically deletes, and restores employee and manager records end to end. | REQ-01–REQ-11, REQ-34, REQ-36, REQ-39, REQ-43–REQ-44, REQ-46–REQ-47, REQ-51, REQ-53, REQ-56–REQ-57 | INV-1, INV-10, INV-15–INV-17 | OKR-1 |
| **ST-2** | Admin provisions, reads, restores, and logically deletes teams and manages memberships end to end. | REQ-12–REQ-13, REQ-15–REQ-16, REQ-27–REQ-33, REQ-41, REQ-45, REQ-48–REQ-49, REQ-52 | INV-2–INV-4, INV-6, INV-8, INV-12–INV-14, INV-18–INV-19 | OKR-1 |
| **ST-3** | Manager manages assigned teams, associations, and API error behavior end to end. | REQ-14, REQ-17–REQ-30, REQ-35, REQ-37–REQ-38, REQ-40, REQ-42, REQ-50, REQ-54–REQ-55, REQ-58 | INV-5, INV-7, INV-9, INV-11, INV-20 | OKR-1 |

## Done when

- 100% dos cenários acordados de CRUD de funcionários e equipes e permissões passam no relatório de aceitação da API (REQ-35, OKR-1).
- A criação, leitura, atualização e exclusão lógica de funcionários e gerentes preservam os registros e os vínculos definidos pelas invariantes.
- A restauração reativa os registros e os vínculos anteriores somente quando as equipes relacionadas estão ativas; o administrador consegue consultar todos os dados de equipes inativas.
- Administradores e gerentes conseguem operar somente nos escopos autorizados, com equipes inativas e funcionários deletados inacessíveis conforme INV-5 a INV-19.

## Boundaries

- Non-goal: form functionality for future React manager-created forms.
- Non-goal: Microsoft 365 user registration and external login flow.
- Touch point: internal React application — consumes the API for admin and manager employee/team operations; owner: React application team.
- Touch point: MSForm authentication — validates application-managed credentials and issues tokens with database ID and roles; owner: to be assigned.

## References

- prd — _bmad-output/epic-gestao-de-times-via-api-rest/prd-epic-gestao-de-times-via-api-rest/prd-epic-gestao-de-times-via-api-rest.md, sections Requirements, Rules, edge cases and failure modes, and Chunky story slice map
