---
id: 2
type: story
title: "Administrador provisiona equipes"
parent: epic-gestao-de-times-via-api-rest
covers: [REQ-12, REQ-13, REQ-15, REQ-16, REQ-27, REQ-28, REQ-29, REQ-30, REQ-31, REQ-32, REQ-33, REQ-41, REQ-45, REQ-48, REQ-49, REQ-52]
okrs: [OKR-1]
invariants: [INV-2, INV-3, INV-4, INV-6, INV-8, INV-12, INV-13, INV-14, INV-18, INV-19]
context: ["_bmad-output/epic-gestao-de-times-via-api-rest/epic-gestao-de-times-via-api-rest.md", "_bmad-output/epic-gestao-de-times-via-api-rest/prd-epic-gestao-de-times-via-api-rest/prd-epic-gestao-de-times-via-api-rest.md"]
after: [1]
refined: true
hitl: false
risk: high
---

# Administrador provisiona equipes

## Description

Um administrador administra equipes pela API: cria, consulta, renomeia, restaura e exclui logicamente equipes, associa gerentes e funcionários e mantém a continuidade de acesso quando uma equipe ativa fica sem gerente.

## Requirements

- **Team creation (REQ-12):** WHEN an admin creates a team with one or more selected managers, the API shall create the team with those managers associated.
- **Require a manager (REQ-12):** IF an admin creates a team without selecting a manager, THEN the API shall reject the creation.
- **No automatic admin assignment (REQ-13):** WHEN an admin creates a team, the API shall not associate the admin automatically.
- **Team name required (REQ-52):** IF an admin creates or renames a team without a name, THEN the API shall reject the operation.
- **Admin adds employee (REQ-15, INV-14):** WHEN an admin adds an employee to an active team, the API shall associate that employee with the team.
- **Admin removes employee (REQ-16, INV-14):** WHEN an admin removes an employee from an active team, the API shall remove that employee's team association.
- **Employee multi-team membership (INV-3):** WHEN an admin associates an active employee with more than one team, the API shall preserve each team association.
- **Manager multi-team membership (INV-2):** WHEN an admin associates a manager with more than one team, the API shall preserve each team association.
- **Multiple managers per team (REQ-12, INV-4):** WHEN an admin creates a team with multiple managers, the API shall preserve each selected manager association.
- **Managerless team membership (REQ-31, INV-19):** IF an active team has no active manager, THEN the API shall preserve employee membership.
- **Managerless team access (REQ-32, INV-19):** IF an active team has no active manager, THEN the API shall preserve employee access.
- **Assign replacement managers (REQ-33, INV-18):** IF an active team has no active manager, THEN the API shall allow an admin to assign one or more managers.
- **Admin team rename (REQ-41, REQ-52):** WHEN an admin renames an active team with a name, the API shall update the team name.
- **Logical team deletion (REQ-27, INV-6):** WHEN an admin logically deletes an active team, the API shall mark the team as inactive.
- **Preserve deleted team (REQ-27, INV-6):** IF an admin logically deletes a team, THEN the API shall preserve the team record.
- **Associated manager inactive-team read (REQ-28, INV-8):** WHEN a manager associated with an inactive team requests it, the API shall return only its identifier, name, and inactive status.
- **Reject inactive-team writes (REQ-29, INV-12):** IF an associated manager attempts to rename, delete, or change associations on an inactive team, THEN the API shall reject the operation.
- **Deny employee inactive-team access (REQ-30, INV-13):** IF an employee requests access to an inactive team, THEN the API shall deny access.
- **Restore team (REQ-45):** WHEN an admin restores an inactive team, the API shall mark the team as active.
- **Preserve team associations on restore (REQ-45):** WHEN an admin restores an inactive team, the API shall preserve its existing associations.
- **Restored-team access (REQ-45):** WHEN an admin restores an inactive team, the API shall allow access only according to the active status of its associated employees and managers.
- **Admin reads inactive team (REQ-48):** WHEN an admin requests an inactive team, the API shall return the full team record, including its associations.
- **Duplicate association succeeds (REQ-49):** WHEN an admin repeats an existing employee-team or manager-team association request, the API shall return success.
- **Duplicate association remains unique (REQ-49):** IF an admin repeats an existing association request, THEN the API shall preserve one association.

## Invariants & Boundaries

- Binding invariants: `INV-2` (manager multi-team membership), `INV-3` (employee multi-team membership), `INV-4` (multiple managers per team), `INV-6` (logical team deletion), `INV-8` (inactive team visibility), `INV-12` (inactive team mutation), `INV-13` (inactive team access), `INV-14` (admin membership), `INV-18` (managerless administration), `INV-19` (managerless continuity).
- Must not change: A team without an active manager remains active; employee membership and access continue until their own team membership or active state changes.

## Verification

| Case / ID | Input / Condition | Expected Observable Output | Check Method |
| --- | --- | --- | --- |
| REQ-12, REQ-13, REQ-52 | Admin creates a named team with multiple managers; also tries creation without a manager and rename without a name. | Selected managers are associated, admin is not auto-associated, and invalid requests are rejected. | API acceptance and validation tests |
| INV-2–INV-4 | Admin creates multiple teams with a shared employee and manager, and a team with multiple managers. | Every requested team/person association is preserved. | API acceptance tests |
| REQ-15–REQ-16, INV-14 | Admin adds and removes employees on active teams. | Only the requested membership changes. | API acceptance tests |
| REQ-31–REQ-33, INV-18–INV-19 | An active team has no active manager; an admin assigns replacement managers. | Existing employee membership and access continue, and replacement managers become associated. | API acceptance tests |
| REQ-27–REQ-30, INV-6, INV-8, INV-12–INV-13 | Admin logically deletes a team; an associated manager and an employee then request or change it. | The record remains inactive; manager sees only identifier, name, and status and cannot change it; employee access is denied. | API acceptance and negative tests |
| REQ-41, REQ-52 | Admin renames an active team with a name. | The team name changes. | API acceptance test |
| REQ-45, REQ-48 | Admin reads and restores an inactive team with existing associations. | Admin sees the full record; restore reactivates the team and preserves associations, while access still follows associated users' active status. | API acceptance tests |
| REQ-49 | Admin repeats existing employee-team and manager-team association requests. | Each request succeeds and only one association remains. | API acceptance test |
| (OKR-1) | Before release, run the agreed employee CRUD and team/permission acceptance scenarios. | The API acceptance report shows 100% pass and is reviewed by the release owner. | Release acceptance report |

Verify: Run the API acceptance suite with active and inactive teams, multiple managers, and employee memberships. Check create, rename, delete, restore, membership, managerless continuity, inactive-team restrictions, and duplicate association behavior.

## References

- parent — _bmad-output/epic-gestao-de-times-via-api-rest/epic-gestao-de-times-via-api-rest.md, Requirements; Invariants; Story Coverage Matrix
- prd — _bmad-output/epic-gestao-de-times-via-api-rest/prd-epic-gestao-de-times-via-api-rest/prd-epic-gestao-de-times-via-api-rest.md, Rules, edge cases and failure modes; Chunky story slice map

## Notes

- Risk: High — incorrect team state or membership handling can expose team data or leave access active after a change.
- Independent check: verify every team endpoint enforces the active/inactive team and membership rules, not only the paths covered by the acceptance cases.
