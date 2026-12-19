package com.clinware.stack;

import com.fasterxml.jackson.databind.exc.MismatchedInputException;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

/**
 * Valid JSON of the wrong shape (e.g. {@code "42"} or {@code []} as the push body).
 * Quarkus ships its own mapper for this exception that returns an empty 400, so we
 * override it to keep the README's error shape.
 */
@Provider
public class MismatchedInputMapper implements ExceptionMapper<MismatchedInputException> {

    @Override
    public Response toResponse(MismatchedInputException e) {
        return GlobalExceptionMapper.invalidBody();
    }
}
