package com.ntr.MSForm.auth.api;

public record TokenResponse(String accessToken, String tokenType, long expiresIn) {
}
