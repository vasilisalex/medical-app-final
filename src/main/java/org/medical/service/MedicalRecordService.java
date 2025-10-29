package org.medical.service;

import io.quarkus.security.identity.SecurityIdentity;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.medical.dto.CreateMedicalRecordDTO;
import org.medical.model.Doctor;
import org.medical.model.MedicalRecord;
import org.medical.model.Patient;
import org.medical.dto.MedicalRecordDTO;
import org.medical.dto.DoctorMiniDTO;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

@ApplicationScoped
public class MedicalRecordService {

    @Inject
    SecurityIdentity identity;

    @Inject
    AuditService audit;

    @Transactional
    public MedicalRecord create(CreateMedicalRecordDTO dto) {
        String doctorAmka = identity.getPrincipal().getName();

        Doctor doctor = Doctor.find("amka", doctorAmka).firstResult();
        if (doctor == null) {
            throw org.medical.error.ApiException.unauthorized("Δεν βρέθηκε γιατρός");
        }

        Patient patient = Patient.find("amka", dto.patientAmka).firstResult();
        if (patient == null) {
            throw org.medical.error.ApiException.notFound("Δεν βρέθηκε ασθενής");
        }

        LocalDate today = LocalDate.now();
        if (dto.date != null && dto.date.isAfter(today)) {
            throw org.medical.error.ApiException.badRequest("Η ημερομηνία δεν μπορεί να είναι στο μέλλον");
        }
        if (dto.followUpDate != null && !dto.followUpDate.isAfter(today)) {
            throw org.medical.error.ApiException.badRequest("Η επανεξέταση πρέπει να είναι μελλοντική ημερομηνία");
        }

        MedicalRecord record = new MedicalRecord();
        record.date = dto.date;
        record.sickness = dto.sickness;
        record.medication = dto.medication;
        record.exams = dto.exams;
        record.visitType = dto.visitType;
        record.facility = dto.facility;
        record.doctorSpecialty = dto.doctorSpecialty;
        record.symptoms = dto.symptoms;
        record.diagnosisCode = dto.diagnosisCode;
        record.dosage = dto.dosage;
        record.followUpDate = dto.followUpDate;
        record.notes = dto.notes;
        record.doctor = doctor;
        record.patient = patient;
        record.createdAt = LocalDateTime.now();
        record.updatedAt = record.createdAt;
        record.persist();

        audit.log("CREATE_MEDICAL_RECORD", patient.amka, record.id, doctor);
        return record;
    }

    public List<MedicalRecord> getByPatient(String amka) {
        List<MedicalRecord> records = MedicalRecord.find("patient.amka", amka).list();
        if (records.isEmpty()) {
            throw org.medical.error.ApiException.notFound("Δεν βρέθηκαν ιατρικές εγγραφές για AMKA: " + amka);
        }
        // Μία εγγραφή ανά retrieval λίστας αντί για μία ανά record
        audit.log("READ_MEDICAL_RECORD_LIST", amka, null, requireCurrentDoctor());
        return records;
    }

    public MedicalRecord getById(Long id) {
        MedicalRecord record = MedicalRecord.findById(id);
        if (record == null) {
            throw org.medical.error.ApiException.notFound("Δεν βρέθηκε εγγραφή");
        }
        audit.log("READ_MEDICAL_RECORD", record.patient != null ? record.patient.amka : null, record.id, requireCurrentDoctor());
        return record;
    }

    @Transactional
    public MedicalRecord update(Long id, CreateMedicalRecordDTO dto) {
        MedicalRecord record = MedicalRecord.findById(id);
        if (record == null) {
            throw org.medical.error.ApiException.notFound("Δεν βρέθηκε εγγραφή");
        }

        String doctorAmka = identity.getPrincipal().getName();
        String creatorAmka = record.doctor != null ? record.doctor.amka : null;
        if (creatorAmka == null || !creatorAmka.equals(doctorAmka)) {
            throw org.medical.error.ApiException.forbidden("Μόνο ο δημιουργός γιατρός μπορεί να ενημερώσει αυτήν την εγγραφή");
        }

        LocalDate today = LocalDate.now();
        if (dto.date != null && dto.date.isAfter(today)) {
            throw org.medical.error.ApiException.badRequest("Η ημερομηνία δεν μπορεί να είναι στο μέλλον");
        }
        if (dto.followUpDate != null && !dto.followUpDate.isAfter(today)) {
            throw org.medical.error.ApiException.badRequest("Η επανεξέταση πρέπει να είναι μελλοντική ημερομηνία");
        }

        Patient patient = Patient.find("amka", dto.patientAmka).firstResult();
        if (patient == null) {
            throw org.medical.error.ApiException.notFound("Δεν βρέθηκε ασθενής");
        }

        record.date = dto.date;
        record.sickness = dto.sickness;
        record.medication = dto.medication;
        record.exams = dto.exams;
        record.visitType = dto.visitType;
        record.facility = dto.facility;
        record.doctorSpecialty = dto.doctorSpecialty;
        record.symptoms = dto.symptoms;
        record.diagnosisCode = dto.diagnosisCode;
        record.dosage = dto.dosage;
        record.followUpDate = dto.followUpDate;
        record.notes = dto.notes;
        record.patient = patient;
        record.updatedAt = LocalDateTime.now();

        audit.log("UPDATE_MEDICAL_RECORD", patient.amka, record.id, record.doctor);
        return record;
    }

    @Transactional
    public void delete(Long id) {
        MedicalRecord rec = MedicalRecord.findById(id);
        if (rec == null) {
            throw org.medical.error.ApiException.notFound("Δεν βρέθηκε ιατρική εγγραφή");
        }
        String doctorAmka = identity.getPrincipal().getName();
        String creatorAmka = rec.doctor != null ? rec.doctor.amka : null;
        if (creatorAmka == null || !creatorAmka.equals(doctorAmka)) {
            throw org.medical.error.ApiException.forbidden("Μόνο ο δημιουργός γιατρός μπορεί να διαγράψει αυτήν την εγγραφή");
        }
        boolean deleted = MedicalRecord.deleteById(id);
        if (deleted) {
            audit.log("DELETE_MEDICAL_RECORD", rec.patient != null ? rec.patient.amka : null, rec.id, rec.doctor);
            return;
        }
        throw org.medical.error.ApiException.notFound("Δεν βρέθηκε ιατρική εγγραφή");
    }

    // Mapping helpers
    public MedicalRecordDTO toDTO(MedicalRecord r) {
        MedicalRecordDTO dto = new MedicalRecordDTO();
        dto.id = r.id;
        dto.date = r.date;
        dto.sickness = r.sickness;
        dto.medication = r.medication;
        dto.exams = r.exams;
        dto.visitType = r.visitType;
        dto.facility = r.facility;
        dto.doctorSpecialty = r.doctorSpecialty;
        dto.symptoms = r.symptoms;
        dto.diagnosisCode = r.diagnosisCode;
        dto.dosage = r.dosage;
        dto.followUpDate = r.followUpDate;
        dto.notes = r.notes;
        dto.createdAt = r.createdAt;
        dto.updatedAt = r.updatedAt;
        dto.patientAmka = r.patient != null ? r.patient.amka : null;
        if (r.doctor != null) {
            DoctorMiniDTO d = new DoctorMiniDTO();
            d.amka = r.doctor.amka;
            d.firstName = r.doctor.firstName;
            d.lastName = r.doctor.lastName;
            d.specialty = r.doctor.specialty;
            d.email = r.doctor.email;
            d.phone = r.doctor.phone;
            d.officeStreet = r.doctor.officeStreet;
            d.officeCity = r.doctor.officeCity;
            d.officePostalCode = r.doctor.officePostalCode;
            dto.doctor = d;
        }
        return dto;
    }

    public java.util.List<MedicalRecordDTO> toDTOs(java.util.List<MedicalRecord> list) {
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
