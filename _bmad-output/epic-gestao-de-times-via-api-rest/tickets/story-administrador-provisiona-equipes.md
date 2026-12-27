---
id: 2
type: story
title: "Administrador provisiona equipes"
parent: epic-gestao-de-times-via-api-rest
covers: [REQ-12, REQ-13, REQ-15, REQ-16, REQ-27, REQ-28, REQ-29, REQ-30, REQ-31, REQ-32, REQ-33, REQ-41]
okrs: [OKR-1]
invariants: [INV-2, INV-3, INV-4, INV-6, INV-8, INV-12, INV-13, INV-14, INV-18, INV-19]
context: ["pom.xml", "_bmad-output/epic-gestao-de-times-via-api-rest/epic-gestao-de-times-via-api-rest.md", "_bmad-output/epic-gestao-de-times-via-api-rest/prd-epic-gestao-de-times-via-api-rest/prd-epic-gestao-de-times-via-api-rest.md"]
after: [1]
refined: false
hitl: false
risk: high
---

# Administrador provisiona equipes

## Description

Um administrador cria e renomeia equipes, atribui gerentes, gerencia associações de funcionários e realiza exclusão lógica sem apagar registros.

## Requirements

- **REQ-12 — Create admin-owned team:** WHEN an admin creates a team, the API shall require assignment of one or more managers.
- **REQ-13 — Do not assign admin automatically:** WHEN an admin creates a team, the API shall not assign the admin to that team automatically.
- **REQ-15 — Admin adds employee to team:** WHEN an admin adds an employee to an active team, the API shall add that employee to the team.
- **REQ-16 — Admin removes employee from team:** WHEN an admin removes an employee from an active team, the API shall remove that employee from the team.
- **REQ-27 — Delete team logically:** WHEN an admin deletes a team, the API shall mark the team as inactive and preserve the team record.
- **REQ-28 — Read inactive team:** WHEN a manager associated with an inactive team requests that team, the API shall return only the team's identifier, name, and inactive status.
- **REQ-29 — Reject inactive team manager changes:** IF a team is inactive, THEN the API shall reject changes by its associated managers.
- **REQ-30 — Deny employee access to inactive team:** IF a team is inactive, THEN the API shall deny employee access to that team.
- **REQ-31 — Managerless team membership:** IF an active team has no active manager, THEN the API shall preserve employee membership.
- **REQ-32 — Managerless team access:** IF an active team has no active manager, THEN the API shall preserve employee access.
- **REQ-33 — Admin assigns replacement manager:** IF an active team has no active manager, THEN the API shall allow an admin to assign one or more managers to that team.
- **REQ-41 — Admin renames team:** WHEN an admin renames an active team, the API shall update the team name.

## Invariants & Boundaries

- Binding invariants: `INV-2` (multiple teams per manager), `INV-3` (multiple teams per employee), `INV-4` (multiple managers per team), `INV-6` (logical team deletion), `INV-8` (inactive team visibility), `INV-12` (inactive team mutations), `INV-13` (inactive team access), `INV-14` (admin membership), `INV-18` (managerless administration), `INV-19` (managerless continuity).
- Must not change: The story shall not allow an admin to be assigned to a team automatically or restore an inactive team without a recorded decision.

## Verification

| Case / ID | Input / Condition | Expected Observable Output | Check Method |
| --- | --- | --- | --- |
| REQ-12, REQ-13 | Admin creates a team and assigns one or more managers. | Team exists and the admin is not assigned as manager. | API acceptance test |
| REQ-15, REQ-16 | Admin adds and removes employees on active teams. | Membership changes and employee access follows the membership state. | API acceptance test |
| REQ-27–REQ-30 | Admin or associated manager logically deletes a team. | Team record remains inactive; managers see only basic data and cannot change it; employees lose access. | API acceptance test |
| REQ-31–REQ-33 | Active team loses its last active manager, then an admin assigns replacement managers. | Membership and access remain continuous and the admin can assign replacements. | API acceptance test |
| REQ-41 | Admin renames an active team. | Team name changes. | API acceptance test |
| OQ-3, OQ-4 | Restoration and inactive-team admin behavior are decided. | Implementation follows the recorded decision. | Product decision plus API test |

Verify: Run the API acceptance suite with one or more managers, add and remove employees, delete teams logically, verify inactive and managerless behavior, and confirm the admin rename path.

## References

- parent — _bmad-output/epic-gestao-de-times-via-api-rest/epic-gestao-de-times-via-api-rest.md

## Notes

- Unknown: OQ-3, OQ-4 and OQ-5 require decisions before implementation.
