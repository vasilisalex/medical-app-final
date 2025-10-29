package org.medical.service;

import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.security.TestSecurity;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;
import org.medical.model.AuditLog;


import static org.junit.jupiter.api.Assertions.*;

@QuarkusTest
class AuditLogCountsTest {

    @Inject
    MedicalRecordService recordService;

    @Test
    @TestSecurity(user = "11111111111", roles = {"doctor"})
    void getByPatient_logsOneReadPerRecord() {
        String amka = "99999999999"; // seeded patient, 1 record by Doctor A
        long before = AuditLog.find("patientAmka = ?1 and upper(action) = 'READ'", amka).count();
        var records = recordService.getByPatient(amka);
        long after = AuditLog.find("patientAmka = ?1 and upper(action) = 'READ'", amka).count();
        assertEquals(records.size(), after - before);
    }

    @Test
    @TestSecurity(user = "11111111111", roles = {"doctor"})
    void getById_logsSingleRead() {
        String amka = "99999999999";
        var list = recordService.getByPatient(amka);
        var rec = list.get(0);
        long before = AuditLog.find("recordId = ?1 and upper(action) = 'READ'", rec.id).count();
        recordService.getById(rec.id);
        long after = AuditLog.find("recordId = ?1 and upper(action) = 'READ'", rec.id).count();
        assertEquals(1, after - before);
    }
}
