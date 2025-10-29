package org.medical.bootstrap;

import io.quarkus.elytron.security.common.BcryptUtil;
import io.quarkus.runtime.LaunchMode;
import io.quarkus.runtime.Startup;
import io.quarkus.runtime.StartupEvent;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.event.Observes;
import jakarta.transaction.Transactional;
import org.medical.model.Doctor;
import org.medical.model.MedicalRecord;
import org.medical.model.Patient;

import java.time.LocalDate;
import java.time.LocalDateTime;

@ApplicationScoped
@Startup
public class DevTestDataSeeder {

    /**
     * Seeds demo data in dev & test profiles so APIs have something to work with.
     */
    @Transactional
    void onStart(@Observes StartupEvent ev) {
        if (LaunchMode.current() == LaunchMode.NORMAL) {
            return; // skip production
        }

        Doctor doctorA = ensureDoctor(
                "11111111111",
                "ΓΙΑΝΝΗΣ",
                "ΠΑΠΑΔΟΠΟΥΛΟΣ",
                "doc1@test.com",
                "Abcdef1!",
                "Καρδιολογία",
                "ΑΤΤ-10001",
                "ΙΑΤΡΙΚΟΣ ΣΥΛΛΟΓΟΣ ΑΘΗΝΩΝ",
                "2106543210",
                "ΛΕΩΦΟΡΟΣ ΣΥΓΓΡΟΥ 210",
                "ΑΘΗΝΑ",
                "11745"
        );

        Doctor doctorB = ensureDoctor(
                "22222222222",
                "ΜΑΡΙΑ",
                "ΚΑΡΑΓΙΑΝΝΗ",
                "doc2@test.com",
                "Abcdef1!",
                "Ενδοκρινολογία",
                "ΑΤΤ-20002",
                "ΙΑΤΡΙΚΟΣ ΣΥΛΛΟΓΟΣ ΠΕΙΡΑΙΑ",
                "2107778899",
                "ΗΡΩΩΝ ΠΟΛΥΤΕΧΝΕΙΟΥ 35",
                "ΠΕΙΡΑΙΑΣ",
                "18535"
        );

        Doctor owner = ensureDoctor(
                "30030030030",
                "ΓΙΑΝΝΗΣ",
                "ΠΑΠΑΔΟΠΟΥΛΟΣ",
                "giannis.papadopoulos@example.gr",
                "Asfaleia1!",
                "Καρδιολογία",
                "ΑΤΤ-123456",
                "ΙΑΤΡΙΚΟΣ ΣΥΛΛΟΓΟΣ ΑΘΗΝΩΝ",
                "2104512367",
                "ΑΓΙΟΥ ΚΩΝΣΤΑΝΤΙΝΟΥ 12",
                "ΑΘΗΝΑ",
                "10437"
        );

        ensureDoctor(
                "40040040040",
                "ΜΑΡΙΑ",
                "ΚΑΡΑΓΙΑΝΝΗ",
                "maria.karagianni@test.gr",
                "Asfaleia1!",
                "Παθολογία",
                "ΑΤΤ-654321",
                "ΙΑΤΡΙΚΟΣ ΣΥΛΛΟΓΟΣ ΠΕΙΡΑΙΑ",
                "2109988776",
                "ΕΛΕΥΘΕΡΙΟΥ ΒΕΝΙΖΕΛΟΥ 5",
                "ΠΕΙΡΑΙΑΣ",
                "18532"
        );

        // Patients used throughout tests/docs
        Patient patientPanagiotis = ensurePatient(
                doctorA,
                "99999999999",
                "ΠΑΝΑΓΙΩΤΗΣ",
                "ΑΝΤΩΝΙΟΥ",
                "123456789",
                LocalDate.of(1981, 6, 12),
                "6945123456",
                "pan.antonioy@test.gr",
                "ΕΛ ΒΕΝΙΖΕΛΟΥ 18",
                "ΝΕΑ ΣΜΥΡΝΗ",
                "17123"
        );

        ensurePatient(
                doctorA,
                "60606060606",
                "ΣΟΦΙΑ",
                "ΓΕΩΡΓΙΟΥ",
                "234567890",
                LocalDate.of(1990, 11, 3),
                "6944001122",
                "sofia.georgiou@test.gr",
                "ΠΑΤΗΣΙΩΝ 143",
                "ΑΘΗΝΑ",
                "11255"
        );

        ensurePatient(
                doctorB,
                "70707070707",
                "ΧΡΗΣΤΟΣ",
                "ΜΑΚΡΗΣ",
                "345678901",
                LocalDate.of(1975, 2, 8),
                "6933557799",
                "christos.makris@test.gr",
                "ΑΓΙΟΥ ΑΝΔΡΕΑ 6",
                "ΠΕΙΡΑΙΑΣ",
                "18541"
        );

        ensurePatient(
                owner,
                "55555555555",
                "ΑΘΗΝΑ",
                "ΛΕΒΕΝΤΗ",
                "987654321",
                LocalDate.of(1985, 5, 20),
                "6945123456",
                "athina.leventi@test.gr",
                "ΠΑΤΗΣΙΩΝ 101",
                "ΑΘΗΝΑ",
                "11472"
        );

        ensureRecord(
                doctorA,
                patientPanagiotis,
                LocalDate.now().minusDays(14),
                "ΑΡΡΥΘΜΙΑ",
                "PANADOL 50MG",
                "ΗΚΓ 12 ΚΑΤΑΓΡΑΦΩΝ",
                "ΤΑΚΤΙΚΟ",
                "ΙΔ ΙΑΤΡΕΙΟ ΣΥΓΓΡΟΥ",
                "Καρδιολογία",
                "ΤΑΧΥΚΑΡΔΙΑ, ΖΑΛΑΔΕΣ",
                "I49",
                "1 ΔΙΣΚΙΟ|30 ΜΕΡΕΣ",
                LocalDate.now().plusDays(30),
                "ΕΠΑΝΕΛΕΓΧΟΣ ΜΕΤΑ ΑΠΟ 1 ΜΗΝΑ"
        );
    }

    private Doctor ensureDoctor(String amka,
                                String first,
                                String last,
                                String email,
                                String rawPassword,
                                String specialty,
                                String licenseNumber,
                                String association,
                                String phone,
                                String street,
                                String city,
                                String postalCode) {
        Doctor doctor = Doctor.find("amka", amka).firstResult();
        if (doctor == null) {
            doctor = new Doctor();
            doctor.amka = amka;
            doctor.firstName = first;
            doctor.lastName = last;
            doctor.email = email;
            doctor.passwordHash = BcryptUtil.bcryptHash(rawPassword);
            doctor.specialty = specialty;
            doctor.licenseNumber = licenseNumber;
            doctor.medicalAssociation = association;
            doctor.phone = phone;
            doctor.officeStreet = street;
            doctor.officeCity = city;
            doctor.officePostalCode = postalCode;
            doctor.persist();
        }
        return doctor;
    }

    private Patient ensurePatient(Doctor creator,
                                  String amka,
                                  String first,
                                  String last,
                                  String afm,
                                  LocalDate dob,
                                  String phone,
                                  String email,
                                  String street,
                                  String city,
                                  String postal) {
        Patient patient = Patient.find("amka", amka).firstResult();
        if (patient == null) {
            patient = new Patient();
            patient.amka = amka;
            patient.firstName = first;
            patient.lastName = last;
            patient.dateOfBirth = dob;
            patient.phone = phone;
            patient.email = email;
            patient.afm = afm;
            patient.idNumber = "ΑΒ" + afm.substring(afm.length() - 4);
            patient.insuranceType = "public";
            patient.addressStreet = street;
            patient.addressCity = city;
            patient.addressPostalCode = postal;
            patient.createdAt = LocalDateTime.now();
            patient.updatedAt = patient.createdAt;
            patient.createdBy = creator;
            patient.persist();
        }
        return patient;
    }

    private void ensureRecord(Doctor doctor,
                              Patient patient,
                              LocalDate date,
                              String sickness,
                              String medication,
                              String exams,
                              String visitType,
                              String facility,
                              String doctorSpecialty,
                              String symptoms,
                              String diagnosisCode,
                              String dosage,
                              LocalDate followUp,
                              String notes) {
        boolean exists = MedicalRecord.find("patient.amka = ?1 and sickness = ?2 and date = ?3",
                patient.amka, sickness, date).count() > 0;
        if (exists) {
            return;
        }
        MedicalRecord record = new MedicalRecord();
        record.date = date;
        record.sickness = sickness;
        record.medication = medication;
        record.exams = exams;
        record.visitType = visitType;
        record.facility = facility;
        record.doctorSpecialty = doctorSpecialty;
        record.symptoms = symptoms;
        record.diagnosisCode = diagnosisCode;
        record.dosage = dosage;
        record.followUpDate = followUp;
        record.notes = notes;
        record.doctor = doctor;
        record.patient = patient;
        record.createdAt = LocalDateTime.now();
        record.updatedAt = record.createdAt;
        record.persist();
    }
}
