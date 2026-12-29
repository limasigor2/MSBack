---
id: 1
type: story
title: "Administrador gerencia pessoas"
parent: epic-gestao-de-times-via-api-rest
covers: [REQ-01, REQ-02, REQ-03, REQ-04, REQ-05, REQ-06, REQ-07, REQ-08, REQ-09, REQ-10, REQ-11, REQ-34, REQ-36, REQ-39, REQ-43, REQ-44, REQ-46, REQ-47, REQ-51, REQ-53, REQ-56, REQ-57]
okrs: [OKR-1]
invariants: [INV-1, INV-10, INV-15, INV-16, INV-17]
context: ["_bmad-output/epic-gestao-de-times-via-api-rest/epic-gestao-de-times-via-api-rest.md", "_bmad-output/epic-gestao-de-times-via-api-rest/prd-epic-gestao-de-times-via-api-rest/prd-epic-gestao-de-times-via-api-rest.md"]
after: []
refined: true
hitl: true
risk: high
---

# Administrador gerencia pessoas

## Description

Um administrador administra funcionários e gerentes pela API. Uma pessoa responsável provisiona a credencial inicial do administrador pelo processo operacional controlado. O administrador autentica-se no MSForm, gerencia os registros e restaura somente vínculos anteriores com equipes ativas.

## Requirements

- **Employee creation (REQ-01, REQ-51):** WHEN an admin creates an employee with a name, email address, and phone number, the API shall persist the employee record.
- **Employee read (REQ-02):** WHEN an admin requests an employee record, the API shall return that employee record.
- **Employee update (REQ-03, REQ-51):** WHEN an admin updates an employee with a name, email address, and phone number, the API shall persist those changes.
- **Manager creation (REQ-07, REQ-51):** WHEN an admin creates a manager with a name, email address, and phone number, the API shall persist the manager record.
- **Manager read (REQ-08):** WHEN an admin requests a manager record, the API shall return that manager record.
- **Manager update (REQ-09, REQ-51):** WHEN an admin updates a manager with a name, email address, and phone number, the API shall persist those changes.
- **Authenticated identity (REQ-34):** WHEN the API receives an authenticated request, the API shall identify the user by database ID and roles in the token.
- **Admin authorization (REQ-36, REQ-39):** IF a non-admin creates, updates, or deletes an employee or manager, THEN the API shall reject the request.
- **Employee logical deletion (REQ-04):** WHEN an admin logically deletes an employee, the API shall mark the employee as deleted and preserve the record.
- **Employee membership removal (REQ-05):** IF an employee is logically deleted, THEN the API shall remove all of that employee's team memberships.
- **Deleted employee access (REQ-06):** IF an employee is logically deleted, THEN the API shall deny that employee access.
- **Manager logical deletion (REQ-10):** WHEN an admin logically deletes a manager, the API shall mark the manager as deleted and preserve the record.
- **Manager assignment removal (REQ-11):** IF a manager is logically deleted, THEN the API shall remove all of that manager's team assignments.
- **Deleted manager token (REQ-53):** IF an admin logically deletes a manager, THEN the API shall reject that manager's already-issued token on the next protected request.
- **Employee reactivation (REQ-43):** WHEN an admin restores an employee, the API shall mark the employee as active.
- **Employee membership restoration (REQ-46):** WHEN an admin restores an employee, the API shall restore prior memberships only for active teams.
- **Manager reactivation (REQ-44):** WHEN an admin restores a manager, the API shall mark the manager as active.
- **Manager assignment restoration (REQ-47):** WHEN an admin restores a manager, the API shall restore prior assignments only for active teams.
- **Admin sign-in (REQ-56):** WHEN the SQL-provisioned admin submits valid application-managed credentials, MSForm shall issue a token containing the admin's database ID and roles.
- **Invalid sign-in (REQ-57):** IF a user submits invalid application-managed credentials, THEN MSForm shall reject token issuance.

## Invariants & Boundaries

- Binding invariants: `INV-1` (logical employee deletion), `INV-10` (role-bearing identity), `INV-15` (deleted employee memberships), `INV-16` (deleted employee access), `INV-17` (logical manager deletion).
- Must not change: The story shall restore prior links only when the related team is active and shall not broaden profile access beyond the epic rules.

## Verification

| Case / ID | Input / Condition | Expected Observable Output | Check Method |
| --- | --- | --- | --- |
| REQ-01–REQ-03, REQ-07–REQ-09 | Authenticated admin creates and updates valid employee and manager records, then reads them. | Subsequent reads show the persisted field values. | API acceptance tests |
| REQ-02, REQ-08 | Authenticated admin requests a newly created employee and manager record. | Each read returns the stored database record and role. | Employee and manager read API tests |
| REQ-04–REQ-06 | Admin deletes an existing employee. | Employee record remains logically deleted and all memberships end; employee access is denied. | API acceptance tests |
| REQ-10–REQ-11 | Admin deletes an existing manager. | Manager record remains logically deleted and all team assignments end. | API acceptance tests |
| REQ-36 | Non-admin writes an employee or manager. | API rejects the write. | Negative API test |
| REQ-34, REQ-39 | Authenticated admin and non-admin tokens access protected employee/manager operations. | API identifies each user by token ID and roles, and rejects non-admin writes. | Protected-endpoint API tests |
| REQ-43–REQ-44, REQ-46–REQ-47 | Admin restores deleted employee and manager records. | Records become active and only prior links to active teams return. | API acceptance tests |
| REQ-51 | Admin creates or updates an employee or manager with missing or invalid person fields. | Missing or blank name, invalid email, and missing or blank phone are rejected; valid name, email, and phone are accepted for both roles. | Employee and manager validation API tests |
| REQ-53 | Admin deletes a manager, then the manager uses an existing token. | The next protected request is rejected. | Authentication integration test |
| REQ-56–REQ-57 | Initially provisioned admin signs in with valid credentials; an invalid credential is submitted. | MSForm issues a role-bearing token only for valid credentials. | Authentication integration test |
| (OKR-1) | Before release, run the agreed employee CRUD and team/permission acceptance scenarios. | The API acceptance report shows 100% pass and is reviewed by the release owner. | Release acceptance report |

Verify: Run the API acceptance suite with seeded admin, employee, and manager records. Prove valid and invalid sign-in, administrative CRUD including separate employee and manager reads, deletion and restoration, required-field validation for both roles, and rejection of non-admin writes.

## References

- parent — _bmad-output/epic-gestao-de-times-via-api-rest/epic-gestao-de-times-via-api-rest.md, Requirements; Invariants
- prd — _bmad-output/epic-gestao-de-times-via-api-rest/prd-epic-gestao-de-times-via-api-rest/prd-epic-gestao-de-times-via-api-rest.md, Initial administrator provisioning

## Notes

- Risk: High — an authorization or deletion failure can expose records or retain access after revocation.
- Independent check: verify that every protected route rejects a manager token issued before that manager's logical deletion.
- Technical contract: duplicate employee or manager email currently maps to a database conflict response with HTTP 409; this implementation detail does not add or change a PRD requirement.
