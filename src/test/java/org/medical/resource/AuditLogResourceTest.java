package org.medical.resource;

import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.security.TestSecurity;
import jakarta.inject.Inject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.medical.model.Doctor;
import org.medical.support.TestData;

import java.time.LocalDate;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static io.restassured.http.ContentType.JSON;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;

@QuarkusTest
class AuditLogResourceTest {

    @Inject
    TestData testData;

    @Inject
    org.medical.service.AuditService auditService;

    @BeforeEach
    void setup() {
        testData.ensureDataset();
    }

    @Test
    @TestSecurity(user = "auditor", roles = "audit_viewer")
    void auditViewerCanSearchAndExportLogs() {
        String doctorToken = login(TestData.DOCTOR_OWNER_AMKA, TestData.DOCTOR_OWNER_PASSWORD);

        Long recordId = testData.createOwnedRecord("ΕΠΙΣΚΕΨΗ ΓΙΑ ΠΑΡΑΚΟΛΟΥΘΗΣΗ", LocalDate.now().minusDays(1));
        Doctor doctor = Doctor.find("amka", TestData.DOCTOR_OWNER_AMKA).firstResult();
        auditService.log("CREATE_MEDICAL_RECORD", TestData.PATIENT_AMKA, recordId, doctor);

        // Ενεργοποιούμε επιπλέον audit entries
        given()
                .header("Authorization", "Bearer " + doctorToken)
                .when()
                .get("/medicalrecords/" + recordId)
                .then()
                .statusCode(200);

        given()
                .header("Authorization", "Bearer " + doctorToken)
                .queryParam("amka", TestData.PATIENT_AMKA)
                .when()
                .get("/patients/search")
                .then()
                .statusCode(200);

        given()
                .queryParam("patientAmka", TestData.PATIENT_AMKA)
                .when()
                .get("/audit-logs")
                .then()
                .statusCode(200)
                .body("action", hasItem("CREATE_MEDICAL_RECORD"))
                .body("recordId", hasItem(recordId.intValue()));

        given()
                .queryParam("recordId", recordId)
                .when()
                .get("/audit-logs/export")
                .then()
                .statusCode(200)
                .header("Content-Disposition", containsString("audits.csv"))
                .body(containsString(TestData.PATIENT_AMKA));
    }

    private String login(String amka, String password) {
        return given()
                .contentType(JSON)
                .body(Map.of("amka", amka, "password", password))
                .when()
                .post("/doctors/login")
                .then()
                .statusCode(200)
                .extract()
                .path("token");
    }
}
