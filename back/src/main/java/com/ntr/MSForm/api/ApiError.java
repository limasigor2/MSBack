package com.ntr.MSForm.api;

public record ApiError(int status, String error, String message) {
}
