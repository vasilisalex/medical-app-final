package org.medical.service;

import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.security.TestSecurity;
import jakarta.inject.Inject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.medical.dto.CreateMedicalRecordDTO;
import org.medical.model.AuditLog;
import org.medical.model.MedicalRecord;
import org.medical.support.TestData;

import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

@QuarkusTest
class MedicalRecordServiceTest {

    @Inject
    MedicalRecordService medicalRecordService;

    @Inject
    TestData testData;

    @BeforeEach
    void setUp() {
        testData.ensureDataset();
    }

    @Test
    @TestSecurity(user = TestData.DOCTOR_OWNER_AMKA, roles = "doctor")
    void createRecordPersistsDataAndAuditWithGreekValues() {
        CreateMedicalRecordDTO dto = new CreateMedicalRecordDTO();
        dto.patientAmka = TestData.PATIENT_AMKA;
        dto.date = LocalDate.now().minusDays(1);
        dto.sickness = "Οξεία βρογχίτιδα";
        dto.medication = "Σιρόπι με θυμάρι";
        dto.exams = "Ακτινογραφία θώρακος";
        dto.visitType = "Επείγον περιστατικό";
        dto.facility = "Κέντρο Υγείας Νέας Σμύρνης";
        dto.doctorSpecialty = "Καρδιολογία";
        dto.symptoms = "Έντονος βήχας, δύσπνοια";
        dto.diagnosisCode = "J20";
        dto.dosage = "10ml/4 ώρες|5 ημέρες";
        dto.followUpDate = LocalDate.now().plusDays(7);
        dto.notes = "Προτείνεται επανεξέταση αν επιμείνει ο πυρετός.";

        MedicalRecord created = medicalRecordService.create(dto);
        assertNotNull(created.id, "Η εγγραφή πρέπει να έχει id μετά το persist");

        MedicalRecord stored = MedicalRecord.findById(created.id);
        assertNotNull(stored, "Η εγγραφή πρέπει να υπάρχει στη βάση");
        assertEquals("Οξεία βρογχίτιδα", stored.sickness);
        assertEquals("Σιρόπι με θυμάρι", stored.medication);
        assertEquals("Κέντρο Υγείας Νέας Σμύρνης", stored.facility);

        AuditLog audit = AuditLog.find("recordId", created.id).firstResult();
        assertNotNull(audit, "Πρέπει να καταγραφεί audit log");
        assertEquals("CREATE_MEDICAL_RECORD", audit.action);
        assertEquals(TestData.PATIENT_AMKA, audit.patientAmka);
        assertNotNull(audit.doctorId, "Το audit πρέπει να αποθηκεύει το id του γιατρού");
    }
}
