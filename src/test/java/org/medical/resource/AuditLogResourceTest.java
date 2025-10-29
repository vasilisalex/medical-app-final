package org.medical.resource;

import io.quarkus.test.junit.QuarkusTest;
import io.quarkus.test.security.TestSecurity;
import jakarta.inject.Inject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.medical.support.TestData;

import java.util.Map;

import static io.restassured.RestAssured.given;
import static io.restassured.http.ContentType.JSON;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.notNullValue;
import static java.util.Map.entry;

@QuarkusTest
class AuditLogResourceTest {

    @Inject
    TestData testData;

    @BeforeEach
    void setup() {
        testData.ensureDataset();
    }

    @Test
    @TestSecurity(user = "auditor", roles = "audit_viewer")
    void auditViewerCanSearchAndExportLogs() {
        String doctorToken = login(TestData.DOCTOR_OWNER_AMKA, TestData.DOCTOR_OWNER_PASSWORD);

        Long recordId = createRecord(doctorToken);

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
                .body("action", hasItem("CREATE"))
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

    private Long createRecord(String token) {
        return given()
                .contentType(JSON)
                .header("Authorization", "Bearer " + token)
                .body(Map.ofEntries(
                        entry("patientAmka", TestData.PATIENT_AMKA),
                        entry("date", "2024-05-02"),
                        entry("sickness", "Επίσκεψη για παρακολούθηση"),
                        entry("medication", "Βιταμίνη C"),
                        entry("exams", "Γενική αίματος"),
                        entry("visitType", "Τακτικό ραντεβού"),
                        entry("facility", "Ιδιωτικό ιατρείο Συγγρού"),
                        entry("doctorSpecialty", "Καρδιολογία"),
                        entry("symptoms", "Ελαφρά κόπωση"),
                        entry("diagnosisCode", "R53"),
                        entry("dosage", "1 δισκίο|7 ημέρες"),
                        entry("followUpDate", "2024-05-20"),
                        entry("notes", "Συνέχιση παρακολούθησης")
                ))
                .when()
                .post("/medicalrecords")
                .then()
                .statusCode(201)
                .body("id", notNullValue())
                .extract()
                .path("id");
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
