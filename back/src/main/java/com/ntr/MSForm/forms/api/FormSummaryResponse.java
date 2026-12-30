package com.ntr.MSForm.forms.api;

import java.util.UUID;

public record FormSummaryResponse(UUID id, String title, String status) {
}
