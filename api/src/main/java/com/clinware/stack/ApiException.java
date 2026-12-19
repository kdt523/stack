package com.clinware.stack;

/** An expected API failure, rendered as {@code {"error": code, "message": message}}. */
public class ApiException extends RuntimeException {

    private final int status;
    private final String code;

    public ApiException(int status, String code, String message) {
        super(message);
        this.status = status;
        this.code = code;
    }

    public static ApiException invalidValue(String message) {
        return new ApiException(400, "INVALID_VALUE", message);
    }

    public static ApiException stackEmpty(String message) {
        return new ApiException(409, "STACK_EMPTY", message);
    }

    public int status() {
        return status;
    }

    public String code() {
        return code;
    }
}
