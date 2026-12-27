---
title: "Gestão de times via API REST"
template: prd-epic
version: 1.2.0
status: final
created: "2026-12-27"
updated: "2026-12-27"
sources:
  - "../epic-gestao-de-times-via-api-rest.md"
  - "../tickets/story-administrador-gerencia-pessoas.md"
  - "../tickets/story-administrador-provisiona-equipes.md"
  - "../tickets/story-gerente-organiza-equipes-atribuidas.md"
---

# Gestão de times via API REST

## Table of Contents

- [Context](#context)
- [Invariants](#invariants)
- [Journeys and flows](#journeys-and-flows)
  - [Admin provisions people and teams](#admin-provisions-people-and-teams)
  - [Manager organizes an assigned team](#manager-organizes-an-assigned-team)
- [Requirements](#requirements)
- [Rules, edge cases and failure modes](#rules-edge-cases-and-failure-modes)
- [Instrumentation](#instrumentation)
- [Seams](#seams)
- [Product specifics](#product-specifics)
  - [Initial administrator provisioning](#initial-administrator-provisioning)
- [Changes to the parent](#changes-to-the-parent)
- [Chunky story slice map](#chunky-story-slice-map)
- [Open questions](#open-questions)

## Context
This epic delivers the initial team-management API for the company's internal React application. It provides the team ownership and membership foundation for future manager-created forms; form functionality and Microsoft 365 user registration are out of scope. The core actors and records are admin, manager, employee, team, and role-bearing authentication token.

The first admin is provisioned through SQL. MSForm validates application-managed credentials and issues authentication tokens that identify the user by database ID and roles. A controlled operational process supplies the initial admin credential. Logical manager deletion invalidates access for already-issued tokens on the next protected request.

Success is a binary pre-release gate: 100% of agreed employee CRUD and team/permission acceptance scenarios pass (OKR-1), measured by the API acceptance test report. No production usage or performance target is required.

## Invariants
- **INV-1 — Logical employee deletion:** The API shall preserve employee records when a client deletes an employee.
- **INV-2 — Multiple teams per manager:** The API shall allow a manager to belong to more than one team.
- **INV-3 — Multiple teams per employee:** The API shall allow an employee to belong to more than one team.
- **INV-4 — Multiple managers per team:** The API shall allow a team to have more than one manager.
- **INV-5 — Removed employee access:** The API shall deny an employee access to a team's resources after the employee is removed from that team.
- **INV-6 — Logical team deletion:** The API shall preserve team records when an admin or manager deletes a team.
- **INV-7 — Manager team visibility:** The API shall return only a manager's associated teams to that manager.
- **INV-8 — Inactive team visibility:** The API shall show only a logically deleted team's identifier, name, and inactive status to its associated managers.
- **INV-9 — Manager assignment scope:** The API shall allow a manager to add or remove another manager only on a team that the acting manager manages.
- **INV-10 — Role-bearing identity:** The API shall identify an authenticated user by a database ID and roles in the authentication token.
- **INV-11 — No manager cap:** The API shall not impose a product-defined maximum number of managers per team.
- **INV-12 — Inactive team manager mutation:** IF a team is logically deleted, THEN the API shall reject changes by its associated managers.
- **INV-13 — Inactive team employee access:** IF a team is logically deleted, THEN the API shall deny employee access to that team.
- **INV-14 — Admin membership management:** The API shall allow an admin to add or remove any employee from any active team.
- **INV-15 — Deleted employee membership:** IF an employee is logically deleted, THEN the API shall remove that employee from all teams.
- **INV-16 — Deleted employee access:** IF an employee is logically deleted, THEN the API shall deny that employee access.
- **INV-17 — Logical manager deletion:** The API shall preserve manager records when an admin deletes a manager.
- **INV-18 — Managerless team administration:** IF an active team has no active manager, THEN the API shall allow an admin to manage that team.
- **INV-19 — Managerless team continuity:** IF an active team has no active manager, THEN the API shall preserve the team's employee membership and employee access.
- **INV-20 — Manager employee lookup:** The API shall show managers only the name, email, and phone number of active employees for team assignment.

## Journeys and flows
### Admin provisions people and teams

1. The admin opens the internal application. The first admin has been provisioned through SQL and receives an initial credential through a controlled operational process. MSForm validates the credential and issues a token (REQ-34, REQ-39, REQ-56, REQ-57).
2. The admin creates, reads, and updates employee and manager records (REQ-01, REQ-02, REQ-03, REQ-07, REQ-08, REQ-09).
3. The admin logically deletes an employee or manager. The API preserves the record; employee deletion ends all team memberships and access, while manager deletion ends that manager's team assignments and invalidates access from already-issued tokens (REQ-04, REQ-05, REQ-06, REQ-10, REQ-11, REQ-53). If a team has no active manager afterward, the admin manages the active team while employees retain their membership and access (REQ-31, REQ-32, REQ-33).
4. The admin restores a deleted employee or manager. The API restores prior links only when the related team is active; the admin can also restore a team after reviewing its full inactive record (REQ-43–REQ-48).
5. The admin creates a team and assigns at least one manager without becoming a manager automatically (REQ-12, REQ-13).
6. The admin adds or removes employees from any active team (REQ-15, REQ-16).
7. The admin renames any active team or logically deletes it. A deleted team remains visible to its managers with inactive status and basic information only; the admin can read its full record and restore it; associated managers cannot change it, and employees lose access (REQ-27, REQ-28, REQ-29, REQ-30, REQ-41, REQ-45, REQ-48).

### Manager organizes an assigned team

1. The manager opens the internal application and sees only teams associated with that manager (REQ-24, REQ-39).
2. The manager creates a team and becomes its manager automatically (REQ-14).
3. The manager searches company employees by name, email, or phone and adds an active employee to an active team (REQ-17, REQ-25).
4. The manager removes an employee from an active team. The employee loses access to that team's resources but remains an active employee (REQ-18, REQ-19, REQ-26).
5. The manager adds or removes another manager only on a team the acting manager manages (REQ-22, REQ-23, REQ-37).
6. The manager renames or logically deletes a team the manager manages; after deletion, the team is visible as inactive with basic information only (REQ-27, REQ-28, REQ-29, REQ-30, REQ-42).
7. The manager can belong to multiple teams, and each team can have multiple managers without a product-defined maximum (REQ-20, REQ-21).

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
- **REQ-17 — Manager adds employee to team:** WHEN a manager adds an employee to an active team the manager manages, the API shall add that employee to the team.
- **REQ-18 — Manager removes employee from team:** WHEN a manager removes an employee from an active team the manager manages, the API shall remove that employee from the team.
- **REQ-19 — Employee team membership:** The API shall allow an active employee to belong to more than one team.
- **REQ-20 — Manager team membership:** The API shall allow a manager to belong to more than one team.
- **REQ-21 — Multiple managers per team:** The API shall not impose a product-defined maximum number of managers associated with a team.
- **REQ-22 — Manager adds team manager:** WHEN a manager adds another manager to a team the acting manager manages, the API shall associate the other manager with that team.
- **REQ-23 — Manager removes team manager:** WHEN a manager removes another manager from a team the acting manager manages, the API shall remove that manager's association with that team.
- **REQ-24 — Manager team visibility:** WHEN a manager requests teams, the API shall return only teams associated with that manager.
- **REQ-25 — Manager employee lookup:** WHEN a manager searches for employees to add to a team, the API shall return only active employees and their name, email, and phone number.
- **REQ-26 — Revoke access after team removal:** IF an employee is removed from a team, THEN the API shall deny that employee access to that team's resources.
- **REQ-27 — Delete team logically:** WHEN an admin or an associated manager deletes a team, the API shall mark the team as inactive and preserve the team record.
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
- **REQ-42 — Manager renames team:** WHEN a manager renames an active team that manager manages, the API shall update the team name.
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

## Rules, edge cases and failure modes
| Case | Expected product behavior |
|---|---|
| An employee is removed from one team | The employee remains active and retains other team memberships; access to the removed team ends (REQ-18, REQ-19, REQ-26). |
| An admin logically deletes an employee | The API preserves the employee record, removes every team membership, and denies employee access (REQ-04, REQ-05, REQ-06). |
| A manager is logically deleted | The API preserves the manager record and removes the manager from every team. Employees keep their team memberships and access; the admin manages a team with no active manager until another manager is assigned (REQ-10, REQ-11, REQ-31, REQ-32, REQ-33). |
| A manager requests a team not associated with that manager | The API does not return the team (REQ-24). |
| A manager searches employees to add to a team | The API returns active employees with name, email, and phone only (REQ-25). |
| A non-admin creates, updates, or deletes an employee or manager | The API rejects the request (REQ-36). |
| A non-admin requests a full employee or manager record | The API rejects the request, except for the manager employee lookup fields (REQ-40). |
| A manager changes associations on a team not associated with that manager | The API rejects the request (REQ-37). |
| A client attempts to add a logically deleted employee to a team | The API rejects the request (REQ-38). |
| An admin or associated manager logically deletes a team | The API preserves the team as inactive. Associated managers can read only its identifier, name, and status and cannot change it; employees cannot access it. Admins can read the full record and restore it (REQ-27, REQ-28, REQ-29, REQ-30, REQ-45, REQ-48). |
| An admin restores a deleted employee or manager | The API reactivates the record and restores prior links only to active teams (REQ-43, REQ-44, REQ-46, REQ-47). |
| An admin restores an inactive team | The API reactivates the team and preserves its existing associations; access still follows employee and manager active states (REQ-45). |
| An admin or manager repeats an existing association request | The API returns success and keeps one association (REQ-49, REQ-50). |
| A request omits a required person field or team name | The API rejects the request; person records require name, email, and phone, and teams require a name (REQ-51, REQ-52). |
| A manager uses a token issued before logical deletion | The API rejects the next protected request made with that token (REQ-53). |
| A user submits invalid application-managed credentials | MSForm rejects token issuance (REQ-57). |
| The API returns an error to the React application | The API returns an HTTP status and a consistently structured JSON error body. React does not automatically retry mutations and retries reads only for errors classified as transient (REQ-54, REQ-55, REQ-58). |
| A manager renames, deletes, or changes associations on a team not associated with that manager | The API rejects the request (REQ-37). |
| A manager changes team membership or manager assignments | The API permits the action only for teams associated with the acting manager (REQ-17, REQ-18, REQ-22, REQ-23). |

## Instrumentation
- **OKR-1 — Functional acceptance:** 100% of agreed employee CRUD and team/permission acceptance scenarios pass before release. Measure: API acceptance test run report reviewed by the release owner (REQ-35).

## Seams
| Other system | Contract | Availability behavior |
|---|---|---|
| Internal React application | Consumes the API for admin and manager employee/team operations. | The API returns HTTP status codes and a consistent JSON error body. React does not automatically retry mutations and retries reads only for errors classified as transient; exact error fields and transient classification are set in the technical API contract (REQ-54, REQ-55, REQ-58). |

## Product specifics
### Initial administrator provisioning

The first admin is provisioned through SQL. MSForm validates application-managed credentials and issues tokens that identify the user's database record and carry the user's roles. An operational process supplies the initial admin credential. After logical manager deletion, the API rejects already-issued tokens on the next protected request. Token format, lifetime, credential provisioning mechanics, and immediate-invalidation implementation belong to technical design.

## Changes to the parent
None — this epic has no parent PRD.

## Chunky story slice map
### Story slices

| Story | Outcome | Journey |
|---|---|---|
| ST-1 — Admin manages people | Admin can create, read, update, logically delete, and restore employee and manager records while preserving the agreed access and membership behavior. | Admin provisions people and teams |
| ST-2 — Admin provisions teams | Admin can create, rename, restore, and logically delete teams, read full inactive team records, assign managers, and manage employee membership. | Admin provisions people and teams |
| ST-3 — Manager manages assigned teams | Manager can create, rename, and logically delete only associated teams, select active employees, manage membership and manager assignments, and receive the agreed error behavior. | Manager organizes an assigned team |

### 100% REQ Coverage Matrix

| Item | Story |
|---|---|
| REQ-01–REQ-11 | ST-1 |
| REQ-12–REQ-13, REQ-15–REQ-16, REQ-27–REQ-33, REQ-41 | ST-2 |
| REQ-14, REQ-17–REQ-30, REQ-37–REQ-38, REQ-40, REQ-42 | ST-3 |
| REQ-34, REQ-36, REQ-39 | ST-1 |
| REQ-35 (OKR-1) | ST-3 |
| REQ-43–REQ-44, REQ-46–REQ-47, REQ-51, REQ-53 | ST-1 |
| REQ-45, REQ-48–REQ-49, REQ-52 | ST-2 |
| REQ-50, REQ-54–REQ-55 | ST-3 |
| REQ-56–REQ-57 | ST-1 |
| REQ-58 | ST-3 |
| INV-1, INV-15–INV-17 | ST-1 |
| INV-2–INV-4, INV-6, INV-8, INV-12–INV-14, INV-18–INV-19 | ST-2 |
| INV-5, INV-7, INV-9, INV-11, INV-20 | ST-3 |
| INV-10 | ST-1 |

## Open questions
- **OQ-6 — API error details:** Owner: API/React technical design, name to be assigned. Needed before React integration. Which JSON error fields and HTTP status mapping form the consistent contract, and how does the API classify transient errors for safe read retries? The policy is settled: no automatic mutation retries, with retries limited to safe reads explicitly classified as transient.
