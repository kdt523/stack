package com.clinware.stack;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

/**
 * REST API for the stack. The full contract (all endpoints, status codes and
 * JSON shapes) is in the README.
 *
 * One stack is shared by all requests, so the resource is a single application-scoped
 * instance and every operation (including building the response snapshot) runs while
 * holding {@code lock}. That makes each request atomic: e.g. pop's "popped" value and
 * its "state" always belong together.
 */
@ApplicationScoped
@Path("/api/stack")
@Produces(MediaType.APPLICATION_JSON)
public class StackResource {

    private final Object lock = new Object();
    private MinStack stack = new MinStack();

    @GET
    public StackState state() {
        synchronized (lock) {
            return StackState.of(stack);
        }
    }

    @POST
    @Path("/push")
    @Consumes(MediaType.APPLICATION_JSON) // only push has a body; pop/clear must not demand a Content-Type
    public StackState push(PushRequest request) {
        if (request == null || request.value == null || request.value.isNull()) {
            throw ApiException.invalidValue("Missing \"value\"");
        }
        if (!request.value.isTextual()) {
            throw ApiException.invalidValue("\"value\" must be a JSON string, e.g. \"42\"");
        }
        long value = StackValues.parse(request.value.textValue());
        synchronized (lock) {
            stack.push(value);
            return StackState.of(stack);
        }
    }

    @POST
    @Path("/pop")
    public PopResponse pop() {
        synchronized (lock) {
            requireNotEmpty("pop");
            long popped = stack.pop();
            return new PopResponse(Long.toString(popped), StackState.of(stack));
        }
    }

    @GET
    @Path("/peek")
    public ValueResponse peek() {
        synchronized (lock) {
            requireNotEmpty("peek");
            return new ValueResponse(Long.toString(stack.peek()));
        }
    }

    @GET
    @Path("/min")
    public ValueResponse min() {
        synchronized (lock) {
            requireNotEmpty("read the minimum");
            return new ValueResponse(Long.toString(stack.min()));
        }
    }

    @DELETE
    public StackState clear() {
        synchronized (lock) {
            stack = new MinStack();
            return StackState.of(stack);
        }
    }

    private void requireNotEmpty(String action) {
        if (stack.isEmpty()) {
            throw ApiException.stackEmpty("Cannot " + action + ": the stack is empty");
        }
    }

    public record PopResponse(String popped, StackState state) {
    }

    public record ValueResponse(String value) {
    }
}
