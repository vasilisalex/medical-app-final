package org.medical.resource;

import io.smallrye.jwt.build.Jwt;
import io.quarkus.runtime.LaunchMode;
import jakarta.annotation.security.PermitAll;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.time.Duration;
import java.util.Map;

/**
 * Dev/test helper to mint an audit_viewer JWT for Postman.
 * Disabled in production: returns 404.
 */
@Path("/dev/audit-token")
public class DevTokenResource {

    @GET
    @PermitAll
    @Produces(MediaType.APPLICATION_JSON)
    public Response token() {
        if (LaunchMode.current() == LaunchMode.NORMAL) {
            return Response.status(404).build();
        }
        String token = Jwt.claims()
                .subject("audit-admin")
                .issuer("medical-app")
                .groups("audit_viewer")
                .expiresIn(Duration.ofHours(2))
                .sign();
        return Response.ok(Map.of("token", token)).build();
    }
}

