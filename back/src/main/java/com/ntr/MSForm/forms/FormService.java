package com.ntr.MSForm.forms;

import java.nio.charset.StandardCharsets;
import java.util.Base64;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import com.ntr.MSForm.people.Person;
import com.ntr.MSForm.people.PersonRepository;
import com.ntr.MSForm.people.PersonRole;
import com.ntr.MSForm.teams.Team;
import com.ntr.MSForm.teams.TeamMembershipRepository;
import com.ntr.MSForm.teams.TeamRepository;
import com.ntr.MSForm.forms.api.FormDocumentRequest;
import com.ntr.MSForm.forms.api.FormDraftResponse;
import com.ntr.MSForm.forms.api.FormSummaryResponse;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

@Service
public class FormService {

	private static final long MAX_IMAGE_BYTES = 1_048_576;

	private final TeamRepository teamRepository;
	private final TeamMembershipRepository membershipRepository;
	private final PersonRepository personRepository;
	private final FormRepository formRepository;
	private final FormDraftRepository draftRepository;
	private final ObjectMapper objectMapper;

	public FormService(
			TeamRepository teamRepository,
			TeamMembershipRepository membershipRepository,
			PersonRepository personRepository,
			FormRepository formRepository,
			FormDraftRepository draftRepository,
			ObjectMapper objectMapper) {
		this.teamRepository = teamRepository;
		this.membershipRepository = membershipRepository;
		this.personRepository = personRepository;
		this.formRepository = formRepository;
		this.draftRepository = draftRepository;
		this.objectMapper = objectMapper;
	}

	@Transactional(readOnly = true)
	public List<FormSummaryResponse> list(long teamId, long userId, List<String> roles) {
		Team team = teamRepository.findById(teamId).orElseThrow(FormAccessException::new);
		requireReadAccess(team, userId, roles);
		List<Form> forms = formRepository.findAllByTeam_Id(teamId);
		if (forms.isEmpty()) {
			return List.of();
		}
		Map<UUID, FormDraft> draftsByFormId = new HashMap<>();
		draftRepository.findAllByFormIdIn(forms.stream().map(Form::getId).toList())
				.forEach(draft -> draftsByFormId.put(draft.getFormId(), draft));
		return forms.stream()
				.map(form -> draftsByFormId.containsKey(form.getId())
						? toSummary(form, draftsByFormId.get(form.getId()))
						: null)
				.filter(java.util.Objects::nonNull)
				.toList();
	}

	@Transactional(readOnly = true)
	public DraftSnapshot get(
			long teamId,
			UUID formId,
			long userId,
			List<String> roles) {
		Team team = teamRepository.findById(teamId).orElseThrow(FormAccessException::new);
		requireReadAccess(team, userId, roles);
		Form form = formRepository.findById(formId).orElseThrow(FormNotFoundException::new);
		if (!form.getTeam().getId().equals(teamId)) {
			throw new FormNotFoundException();
		}
		FormDraft draft = draftRepository.findById(formId).orElseThrow(FormNotFoundException::new);
		return new DraftSnapshot(toResponse(form, draft), etag(draft));
	}

	public record DraftSnapshot(FormDraftResponse response, String etag) {}
	@Transactional
	public SaveResult create(
			long teamId,
			UUID formId,
			FormDocumentRequest request,
			String ifNoneMatch,
			long userId,
			List<String> roles) {
		if (!"*".equals(ifNoneMatch)) {
			throw new FormMissingPreconditionException("If-None-Match: * is required to create a draft.");
		}
		Team team = teamRepository.findLockedById(teamId).orElseThrow(FormAccessException::new);
		requireWriteAccess(team, userId, roles);
		validateDocument(request.document());
		if (formRepository.existsById(formId)) {
			throw new FormPreconditionException("The form id already exists.");
		}

		Form form = formRepository.save(new Form(formId, team));
		FormDraft draft = draftRepository.save(new FormDraft(form, toJson(request.document())));
		return new SaveResult(toResponse(form, draft), etag(draft), true);
	}

	@Transactional
	public SaveResult update(
			long teamId,
			UUID formId,
			FormDocumentRequest request,
			String ifMatch,
			long userId,
			List<String> roles) {
		if (ifMatch == null || ifMatch.isBlank()) {
			throw new FormMissingPreconditionException("If-Match is required to update a draft.");
		}
		Team team = teamRepository.findLockedById(teamId).orElseThrow(FormAccessException::new);
		requireWriteAccess(team, userId, roles);
		validateDocument(request.document());

		Form form = formRepository.findById(formId).orElseThrow(FormAccessException::new);
		if (!form.getTeam().getId().equals(teamId)) {
			throw new FormAccessException();
		}
		FormDraft draft = draftRepository.findLockedByFormId(formId)
				.orElseThrow(FormAccessException::new);
		if (!etag(draft).equals(ifMatch) || ifMatch.contains("*")) {
			throw new FormPreconditionException("The draft has changed since it was opened.");
		}

		draft.update(toJson(request.document()));
		draftRepository.save(draft);
		return new SaveResult(toResponse(form, draft), etag(draft), false);
	}

	public record SaveResult(FormDraftResponse response, String etag, boolean created) {
	}

	private FormSummaryResponse toSummary(Form form, FormDraft draft) {
		JsonNode document = parseDocument(draft.getDocument());
		String title = document != null && document.has("title") && document.get("title").isTextual()
				? document.get("title").asText()
				: "";
		if (title.trim().isEmpty()) {
			title = "Sem título";
		}
		return new FormSummaryResponse(form.getId(), title, "DRAFT");
	}

	private FormDraftResponse toResponse(Form form, FormDraft draft) {
		return new FormDraftResponse(
				form.getId(),
				form.getTeam().getId(),
				"DRAFT",
				parseDocument(draft.getDocument()));
	}

	private JsonNode parseDocument(String json) {
		try {
			return objectMapper.readTree(json);
		} catch (Exception exception) {
			throw new FormValidationException("The saved document is invalid.");
		}
	}

	private String toJson(JsonNode document) {
		try {
			return objectMapper.writeValueAsString(document);
		} catch (Exception exception) {
			throw new FormValidationException("The document could not be serialized.");
		}
	}

	private void validateDocument(JsonNode document) {
		if (document == null || !document.isObject()) {
			throw new FormValidationException("The document must be a JSON object.");
		}
		JsonNode sections = document.get("sections");
		if (sections != null && !sections.isArray()) {
			throw new FormValidationException("Sections must be an array.");
		}
		if (sections != null) {
			for (JsonNode section : sections) {
				if (!section.isObject()) {
					throw new FormValidationException("Each section must be a JSON object.");
				}
				JsonNode questions = section.get("questions");
				if (questions == null || !questions.isArray()) {
					throw new FormValidationException("Questions must be an array.");
				}
				if (questions != null) {
					validateQuestions(questions);
				}
			}
		}
	}

	private void validateQuestions(JsonNode questions) {
		for (JsonNode question : questions) {
			if (!question.isObject()) {
				throw new FormValidationException("Each question must be a JSON object.");
			}
			JsonNode type = question.get("type");
			if (type != null && type.isTextual()) {
				switch (type.asText()) {
					case "MULTIPLE_CHOICE", "SINGLE_CHOICE", "IMAGE", "STARS", "SEVERITY", "TEXT" -> {
					}
					default -> throw new FormValidationException("Unknown question type.");
				}
			}
			validateImage(question.get("promptImage"));
			validateImage(question.get("answerImage"));
		}
	}

	private void validateImage(JsonNode image) {
		if (image == null || image.isNull()) {
			return;
		}
		JsonNode mediaType = image.get("mediaType");
		JsonNode data = image.get("dataBase64");
		if (mediaType == null || data == null || !mediaType.isTextual() || !data.isTextual()) {
			throw new FormValidationException("The image is invalid.");
		}
		String declaredType = mediaType.asText();
		if (!"image/jpeg".equals(declaredType) && !"image/png".equals(declaredType)) {
			throw new FormValidationException("Only JPEG and PNG images are accepted.");
		}
		final byte[] bytes;
		try {
			bytes = Base64.getDecoder().decode(data.asText());
		} catch (IllegalArgumentException exception) {
			throw new FormValidationException("The image must be Base64 encoded.");
		}
		if (bytes.length > MAX_IMAGE_BYTES) {
			throw new FormValidationException("The image exceeds 1 MiB.");
		}
		if ("image/jpeg".equals(declaredType)
				&& (bytes.length < 3
					|| (bytes[0] & 0xff) != 0xff
					|| (bytes[1] & 0xff) != 0xd8
					|| (bytes[2] & 0xff) != 0xff)) {
			throw new FormValidationException("The image content is not JPEG.");
		}
		if ("image/png".equals(declaredType)
				&& (bytes.length < 8
					|| bytes[0] != (byte) 0x89
					|| bytes[1] != 0x50
					|| bytes[2] != 0x4e
					|| bytes[3] != 0x47
					|| bytes[4] != 0x0d
					|| bytes[5] != 0x0a
					|| bytes[6] != 0x1a
					|| bytes[7] != 0x0a)) {
			throw new FormValidationException("The image content is not PNG.");
		}
	}

	private void requireReadAccess(Team team, long userId, List<String> roles) {
		Person person = personRepository.findById(userId)
				.filter(Person::isActive)
				.orElseThrow(FormAccessException::new);
		if (roles != null && roles.contains("ADMIN") && person.getRole() == PersonRole.ADMIN) {
			return;
		}
		if (roles != null && roles.contains("MANAGER")
				&& person.getRole() == PersonRole.MANAGER
				&& membershipRepository.findByTeam_IdAndPerson_Id(team.getId(), userId)
						.map(membership -> membership.isActive())
						.orElse(false)) {
			return;
		}
		throw new FormAccessException();
	}

	private void requireWriteAccess(Team team, long userId, List<String> roles) {
		requireReadAccess(team, userId, roles);
		if (!team.isActive()) {
			throw new FormInactiveException();
		}
	}

	private static String etag(FormDraft draft) {
		return "\"" + draft.getRevision() + "\"";
	}
}
