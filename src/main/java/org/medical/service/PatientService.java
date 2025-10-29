package org.medical.service;

import io.quarkus.security.identity.SecurityIdentity;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.medical.dto.RegisterPatientDTO;
import org.medical.model.Doctor;
import org.medical.model.MedicalRecord;
import org.medical.model.Patient;
import org.medical.dto.PatientDTO;

import java.util.List;

@ApplicationScoped
public class PatientService {

    @Inject
    SecurityIdentity identity;

    @Inject
    AuditService audit;

    public List<Patient> listAll() {
        List<Patient> patients = Patient.listAll();
        audit.log("READ_PATIENT_LIST", null, null, requireCurrentDoctor());
        return patients;
    }

    @Transactional
    public Patient register(RegisterPatientDTO dto) {
        // Προληπτικός έλεγχος μοναδικότητας ώστε να επιστρέφουμε καθαρό 409 αντί για 500
        boolean exists = Patient.find("amka", dto.amka).count() > 0;
        if (exists) {
            throw org.medical.error.ApiException.conflict("Το AMKA χρησιμοποιείται ήδη από άλλον ασθενή");
        }
        String doctorAmka = identity.getPrincipal().getName();
        Doctor creator = Doctor.find("amka", doctorAmka).firstResult();
        Patient patient = new Patient();
        patient.amka = dto.amka;
        patient.firstName = dto.firstName;
        patient.lastName = dto.lastName;
        patient.dateOfBirth = dto.dateOfBirth;
        patient.phone = dto.phone;
        patient.email = dto.email;
        patient.afm = dto.afm;
        patient.idNumber = dto.idNumber;
        patient.insuranceType = dto.insuranceType;
        patient.addressStreet = dto.addressStreet;
        patient.addressCity = dto.addressCity;
        patient.addressPostalCode = dto.addressPostalCode;
        patient.createdAt = java.time.LocalDateTime.now();
        patient.updatedAt = patient.createdAt;
        patient.createdBy = creator;
        patient.persist();
        audit.log("CREATE_PATIENT", patient.amka, null, creator);
        return patient;
    }

    @Transactional
    public Patient update(Long id, RegisterPatientDTO dto) {
        Patient patient = Patient.findById(id);
        if (patient == null) {
            throw org.medical.error.ApiException.notFound("Δεν βρέθηκε ασθενής με id " + id);
        }
        if (!patient.amka.equals(dto.amka)) {
            boolean exists = Patient.find("amka", dto.amka).count() > 0;
            if (exists) {
                throw org.medical.error.ApiException.conflict("Το AMKA χρησιμοποιείται ήδη από άλλον ασθενή");
            }
        }
        patient.amka = dto.amka;
        patient.firstName = dto.firstName;
        patient.lastName = dto.lastName;
        patient.dateOfBirth = dto.dateOfBirth;
        patient.phone = dto.phone;
        patient.email = dto.email;
        patient.afm = dto.afm;
        patient.idNumber = dto.idNumber;
        patient.insuranceType = dto.insuranceType;
        patient.addressStreet = dto.addressStreet;
        patient.addressCity = dto.addressCity;
        patient.addressPostalCode = dto.addressPostalCode;
        patient.updatedAt = java.time.LocalDateTime.now();
        audit.log("UPDATE_PATIENT", patient.amka, null, requireCurrentDoctor());
        return patient;
    }

    @Transactional
    public void delete(Long id) {
        Patient patient = Patient.findById(id);
        if (patient == null) {
            throw org.medical.error.ApiException.notFound("Δεν βρέθηκε ασθενής με id " + id);
        }
        MedicalRecord.delete("patient.id", id);
        Patient.deleteById(id);
        audit.log("DELETE_PATIENT", patient.amka, null, requireCurrentDoctor());
    }

    public Patient getByAmka(String amka) {
        Patient patient = Patient.find("amka", amka.trim()).firstResult();
        if (patient == null) {
            throw org.medical.error.ApiException.notFound("Δεν βρέθηκε ασθενής με AMKA: " + amka);
        }
        // Καταγραφή ανάγνωσης προφίλ ασθενή
        audit.log("READ_PATIENT_PROFILE", patient.amka, null, requireCurrentDoctor());
        return patient;
    }

    public List<Patient> getMyPatients() {
        String doctorAmka = identity.getPrincipal().getName();
        List<Patient> patients = Patient.list("id in (select distinct m.patient.id from MedicalRecord m where m.doctor.amka = ?1)", doctorAmka);
        audit.log("READ_MY_PATIENTS", null, null, requireCurrentDoctor());
        return patients;
    }

    public List<Patient> searchAny(String q) {
        if (q == null) return java.util.Collections.emptyList();
        String term = q.trim();
        if (term.isEmpty()) return java.util.Collections.emptyList();
        String upper = term.toUpperCase(java.util.Locale.ROOT);
        String likeDigits = "%" + term + "%";
        List<Patient> patients = Patient.list(
                "upper(firstName) = ?1 or upper(lastName) = ?1 or amka like ?2",
                upper, likeDigits
        );
        audit.log("SEARCH_PATIENT_ANY", null, null, requireCurrentDoctor());
        return patients;
    }

    public List<Patient> searchAdvanced(String amka,
                                        String first,
                                        String last) {
        boolean hasAmka = amka != null && !amka.trim().isEmpty();
        boolean hasFirst = first != null && !first.trim().isEmpty();
        boolean hasLast = last != null && !last.trim().isEmpty();
        if (!hasAmka && !hasFirst && !hasLast) return java.util.Collections.emptyList();

        StringBuilder q = new StringBuilder();
        java.util.List<Object> params = new java.util.ArrayList<>();
        boolean whereAdded = false;
        if (hasAmka) {
            q.append(whereAdded ? " and " : "");
            q.append("amka = ?1");
            params.add(amka.trim());
            whereAdded = true;
        }
        if (hasFirst) {
            q.append(whereAdded ? " and " : "");
            q.append("upper(firstName) = ?" + (params.size()+1));
            params.add(first.trim().toUpperCase(java.util.Locale.ROOT));
            whereAdded = true;
        }
        if (hasLast) {
            q.append(whereAdded ? " and " : "");
            q.append("upper(lastName) = ?" + (params.size()+1));
            params.add(last.trim().toUpperCase(java.util.Locale.ROOT));
        }

        String jpql = q.toString();
        List<Patient> patients = Patient.list(jpql, params.toArray());
        audit.log("SEARCH_PATIENT_ADV", null, null, requireCurrentDoctor());
        return patients;
    }

    // Mapping helpers
    public PatientDTO toDTO(Patient p) {
        PatientDTO dto = new PatientDTO();
        dto.id = p.id;
        dto.amka = p.amka;
        dto.firstName = p.firstName;
        dto.lastName = p.lastName;
        dto.dateOfBirth = p.dateOfBirth;
        dto.phone = p.phone;
        dto.email = p.email;
        dto.afm = p.afm;
        dto.idNumber = p.idNumber;
        dto.insuranceType = p.insuranceType;
        dto.addressStreet = p.addressStreet;
        dto.addressCity = p.addressCity;
        dto.addressPostalCode = p.addressPostalCode;
        dto.createdAt = p.createdAt;
        dto.updatedAt = p.updatedAt;
        return dto;
    }

    public java.util.List<PatientDTO> toDTOs(java.util.List<Patient> list) {
        return list.stream().map(this::toDTO).toList();
    }

    private Doctor requireCurrentDoctor() {
        String doctorAmka = identity != null && identity.getPrincipal() != null
                ? identity.getPrincipal().getName() : null;
        if (doctorAmka == null || doctorAmka.isBlank()) {
            throw org.medical.error.ApiException.unauthorized("Δεν βρέθηκε γιατρός");
        }
        Doctor doctor = Doctor.find("amka", doctorAmka).firstResult();
        if (doctor == null) {
            throw org.medical.error.ApiException.unauthorized("Δεν βρέθηκε γιατρός");
        }
        return doctor;
    }
}
