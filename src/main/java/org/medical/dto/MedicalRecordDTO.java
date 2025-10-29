package org.medical.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class MedicalRecordDTO {
    public Long id;
    public LocalDate date;
    public String sickness;
    public String medication;
    public String exams;
    public String visitType;
    public String facility;
    public String doctorSpecialty;
    public String symptoms;
    public String diagnosisCode;
    public String dosage;
    public LocalDate followUpDate;
    public String notes;
    public LocalDateTime createdAt;
    public LocalDateTime updatedAt;

    public String patientAmka;
    public DoctorMiniDTO doctor;
}

