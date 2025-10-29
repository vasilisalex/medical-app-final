package org.medical.service;

import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.security.TestSecurity;
import jakarta.inject.Inject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.medical.model.AuditLog;
import org.medical.support.TestData;


import static org.junit.jupiter.api.Assertions.*;

@QuarkusTest
class AuditLogCountsTest {

    @Inject
    MedicalRecordService recordService;

    @Inject
    TestData testData;

    @BeforeEach
    void ensureSeedData() {
        testData.ensureDataset();
    }

    @Test
    @TestSecurity(user = "11111111111", roles = {"doctor"})
    void getByPatient_logsOneReadPerRecord() {
        String amka = "99999999999"; // seeded patient, 1 record by Doctor A
        long before = AuditLog.find("patientAmka = ?1 and action = ?2", amka, "READ_MEDICAL_RECORD_LIST").count();
        recordService.getByPatient(amka);
        long after = AuditLog.find("patientAmka = ?1 and action = ?2", amka, "READ_MEDICAL_RECORD_LIST").count();
        assertEquals(1, after - before);
    }

    @Test
    @TestSecurity(user = "11111111111", roles = {"doctor"})
    void getById_logsSingleRead() {
        String amka = "99999999999";
        var list = recordService.getByPatient(amka);
        var rec = list.get(0);
        long before = AuditLog.find("recordId = ?1 and action = ?2", rec.id, "READ_MEDICAL_RECORD").count();
        recordService.getById(rec.id);
        long after = AuditLog.find("recordId = ?1 and action = ?2", rec.id, "READ_MEDICAL_RECORD").count();
        assertEquals(1, after - before);
    }
}
