package com.example.fx.exception;

import java.time.Instant;

public record ErrorResponse(String error, String message, Instant timestamp) {
}
