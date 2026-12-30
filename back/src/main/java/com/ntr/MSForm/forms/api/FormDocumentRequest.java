package com.ntr.MSForm.forms.api;

import tools.jackson.databind.JsonNode;

public record FormDocumentRequest(JsonNode document) {
}
