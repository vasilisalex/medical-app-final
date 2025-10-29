package org.medical.support;

import io.quarkus.elytron.security.common.BcryptUtil;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import org.medical.model.Doctor;
import org.medical.model.MedicalRecord;
import org.medical.model.Patient;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Βοηθητικό component για δημιουργία δεδομένων δοκιμών.
 */
@ApplicationScoped
public class TestData {

    public static final String DOCTOR_OWNER_AMKA = "30030030030";
    public static final String DOCTOR_OWNER_EMAIL = "giannis.papadopoulos@example.gr";
    public static final String DOCTOR_OWNER_PASSWORD = "Asfaleia1!";

    public static final String DOCTOR_OTHER_AMKA = "40040040040";
    public static final String DOCTOR_OTHER_EMAIL = "maria.karagianni@example.gr";
    public static final String DOCTOR_OTHER_PASSWORD = "Asfaleia1!";

    public static final String PATIENT_AMKA = "55555555555";

    /**
     * Εξασφαλίζει ότι υπάρχουν οι βασικοί γιατροί και ο ασθενής για τα tests.
     */
    @Transactional
    public void ensureDataset() {
        Doctor owner = Doctor.find("amka", DOCTOR_OWNER_AMKA).firstResult();
        if (owner == null) {
            owner = new Doctor();
            owner.amka = DOCTOR_OWNER_AMKA;
            owner.firstName = "Γιάννης";
            owner.lastName = "Παπαδόπουλος";
            owner.email = DOCTOR_OWNER_EMAIL;
            owner.passwordHash = BcryptUtil.bcryptHash(DOCTOR_OWNER_PASSWORD);
            owner.specialty = "Καρδιολογία";
            owner.licenseNumber = "ΑΤΤ-123456";
            owner.medicalAssociation = "Ιατρικός Σύλλογος Αθηνών";
            owner.phone = "2104512367";
            owner.officeStreet = "Αγίου Κωνσταντίνου 12";
            owner.officeCity = "Αθήνα";
            owner.officePostalCode = "10437";
            owner.persist();
        }

        Doctor other = Doctor.find("amka", DOCTOR_OTHER_AMKA).firstResult();
        if (other == null) {
            other = new Doctor();
            other.amka = DOCTOR_OTHER_AMKA;
            other.firstName = "Μαρία";
            other.lastName = "Καραγιάννη";
            other.email = DOCTOR_OTHER_EMAIL;
            other.passwordHash = BcryptUtil.bcryptHash(DOCTOR_OTHER_PASSWORD);
            other.specialty = "Παθολογία";
            other.licenseNumber = "ΑΤΤ-654321";
            other.medicalAssociation = "Ιατρικός Σύλλογος Πειραιά";
            other.phone = "2109988776";
            other.officeStreet = "Ελευθερίου Βενιζέλου 5";
            other.officeCity = "Πειραιάς";
            other.officePostalCode = "18532";
            other.persist();
        }

        Patient patient = Patient.find("amka", PATIENT_AMKA).firstResult();
        if (patient == null) {
            patient = new Patient();
            patient.amka = PATIENT_AMKA;
            patient.firstName = "Αθηνά";
            patient.lastName = "Λεβέντη";
            patient.phone = "6945123456";
            patient.email = "athina.leventi@example.gr";
            patient.addressStreet = "Πατησίων 101";
            patient.addressCity = "Αθήνα";
            patient.addressPostalCode = "11472";
            patient.createdAt = LocalDateTime.now();
            patient.updatedAt = patient.createdAt;
            patient.createdBy = owner;
            patient.persist();
        }
    }

    /**
     * Δημιουργεί και επιστρέφει μια ιατρική επίσκεψη που ανήκει στον βασικό γιατρό.
     */
    @Transactional
    public Long createOwnedRecord(String sickness, LocalDate date) {
        Doctor owner = Doctor.find("amka", DOCTOR_OWNER_AMKA).firstResult();
        Patient patient = Patient.find("amka", PATIENT_AMKA).firstResult();

        MedicalRecord record = new MedicalRecord();
        record.date = date;
        record.sickness = sickness;
        record.medication = "Αναλγητικά χωρίς συνταγή";
        record.exams = "Γενική αίματος";
        record.visitType = "Τακτικό ραντεβού";
        record.facility = "Ιδιωτικό ιατρείο";
        record.doctorSpecialty = owner.specialty;
        record.symptoms = "Ζάλη, ήπια κόπωση";
        record.diagnosisCode = "I10";
        record.dosage = "1 δισκίο/ημέρα|10 ημέρες";
        record.followUpDate = date.plusDays(10);
        record.notes = "Συστήθηκε ήπια άσκηση και έλεγχος διατροφής";
        record.doctor = owner;
        record.patient = patient;
        record.createdAt = LocalDateTime.now();
        record.updatedAt = record.createdAt;
        record.persist();
        return record.id;
    }
}
