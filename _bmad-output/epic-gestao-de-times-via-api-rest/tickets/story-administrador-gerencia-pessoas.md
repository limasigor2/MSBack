---
id: 1
type: story
title: "Administrador gerencia pessoas"
parent: epic-gestao-de-times-via-api-rest
covers: [REQ-01, REQ-02, REQ-03, REQ-04, REQ-05, REQ-06, REQ-07, REQ-08, REQ-09, REQ-10, REQ-11, REQ-34, REQ-36, REQ-39]
okrs: [OKR-1]
invariants: [INV-1, INV-10, INV-15, INV-16, INV-17]
context: ["pom.xml", "_bmad-output/epic-gestao-de-times-via-api-rest/epic-gestao-de-times-via-api-rest.md", "_bmad-output/epic-gestao-de-times-via-api-rest/prd-epic-gestao-de-times-via-api-rest/prd-epic-gestao-de-times-via-api-rest.md"]
after: []
refined: false
hitl: true
risk: high
---

# Administrador gerencia pessoas

## Description

Um administrador cria, consulta, atualiza e exclui logicamente funcionários e gerentes, preservando registros e removendo vínculos conforme as regras de acesso.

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
- **REQ-34 — Identify authenticated user:** WHEN the API receives an authenticated request, the API shall identify the user by database ID and roles in the authentication token.
- **REQ-36 — Restrict employee and manager writes:** IF a non-admin creates, updates, or deletes an employee or manager, THEN the API shall reject the request.
- **REQ-39 — Authorize by token role:** WHEN a user requests a protected action, the API shall authorize the action according to the user's role in the authentication token.

## Invariants & Boundaries

- Binding invariants: `INV-1` (logical employee deletion), `INV-10` (role-bearing identity), `INV-15` (deleted employee memberships), `INV-16` (deleted employee access), `INV-17` (logical manager deletion).
- Must not change: The story shall not restore deleted records or broaden profile access beyond the epic rules.

## Verification

| Case / ID | Input / Condition | Expected Observable Output | Check Method |
| --- | --- | --- | --- |
| REQ-01–REQ-03, REQ-07–REQ-09 | Authenticated admin creates and updates valid employee and manager records, then reads them. | API returns created, updated, and read records. | API acceptance tests |
| REQ-04–REQ-06 | Admin deletes an existing employee. | Employee record remains logically deleted and all memberships end; employee access is denied. | API acceptance tests |
| REQ-10–REQ-11 | Admin deletes an existing manager. | Manager record remains logically deleted and all team assignments end. | API acceptance tests |
| REQ-36 | Non-admin writes an employee or manager. | API rejects the write. | Negative API test |
| REQ-34, REQ-39 | Authenticated request carries database ID and role. | API resolves the identity and applies the role authorization. | Protected-endpoint API test |
| OQ-1, OQ-2 | SQL-provisioned admin and deleted-manager token behavior are decided. | Token setup and role revocation match the recorded decision. | Authentication integration test |

Verify: Run the API acceptance suite against seeded employees and managers, prove successful admin CRUD and logical deletion, and prove non-admin write rejection.

## References

- parent — _bmad-output/epic-gestao-de-times-via-api-rest/epic-gestao-de-times-via-api-rest.md

## Notes

- Unknown: OQ-1, OQ-2, OQ-3 and OQ-5 require decisions before implementation.
