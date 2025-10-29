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
import java.util.Locale;
import java.text.Normalizer;

@ApplicationScoped
@Startup
public class DevTestDataSeeder {

    /**
     * Seeds minimal demo data in dev and test profiles.
     */
    @Transactional
    void onStart(@Observes StartupEvent ev) {
        if (LaunchMode.current() == LaunchMode.NORMAL) {
            return; // do not seed in prod
        }

        // Γιατροί
        String amkaA = "10101010101";
        String amkaB = "20202020202";

        Doctor a = Doctor.find("amka", amkaA).firstResult();
        if (a == null) {
            a = new Doctor();
            a.amka = amkaA;
            a.firstName = "ΔΗΜΗΤΡΗΣ";
            a.lastName = "ΟΙΚΟΝΟΜΟΥ";
            a.email = "d.oikonomou@example.gr";
            a.passwordHash = BcryptUtil.bcryptHash("Asfaleia1!");
            a.specialty = "ΚΑΡΔΙΟΛΟΓΙΑ";
            a.licenseNumber = "ΑΤΤ-10001";
            a.medicalAssociation = "ΙΑΤΡΙΚΟΣ ΣΥΛΛΟΓΟΣ ΑΘΗΝΩΝ";
            a.phone = "2106543210";
            a.officeStreet = "ΛΕΩΦΟΡΟΣ ΣΥΓΓΡΟΥ 210";
            a.officeCity = "ΑΘΗΝΑ";
            a.officePostalCode = "11745";
            a.persist();
        }

        Doctor b = Doctor.find("amka", amkaB).firstResult();
        if (b == null) {
            b = new Doctor();
            b.amka = amkaB;
            b.firstName = "ΕΛΕΝΗ";
            b.lastName = "ΚΑΡΑΜΗΤΡΟΥ";
            b.email = "e.karamitrou@example.gr";
            b.passwordHash = BcryptUtil.bcryptHash("Asfaleia1!");
            b.specialty = "ΕΝΔΟΚΡΙΝΟΛΟΓΙΑ";
            b.licenseNumber = "ΑΤΤ-20002";
            b.medicalAssociation = "ΙΑΤΡΙΚΟΣ ΣΥΛΛΟΓΟΣ ΠΕΙΡΑΙΑ";
            b.phone = "2107778899";
            b.officeStreet = "ΗΡΩΩΝ ΠΟΛΥΤΕΧΝΕΙΟΥ 35";
            b.officeCity = "ΠΕΙΡΑΙΑΣ";
            b.officePostalCode = "18535";
            b.persist();
        }

        // Ασθενείς
        seedPatientWithRecords(
                a,
                "50505050505",
                "ΠΑΝΑΓΙΩΤΗΣ",
                "ΑΝΤΩΝΙΟΥ",
                "123456789",
                LocalDate.of(1981, 6, 12),
                "6945123456",
                "pan.antonioy@example.gr",
                "ΕΛ. ΒΕΝΙΖΕΛΟΥ 18",
                "ΝΕΑ ΣΜΥΡΝΗ",
                "17123",
                new RecordSpec(LocalDate.now().minusDays(14), "ΑΡΡΥΘΜΙΑ", "ΜΕΤΟΠΡΟΛΟΛΗ 50MG", "ΗΚΓ 12 ΚΑΤΑΓΡΑΦΩΝ",
                        "ΤΑΚΤΙΚΟ ΡΑΝΤΕΒΟΥ", "ΙΔΙΩΤΙΚΟ ΙΑΤΡΕΙΟ ΣΥΓΓΡΟΥ", "ΚΑΡΔΙΟΛΟΓΙΑ",
                        "ΚΑΡΔΙΑΚΕΣ ΠΑΛΜΟΙ, ΤΑΧΥΚΑΡΔΙΑ", "I49", "1 ΔΙΣΚΙΟ|30 ΗΜΕΡΕΣ",
                        LocalDate.now().plusDays(30), "ΕΠΑΝΕΛΕΓΧΟΣ ΣΕ ΕΝΑΝ ΜΗΝΑ"),
                new RecordSpec(LocalDate.now().minusDays(2), "ΕΛΕΓΧΟΣ ΥΠΕΡΤΑΣΗΣ", "ΑΤΕΝΟΛΟΛΗ 25MG", "TRIPLEX ΚΑΡΔΙΑΣ",
                        "ΤΑΚΤΙΚΟ ΡΑΝΤΕΒΟΥ", "ΙΔΙΩΤΙΚΟ ΙΑΤΡΕΙΟ ΣΥΓΓΡΟΥ", "ΚΑΡΔΙΟΛΟΓΙΑ",
                        "ΗΠΙΟΣ ΠΟΝΟΚΕΦΑΛΟΣ", "I10", "1/2 ΔΙΣΚΙΟ|60 ΗΜΕΡΕΣ",
                        LocalDate.now().plusDays(90), "ΣΥΣΤΗΘΗΚΕ ΚΑΘΗΜΕΡΙΝΗ ΑΣΚΗΣΗ")
        );

        seedPatientWithRecords(
                a,
                "60606060606",
                "ΣΟΦΙΑ",
                "ΓΕΩΡΓΙΟΥ",
                "234567890",
                LocalDate.of(1990, 11, 3),
                "6944001122",
                "sofia.georgiou@example.gr",
                "ΠΑΤΗΣΙΩΝ 143",
                "ΑΘΗΝΑ",
                "11255",
                new RecordSpec(LocalDate.now().minusDays(7), "ΜΗ ΤΥΠΙΚΟΣ ΘΩΡΑΚΙΚΟΣ ΠΟΝΟΣ", "ΑΣΠΙΡΙΝΗ 100MG",
                        "ΑΙΜΑΤΟΛΟΓΙΚΕΣ ΕΞΕΤΑΣΕΙΣ", "ΕΠΕΙΓΟΝ ΠΕΡΙΣΤΑΤΙΚΟ", "ΓΕΝΙΚΟ ΝΟΣΟΚΟΜΕΙΟ ΑΘΗΝΩΝ", "ΚΑΡΔΙΟΛΟΓΙΑ",
                        "ΜΟΥΔΙΑΣΜΑ ΑΝΩ ΑΚΡΟΥ", "R07", "1 ΔΙΣΚΙΟ|14 ΗΜΕΡΕΣ",
                        LocalDate.now().plusDays(21), "ΕΛΗΦΘΗΣΑΝ ΚΑΡΔΙΟΛΟΓΙΚΕΣ ΣΥΜΒΟΥΛΕΣ")
        );

        seedPatientWithRecords(
                b,
                "70707070707",
                "ΧΡΗΣΤΟΣ",
                "ΜΑΚΡΗΣ",
                "345678901",
                LocalDate.of(1975, 2, 8),
                "6933557799",
                "christos.makris@example.gr",
                "ΑΓΙΟΥ ΑΝΔΡΕΑ 6",
                "ΠΕΙΡΑΙΑΣ",
                "18541",
                new RecordSpec(LocalDate.now().minusDays(20), "ΔΙΑΒΗΤΗΣ ΤΥΠΟΥ 2", "ΜΕΤΦΟΡΜΙΝΗ 850MG",
                        "ΓΛΥΚΟΖΥΛΙΩΜΕΝΗ ΑΙΜΟΣΦΑΙΡΙΝΗ", "ΤΑΚΤΙΚΟ ΡΑΝΤΕΒΟΥ", "ΕΝΔΟΚΡΙΝΟΛΟΓΙΚΟ ΙΑΤΡΕΙΟ ΠΕΙΡΑΙΑ", "ΕΝΔΟΚΡΙΝΟΛΟΓΙΑ",
                        "ΔΙΨΑ, ΠΟΛΥΟΥΡΙΑ", "E11", "1 ΔΙΣΚΙΟ ΠΡΩΙ|90 ΗΜΕΡΕΣ",
                        LocalDate.now().plusDays(60), "ΡΥΘΜΙΣΗ ΔΙΑΤΡΟΦΗΣ ΚΑΙ ΑΣΚΗΣΗ"),
                new RecordSpec(LocalDate.now().minusDays(5), "ΠΡΟΛΗΠΤΙΚΟΣ ΕΛΕΓΧΟΣ ΘΥΡΕΟΕΙΔΟΥΣ", "—",
                        "TSH, FT3, FT4", "ΠΡΟΛΗΠΤΙΚΟΣ ΕΛΕΓΧΟΣ", "ΕΝΔΟΚΡΙΝΟΛΟΓΙΚΟ ΙΑΤΡΕΙΟ ΠΕΙΡΑΙΑ", "ΕΝΔΟΚΡΙΝΟΛΟΓΙΑ",
                        "ΚΑΜΙΑ ΕΝΟΧΛΗΣΗ", "Z13.8", "—",
                        LocalDate.now().plusDays(180), "ΕΤΗΣΙΟΣ ΕΠΑΝΕΛΕΓΧΟΣ")
        );
    }

    private void seedPatientWithRecords(Doctor creator,
                                        String amka,
                                        String first,
                                        String last,
                                        String afm,
                                        LocalDate dob,
                                        String phone,
                                        String email,
                                        String street,
                                        String city,
                                        String postal,
                                        RecordSpec... specs) {
        Patient patient = Patient.find("amka", amka).firstResult();
        if (patient == null) {
            patient = new Patient();
            patient.amka = amka;
            patient.firstName = normalizeUpper(first);
            patient.lastName = normalizeUpper(last);
            patient.dateOfBirth = dob;
            patient.phone = phone;
            patient.email = email;
            patient.afm = afm;
            patient.idNumber = normalizeUpper("ΑΒ" + afm.substring(afm.length() - 4));
            patient.insuranceType = "public";
            patient.addressStreet = normalizeUpper(street);
            patient.addressCity = normalizeUpper(city);
            patient.addressPostalCode = postal;
            patient.createdAt = LocalDateTime.now();
            patient.updatedAt = patient.createdAt;
            patient.createdBy = creator;
            patient.persist();
        }

        for (RecordSpec spec : specs) {
            boolean exists = MedicalRecord.find("patient.amka = ?1 and sickness = ?2 and date = ?3",
                    amka, spec.sickness, spec.date).count() > 0;
            if (exists) {
                continue;
            }
            MedicalRecord record = new MedicalRecord();
            record.date = spec.date;
            record.sickness = spec.sickness;
            record.medication = spec.medication;
            record.exams = spec.exams;
            record.visitType = spec.visitType;
            record.facility = spec.facility;
            record.doctorSpecialty = spec.doctorSpecialty;
            record.symptoms = spec.symptoms;
            record.diagnosisCode = spec.diagnosisCode;
            record.dosage = spec.dosage;
            record.followUpDate = spec.followUpDate;
            record.notes = spec.notes;
            record.doctor = creator;
            record.patient = patient;
            record.createdAt = LocalDateTime.now();
            record.updatedAt = record.createdAt;
            record.persist();
        }
    }

    private record RecordSpec(LocalDate date,
                              String sickness,
                              String medication,
                              String exams,
                              String visitType,
                              String facility,
                              String doctorSpecialty,
                              String symptoms,
                              String diagnosisCode,
                              String dosage,
                              LocalDate followUpDate,
                              String notes) {}

    private static String normalizeUpper(String value) {
        if (value == null) {
            return null;
        }
        String decomposed = Normalizer.normalize(value, Normalizer.Form.NFD);
        StringBuilder sb = new StringBuilder(decomposed.length());
        for (int i = 0; i < decomposed.length(); i++) {
            char c = decomposed.charAt(i);
            if (Character.getType(c) != Character.NON_SPACING_MARK) {
                sb.append(c);
            }
        }
        return sb.toString().toUpperCase(Locale.ROOT);
    }
}
