package com.ntr.MSForm.forms.api;

import java.net.URI;
import java.util.List;
import java.util.UUID;

import com.ntr.MSForm.forms.FormService;
import com.ntr.MSForm.forms.FormPreconditionException;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/teams/{teamId}/forms")
public class FormController {

	private final FormService formService;

	public FormController(FormService formService) {
		this.formService = formService;
	}

	@GetMapping
	public List<FormSummaryResponse> list(
			@PathVariable long teamId,
			@AuthenticationPrincipal Jwt jwt) {
		return formService.list(teamId, userId(jwt), roles(jwt));
	}

	@GetMapping("/{formId}/draft")
	public ResponseEntity<FormDraftResponse> get(
			@PathVariable long teamId,
			@PathVariable UUID formId,
			@AuthenticationPrincipal Jwt jwt) {
		FormService.DraftSnapshot snapshot = formService.get(teamId, formId, userId(jwt), roles(jwt));
		return ResponseEntity.ok()
				.header(HttpHeaders.ETAG, snapshot.etag())
				.body(snapshot.response());
	}

	@PutMapping("/{formId}/draft")
	public ResponseEntity<FormDraftResponse> save(
			@PathVariable long teamId,
			@PathVariable UUID formId,
			@RequestHeader(value = HttpHeaders.IF_NONE_MATCH, required = false) String ifNoneMatch,
			@RequestHeader(value = HttpHeaders.IF_MATCH, required = false) String ifMatch,
			@Valid @RequestBody FormDocumentRequest request,
			@AuthenticationPrincipal Jwt jwt) {
		if (ifNoneMatch != null && ifMatch != null) {
			throw new FormPreconditionException("Use only one conditional header.");
		}
		FormService.SaveResult result;
		if (ifNoneMatch != null) {
			result = formService.create(
					teamId, formId, request, ifNoneMatch, userId(jwt), roles(jwt));
		} else {
			result = formService.update(
					teamId, formId, request, ifMatch, userId(jwt), roles(jwt));
		}
		ResponseEntity.BodyBuilder response = result.created()
				? ResponseEntity.created(URI.create("/api/teams/" + teamId + "/forms/" + formId + "/draft"))
				: ResponseEntity.ok();
		return response.header(HttpHeaders.ETAG, result.etag()).body(result.response());
	}

	private static long userId(Jwt jwt) {
		return Long.parseLong(jwt.getSubject());
	}

	private static List<String> roles(Jwt jwt) {
		return jwt.getClaimAsStringList("roles");
	}
}
