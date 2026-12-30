package com.ntr.MSForm.forms.api;

import java.util.UUID;

import tools.jackson.databind.JsonNode;

public record FormDraftResponse(UUID id, long teamId, String status, JsonNode document) {
}
