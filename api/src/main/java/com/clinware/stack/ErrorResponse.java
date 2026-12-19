package com.clinware.stack;

/** Error body: {@code {"error": "STACK_EMPTY", "message": "..."}}. */
public record ErrorResponse(String error, String message) {
}
