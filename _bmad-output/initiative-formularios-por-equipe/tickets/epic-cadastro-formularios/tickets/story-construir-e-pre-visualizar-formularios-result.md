---
title: "Construir e pré-visualizar formulários"
ticket: "story-construir-e-pre-visualizar-formularios"
status: built
interactive: false
review: "medium"
baseline_revision: "bcf43896a8c63fd18351b1363012705561f58d4e"
---

## Verification & AC Proof

| ID | Implementation | Executed Test / Command | Observed Result |
| --- | --- | --- | --- |
| E01-REQ-01 | `back/src/main/java/com/ntr/MSForm/forms/FormService.java` | `./mvnw test -q`; `FormApiIntegrationTests` | Manager access is persisted and team membership is checked for list/read/write. |
| E01-REQ-02 | `FormController.java`; `FormService.java` | `./mvnw test -q` | Active administrators can access form operations; `PeopleAdmin.tsx` exposes team navigation. |
| E01-REQ-03 | `TeamDetail.tsx`; `PeopleAdmin.tsx` | `npm run build` | Team detail exposes the form list entry for managers and administrators. |
| E01-REQ-04 | `FormEditor.tsx`; `createDocument()` | `npm run build` | New state starts with one section and one optional blank question. |
| E01-REQ-05 | `FormService.create()` | `FormApiIntegrationTests.createListReloadUpdateAndRejectStaleConditionalWrite` | First conditional save creates and lists the draft. |
| E01-REQ-06 | `FormService.toSummary()` | `FormApiIntegrationTests.createListReloadUpdateAndRejectStaleConditionalWrite` | Untitled drafts list as `Sem título`. |
| E01-REQ-07 | `FormEditor.tsx` | `npm run build` | Title is editable in the editor. |
| E01-REQ-08 | `FormEditor.tsx` | `npm run build` | Description is editable in the editor. |
| E01-REQ-09 | `FormEditor.tsx` | `npm run build` | Add/remove/reorder section controls are implemented. |
| E01-REQ-10 | `FormEditor.tsx` | `npm run build` | Add/remove/reorder question controls are implemented. |
| E01-REQ-11 | `FormEditor.tsx` | `npm run build` | Six question types are selectable. |
| E01-REQ-12 | `FormEditor.tsx` | `npm run build` | Required/optional state is editable. |
| E01-REQ-13 | `FormEditor.tsx` | `npm run build` | Choice alternatives are editable and reorderable. |
| E01-REQ-14 | `FormEditor.tsx` | `npm run build` | JPEG/PNG prompt image upload is implemented. |
| E01-REQ-15 | `FormEditor.tsx` | `npm run build` | Stars and severity have five editable labels. |
| E01-REQ-16 | `FormEditor.tsx` | `npm run build` | Severity starts with leve, menor, média, maior, extrema. |
| E01-REQ-17 | `saveDraft()`; `FormEditor.tsx` | `npm run build`; `FormApiIntegrationTests` | Saving is explicit and uses conditional HTTP PUT. |
| E01-REQ-18 | `FormEditor.tsx` preview | `npm run build` | Preview renders title, description, sections, questions and prompt images. |
| E01-REQ-19 | `FormEditor.tsx` preview | `npm run build` | Preview opens incomplete drafts and shows an explicit warning. |
| E01-REQ-28 | `FormEditor.tsx`; `FormService` errors | `npm run build`; `./mvnw test -q` | Save failures preserve editor state and expose retry/error messaging. |
| E01-REQ-36 | Story scenario | NOT VERIFIED | A 3–5 participant observed acceptance session was not run. |
| E01-REQ-37 | `FormService.create()` | `FormApiIntegrationTests` | Untitled drafts are accepted for first save. |
| E01-REQ-38 | `FormEditor.tsx` exit dialog | `npm run build` | Exit offers save, discard and continue editing. |
| E01-REQ-39 | `FormEditor.tsx` exit dialog | `npm run build` | Save failure keeps the exit dialog/editor in place. |
| E01-REQ-40 | `FormEditor.tsx`; `TeamDetail.tsx` | `npm run build` | Loading failures show explicit error state instead of empty data. |
| E01-REQ-41 | `FormEditor.tsx` | `npm run build` | Section/question/alternative controls include keyboard buttons and labels. |
| E01-REQ-46 | `FormEditor.tsx`; `FormService.validateImage()` | `npm run build`; `./mvnw test -q` | JPEG/PNG answer-image configuration and prompt validation are implemented. |
| E01-REQ-47 | `FormEditor.tsx` preview | `npm run build` | Multiple-choice preview uses checkboxes and allows multiple selections. |
| E01-REQ-48 | `FormService.create()` | `FormApiIntegrationTests` | Unsaved IDs do not create list records. |
| E01-REQ-50 | `FormEditor.tsx` | `npm run build` | Section removal is available. |
| E01-REQ-51 | `FormEditor.tsx` | `npm run build` | Section ordering controls are available. |
| E01-REQ-52 | `FormEditor.tsx` | `npm run build` | Question removal is available. |
| E01-REQ-53 | `FormEditor.tsx` | `npm run build` | Question ordering controls are available. |
| E01-REQ-54 | `FormEditor.tsx` | `npm run build` | Alternative ordering and removal controls are available. |
| E01-REQ-55 | `FormEditor.tsx` preview | `npm run build` | Preview reads local state and performs no save request. |
| E01-REQ-56 | `FormEditor.tsx` preview | `npm run build` | Preview contains no publish action or publish request. |
| E01-REQ-57 | `FormEditor.tsx`; `saveDraft()` | `npm run build` | Save errors retain data and expose a retry action. |
| E01-REQ-61 | `FormService.validateDocument()` | `FormApiIntegrationTests` | Incomplete documents can be saved. |
| E01-REQ-62 | `FormEditor.tsx` | `npm run build` | Unsaved state is indicated as pending. |
| E01-REQ-63 | `FormAccessException`; `FormEditor.tsx` | `./mvnw test -q`; `npm run build` | Out-of-scope access returns forbidden and UI reports unavailable team. |
| E01-REQ-64 | `FormDraft`, `FormDraftRepository`, `FormService` | `FormApiIntegrationTests` | Successful saves persist and reload draft content. |
| AD-2 | `V2__create_forms_and_drafts.sql`; `FormService.create/update` | `FormApiIntegrationTests` | Missing preconditions return 428, stale writes return 412, and active writes increment ETags. |
| INV-1 | `FormService.requireReadAccess/requireWriteAccess` | `./mvnw test -q` | Manager operations require active persisted role and active membership. |
| INV-3 | `FormService.requireReadAccess` | `./mvnw test -q` | Active administrators are allowed team form operations. |
| INV-8 | `FormService`, `FormEditor` | `npm run build`; `./mvnw test -q` | No publish operation or publication state is introduced. |
| OKR-1 | Story scenario | NOT VERIFIED | Browser acceptance with 3–5 participants was not run. |

## Review

Executed medium review with a focused fresh code-review pass, then a post-fix gap sweep and residual sweep.

- Resolved: invalid Flyway constraint; split document/ETag read transaction; new-draft dirty detection; malformed document structures; stale form-list refresh; prompt-image preview.
- Resolved residual: concurrent image-upload edit preservation; missing nested question arrays; stale form-list responses.
- Verdict: no related findings remain after fixes.
- Coverage gap: browser acceptance and live browser journey were not run locally; backend HTTP integration and frontend build/test suites passed.
