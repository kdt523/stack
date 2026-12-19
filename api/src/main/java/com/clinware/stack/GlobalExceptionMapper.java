package com.clinware.stack;

import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import org.jboss.logging.Logger;

/** Converts exceptions into the JSON error shape described in the README. */
@Provider
public class GlobalExceptionMapper implements ExceptionMapper<Exception> {

    private static final Logger LOG = Logger.getLogger(GlobalExceptionMapper.class);

    @Override
    public Response toResponse(Exception e) {
        if (e instanceof ApiException api) {
            return error(api.status(), api.code(), api.getMessage());
        }
        int status = e instanceof WebApplicationException web ? web.getResponse().getStatus() : 500;
        if (status == 400) {
            // Malformed JSON. Only push reads a body, so this is always a bad value.
            return invalidBody();
        }
        if (status != 500) {
            // 404, 405, 415 ... keep the framework's status instead of turning it into a 500.
            return error(status, "HTTP_" + status, e.getMessage());
        }
        LOG.error("Request failed", e);
        return error(500, "INTERNAL_ERROR", "Something went wrong");
    }

    static Response invalidBody() {
        return error(400, "INVALID_VALUE", "Request body must be a JSON object like {\"value\": \"42\"}");
    }

    static Response error(int status, String code, String message) {
        return Response.status(status)
                .type(MediaType.APPLICATION_JSON)
                .entity(new ErrorResponse(code, message))
                .build();
    }
}
