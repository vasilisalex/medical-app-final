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
        Doctor owner = ensureDoctor(
                DOCTOR_OWNER_AMKA,
                "Γιάννης",
                "Παπαδόπουλος",
                DOCTOR_OWNER_EMAIL,
                BcryptUtil.bcryptHash(DOCTOR_OWNER_PASSWORD),
                "Καρδιολογία",
                "ΑΤΤ-123456",
                "Ιατρικός Σύλλογος Αθηνών",
                "2104512367",
                "Αγίου Κωνσταντίνου 12",
                "Αθήνα",
                "10437"
        );

        ensureDoctor(
                DOCTOR_OTHER_AMKA,
                "Μαρία",
                "Καραγιάννη",
                DOCTOR_OTHER_EMAIL,
                BcryptUtil.bcryptHash(DOCTOR_OTHER_PASSWORD),
                "Παθολογία",
                "ΑΤΤ-654321",
                "Ιατρικός Σύλλογος Πειραιά",
                "2109988776",
                "Ελευθερίου Βενιζέλου 5",
                "Πειραιάς",
                "18532"
        );

        ensureDoctor(
                "11111111111",
                "Γιάννης",
                "Παπαδόπουλος",
                "doca@example.com",
                BcryptUtil.bcryptHash("Abcdef1!"),
                "Καρδιολογία",
                "ΑΤΤ-10001",
                "Ιατρικός Σύλλογος Αθηνών",
                "2106543210",
                "Λεωφόρος Συγγρού 210",
                "Αθήνα",
                "11745"
        );

        ensureDoctor(
                "22222222222",
                "Μαρία",
                "Καραγιάννη",
                "docb@example.com",
                BcryptUtil.bcryptHash("Abcdef1!"),
                "Ενδοκρινολογία",
                "ΑΤΤ-20002",
                "Ιατρικός Σύλλογος Πειραιά",
                "2107778899",
                "Ηρώων Πολυτεχνείου 35",
                "Πειραιάς",
                "18535"
        );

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

    private Doctor ensureDoctor(String amka,
                                String first,
                                String last,
                                String email,
                                String passwordHash,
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
            doctor.passwordHash = passwordHash;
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
}
