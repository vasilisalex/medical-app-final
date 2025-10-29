package org.medical.resource;

import jakarta.annotation.security.RolesAllowed;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.*;
import org.medical.dto.CreateMedicalRecordDTO;
import org.medical.service.MedicalRecordService;


@Path("/medicalrecords")
@Consumes(MediaType.APPLICATION_JSON)
@Produces(MediaType.APPLICATION_JSON)
public class MedicalRecordResource {

    @Inject
    MedicalRecordService service;

    /**
     * POST /medicalrecords
     * Δημιουργεί νέο ιατρικό περιστατικό.
     */
    @POST
    @Transactional
    @RolesAllowed("doctor")
    public Response createRecord(@jakarta.validation.Valid CreateMedicalRecordDTO dto) {
        var record = service.create(dto);
        return Response.status(Response.Status.CREATED).entity(service.toDTO(record)).build();
    }

    /**
     * GET /medicalrecords/patient/{amka}
     * Επιστρέφει το ιατρικό ιστορικό ενός ασθενή βάσει AMKA.
     */
    @GET
    @Path("/patient/{amka}")
    @RolesAllowed("doctor")
    public Response getRecordsByPatient(@PathParam("amka") String amka) {
        var records = service.getByPatient(amka);
        return Response.ok(service.toDTOs(records)).build();
    }

    /**
     * GET /medicalrecords/{id}
     * Επιστρέφει μία εγγραφή ιστορικού βάσει id.
     */
    @GET
    @Path("/{id}")
    @RolesAllowed("doctor")
    public Response getRecordById(@PathParam("id") Long id) {
        var record = service.getById(id);
        return Response.ok(service.toDTO(record)).build();
    }

    /**
     * PUT /medicalrecords/{id}
     * Ενημέρωση υπάρχουσας εγγραφής.
     */
    @PUT
    @Path("/{id}")
    @Transactional
    @RolesAllowed("doctor")
    public Response updateRecord(@PathParam("id") Long id, @jakarta.validation.Valid CreateMedicalRecordDTO dto) {
        var record = service.update(id, dto);
        return Response.ok(service.toDTO(record)).build();
    }

    /**
     * DELETE /medicalrecords/{id}
     * Διαγραφή περιστατικού.
     */
    @DELETE
    @Path("/{id}")
    @Transactional
    @RolesAllowed("doctor")
    public Response deleteRecord(@PathParam("id") Long id) {
        service.delete(id);
        return Response.noContent().build();
    }
}
