package org.medical.resource;

import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.medical.dto.RegisterPatientDTO;
import org.medical.model.Patient;
import org.medical.service.PatientService;

import java.util.List;

@Path("/patients")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class PatientResource {

    @Inject
    PatientService service;

    /**
     * GET /patients
     * Επιστρέφει όλους τους ασθενείς από τη βάση.
     * Προσβάσιμο μόνο από χρήστες με ρόλο "doctor".
     */
    @GET
    @RolesAllowed("doctor")
    public List<org.medical.dto.PatientDTO> getAllPatients() { return service.toDTOs(service.listAll()); }

    /**
     * POST /patients
     * Δημιουργεί έναν νέο ασθενή βάσει των στοιχείων που στέλνει ο client.
     * Προστατεύεται και απαιτεί αυθεντικοποιημένο χρήστη με ρόλο "doctor".
     */
    @POST
    @Transactional
    @RolesAllowed("doctor")
    public Response register(@jakarta.validation.Valid RegisterPatientDTO dto) {
        Patient patient = service.register(dto);
        return Response.status(Response.Status.CREATED).entity(service.toDTO(patient)).build();
    }

    /**
     * PUT /patients/{id}
     * Ενημέρωση στοιχείων ασθενή.
     */
    @PUT
    @Path("/{id}")
    @Transactional
    @RolesAllowed("doctor")
    public Response updatePatient(@PathParam("id") Long id, @jakarta.validation.Valid RegisterPatientDTO dto) {
        Patient patient = service.update(id, dto);
        return Response.ok(service.toDTO(patient)).build();
    }

    /**
     * DELETE /patients/{id}
     * Διαγράφει έναν ασθενή από τη βάση με βάση το id.
     * Αν δεν βρεθεί, επιστρέφει 404.
     * Χρήση μόνο από γιατρούς.
     */
    @DELETE
    @Path("/{id}")
    @Transactional
    @RolesAllowed("doctor")
    public Response deletePatientById(@PathParam("id") Long id) {
        service.delete(id);
        return Response.noContent().build();
    }

    /**
     * GET /patients/search?amka=...
     * Αναζητά και επιστρέφει έναν ασθενή βάσει του AMKA.
     * Αν δεν βρεθεί, επιστρέφει 404.
     * Μόνο για γιατρούς με έγκυρο JWT token.
     */
    @GET
    @Path("/search")
    @RolesAllowed("doctor")
    public Response getPatientByAmka(@QueryParam("amka") String amka) {
        Patient patient = service.getByAmka(amka);
        return Response.ok(service.toDTO(patient)).build();
    }

    /**
     * GET /patients/{amka}
     * Επιστρέφει προφίλ ασθενή βάσει AMKA (READ profile) με audit καταγραφή.
     */
    @GET
    @Path("/{amka}")
    @RolesAllowed("doctor")
    public Response getPatientProfile(@PathParam("amka") String amka) {
        if (amka == null || amka.trim().isEmpty()) {
            throw org.medical.error.ApiException.badRequest("Απαιτείται AMKA");
        }
        Patient patient = service.getByAmka(amka);
        return Response.ok(service.toDTO(patient)).build();
    }

    /**
     * GET /patients/mine
     * Επιστρέφει ασθενείς για τους οποίους ο τρέχων γιατρός
     * έχει καταχωρήσει τουλάχιστον ένα ιατρικό περιστατικό.
     */
    @GET
    @Path("/mine")
    @RolesAllowed("doctor")
    public List<org.medical.dto.PatientDTO> getMyPatients() { return service.toDTOs(service.getMyPatients()); }

    /**
     * GET /patients/search-any?q=...
     * Επιστρέφει λίστα ασθενών που ταιριάζουν στο q:
     * - AMKA (ακριβές ή μερικό)
     * - ΑΦΜ (ακριβές ή μερικό)
     * - Όνομα / Επώνυμο (contains, case-insensitive)
     */
    @GET
    @Path("/search-any")
    @RolesAllowed("doctor")
    public List<org.medical.dto.PatientDTO> searchAny(@QueryParam("q") String q) { return service.toDTOs(service.searchAny(q)); }

    /**
     * GET /patients/search-adv?amka=&first=&last=
     * Συνδυαστική αναζήτηση με προαιρετικά κριτήρια.
     * - amka: ακριβές ταίριασμα
     * - first: ακριβές (case-insensitive)
     * - last: ακριβές (case-insensitive)
     * Επιστρέφει όσους ικανοποιούν όλα τα δοσμένα κριτήρια (AND).
     */
    @GET
    @Path("/search-adv")
    @RolesAllowed("doctor")
    public List<org.medical.dto.PatientDTO> searchAdvanced(@QueryParam("amka") String amka,
                                        @QueryParam("first") String first,
                                        @QueryParam("last") String last) {
        return service.toDTOs(service.searchAdvanced(amka, first, last));
    }
}
