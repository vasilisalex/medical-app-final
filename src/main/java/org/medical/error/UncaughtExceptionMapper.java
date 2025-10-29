package org.medical.error;

import jakarta.ws.rs.core.Context;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.core.UriInfo;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;

import java.util.Map;

/**
 * Catch‑all mapper to ensure we always return JSON for unexpected errors.
 */
@Provider
public class UncaughtExceptionMapper implements ExceptionMapper<Throwable> {
    @Context
    UriInfo uriInfo;

    @Override
    public Response toResponse(Throwable exception) {
        String path = uriInfo != null && uriInfo.getPath() != null ? uriInfo.getPath() : "";
        return Response.status(Response.Status.INTERNAL_SERVER_ERROR)
                .type(MediaType.APPLICATION_JSON)
                .entity(Map.of(
                        "error", "internal_error",
                        "code", "internal_error",
                        "message", "Internal server error",
                        "path", path
                ))
                .build();
    }
}

