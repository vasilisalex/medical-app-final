package org.medical.resource;

import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.*;
import org.medical.model.Doctor;
import org.medical.dto.RegisterDoctorDTO;
import org.medical.dto.LoginDoctorDTO;
import org.medical.service.DoctorService;

import java.net.URI;
import java.util.Map;

import jakarta.annotation.security.PermitAll;
import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;

@Path("/doctors")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class DoctorResource {

    @Inject
    DoctorService doctorService;

    /** 
     * προσωρινο hello endpoint για να περασει το τεστ
     */
    @GET
    @Path("/hello")
    @PermitAll
    public Response hello() {
        return Response.ok("ok").build();
    }  

    /**
     * POST /doctors/register
     * Δημιουργει νεο γιατρο στην βαση.
     * Ελεγχει mismatch passwords και διπλοτυπα amka/email.
     * Επιστρεφει 201 Created με id, amka, email.
     */
    @POST
    @Path("/register")
    @Transactional
    @PermitAll
    public Response register(@jakarta.validation.Valid RegisterDoctorDTO dto) {
        Doctor doctor = doctorService.register(dto);
        URI location = URI.create("/doctors/" + doctor.id);
        return Response.created(location)
                .entity(Map.of(
                    "id",    doctor.id,
                    "amka",  doctor.amka,
                    "email", doctor.email
                ))
                .build();
    }

    /**
     * POST /doctors/login
     * Ελεγχει credentials και επιστρεφει JWT token.
     * 404 αν δεν βρεθει γιατρος, 401 αν λαθος password.
     */
    @POST
    @Path("/login")
    @Transactional
    @PermitAll
    public Response login(@jakarta.validation.Valid LoginDoctorDTO dto) {
        String token = doctorService.login(dto);

        // επιστροφη token στον client
        return Response.ok()
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .entity(Map.of("token", token))
                .build();
    }

    /**
     * GET /doctors/me
     * Επιστρέφει τα στοιχεία του συνδεδεμένου γιατρού από το JWT (subject=amka).
     */
    @GET
    @Path("/me")
    @RolesAllowed("doctor")
    public Response me() {
        Doctor d = doctorService.getCurrentDoctor();
        var dto = doctorService.toProfileDTO(d);
        return Response.ok(dto).build();
    }

    /**
     * PUT /doctors/me
     * Ενημέρωση προφίλ (firstName, lastName, email).
     */
    @PUT
    @Path("/me")
    @Transactional
    @RolesAllowed("doctor")
    public Response updateMe(@jakarta.validation.Valid org.medical.dto.UpdateDoctorDTO dto) {
        Doctor d = doctorService.updateMe(dto);
        var out = doctorService.toProfileDTO(d);
        return Response.ok(out).build();
    }

    /**
     * PUT /doctors/me/password
     * Αλλαγή κωδικού με έλεγχο τρέχοντος κωδικού.
     */
    @PUT
    @Path("/me/password")
    @Transactional
    @RolesAllowed("doctor")
    public Response changePassword(@jakarta.validation.Valid org.medical.dto.ChangePasswordDTO dto) {
        doctorService.changePassword(dto);
        return Response.noContent().build();
    }
}
