package com.clinware.stack;

import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;

/**
 * REST API for the stack. The full contract (all endpoints, status codes and
 * JSON shapes) is in the README. Only two endpoints are stubbed here;
 * add the rest yourself.
 */
@Path("/api/stack")
@Produces(MediaType.APPLICATION_JSON)
@Consumes(MediaType.APPLICATION_JSON)
public class StackResource {

    private final MinStack stack = new MinStack();

    @GET
    public StackState state() {
        // TODO
        throw new UnsupportedOperationException("TODO");
    }

    @POST
    @Path("/push")
    public StackState push(PushRequest request) {
        // TODO
        throw new UnsupportedOperationException("TODO");
    }

    // TODO: pop, peek, min, clear (see README)
}
