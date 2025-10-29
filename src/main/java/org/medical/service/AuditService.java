package org.medical.service;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import io.quarkus.security.identity.SecurityIdentity;
import org.medical.model.AuditLog;
import org.medical.model.Doctor;

/**
 * service για καταγραφή ενεργειών σε AuditLog.
 */
@ApplicationScoped
public class AuditService {

    @Inject
    SecurityIdentity identity;

    /**
     * καταγραφει μία ενέργεια read/create/update/delete για συγκεκριμένο ασθενή ή εγγραφη.
     * ανακτα τον γιατρό από το jwt (subject = doctor.amka) και σώζει το id.
     * επιτρέπει null για patientAmka ή recordId όπου δεν υπάρχει.
     */
    @Transactional
    public void log(String action, String patientAmka, Long recordId) {
        persistLog(action, patientAmka, recordId, null);
    }

    /**
     * Καταγραφή ενεργειών όταν είναι ήδη γνωστό το entity του γιατρού.
     */
    @Transactional
    public void log(String action, String patientAmka, Long recordId, Doctor doctor) {
        persistLog(action, patientAmka, recordId, doctor);
    }

    /**
     * Καταγραφή ενεργειών που σχετίζονται αποκλειστικά με γιατρό (π.χ. login, αλλαγή προφίλ).
     */
    @Transactional
    public void logDoctor(String action, Doctor doctor) {
        persistLog(action, null, null, doctor);
    }

    private void persistLog(String action, String patientAmka, Long recordId, Doctor explicitDoctor) {
        Doctor doctor = explicitDoctor;
        if (doctor == null) {
            String doctorAmka = identity != null && identity.getPrincipal() != null
                    ? identity.getPrincipal().getName() : null;
            if (doctorAmka != null && !doctorAmka.isBlank()) {
                doctor = Doctor.find("amka", doctorAmka).firstResult();
            }
        }

        AuditLog log = new AuditLog();
        log.action = action;
        log.patientAmka = patientAmka;
        log.recordId = recordId;
        log.doctorId = doctor != null ? doctor.id : null;
        log.at = java.time.LocalDateTime.now();
        log.persist();
    }
}
