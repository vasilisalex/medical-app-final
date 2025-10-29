package org.medical.resource;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.medical.model.MedicalRecord;
import org.medical.support.TestData;

import java.time.LocalDate;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static io.restassured.http.ContentType.JSON;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.hasItem;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static java.util.Map.entry;

@QuarkusTest
class MedicalRecordResourceTest {

    @Inject
    TestData testData;

    @BeforeEach
    void prepare() {
        testData.ensureDataset();
    }

    @Test
    void ownerDoctorCanUpdateRecordSuccessfully() {
        LocalDate recordDate = LocalDate.now().minusDays(5);
        LocalDate followUp = LocalDate.now().plusDays(15);
        Long recordId = testData.createOwnedRecord("Υπέρταση σταδίου Ι", recordDate);
        String token = login(TestData.DOCTOR_OWNER_AMKA, TestData.DOCTOR_OWNER_PASSWORD);

        Map<String, Object> payload = Map.ofEntries(
                entry("patientAmka", TestData.PATIENT_AMKA),
                entry("date", recordDate.toString()),
                entry("sickness", "Ελεγχόμενη υπέρταση"),
                entry("medication", "Αμλοδιπίνη 5mg"),
                entry("exams", "Καμπύλη πίεσης 24ώρου"),
                entry("visitType", "Τακτικό ραντεβού"),
                entry("facility", "Ιδιωτικό ιατρείο"),
                entry("doctorSpecialty", "Καρδιολογία"),
                entry("symptoms", "Ήπιος πονοκέφαλος"),
                entry("diagnosisCode", "I10"),
                entry("dosage", "1 δισκίο|30 ημέρες"),
                entry("followUpDate", followUp.toString()),
                entry("notes", "Συνέχιση φαρμακευτικής αγωγής και παρακολούθηση")
        );

        given()
                .contentType(JSON)
                .header("Authorization", "Bearer " + token)
                .body(payload)
                .when()
                .put("/medicalrecords/" + recordId)
                .then()
                .statusCode(200)
                .body("sickness", equalTo("Ελεγχόμενη υπέρταση"))
                .body("facility", equalTo("Ιδιωτικό ιατρείο"));

        MedicalRecord updated = MedicalRecord.findById(recordId);
        assertNotNull(updated);
        assertEquals("Ελεγχόμενη υπέρταση", updated.sickness);
        assertEquals("Αμλοδιπίνη 5mg", updated.medication);
    }

    @Test
    void differentDoctorGetsForbiddenOnUpdate() {
        LocalDate recordDate = LocalDate.now().minusDays(10);
        LocalDate followUp = LocalDate.now().plusDays(20);
        Long recordId = testData.createOwnedRecord("Προγραμματισμένος έλεγχος", recordDate);
        String foreignToken = login(TestData.DOCTOR_OTHER_AMKA, TestData.DOCTOR_OTHER_PASSWORD);

        Map<String, Object> payload = Map.ofEntries(
                entry("patientAmka", TestData.PATIENT_AMKA),
                entry("date", recordDate.toString()),
                entry("sickness", "Ανανέωση ιστορικού"),
                entry("medication", "Βιταμίνη D"),
                entry("exams", "Γενικές εξετάσεις αίματος"),
                entry("visitType", "Τακτικό ραντεβού"),
                entry("facility", "Γενικό Νοσοκομείο Αθηνών"),
                entry("doctorSpecialty", "Καρδιολογία"),
                entry("symptoms", "Καμία νέα ενόχληση"),
                entry("diagnosisCode", "Z00"),
                entry("dosage", "1 κάψουλα|20 ημέρες"),
                entry("followUpDate", followUp.toString()),
                entry("notes", "Προγραμματισμένη επίσκεψη χωρίς νέα αγωγή")
        );

        given()
                .contentType(JSON)
                .header("Authorization", "Bearer " + foreignToken)
                .body(payload)
                .when()
                .put("/medicalrecords/" + recordId)
                .then()
                .statusCode(403)
                .body("code", equalTo("forbidden"))
                .body("message", containsString("Μόνο ο δημιουργός γιατρός"));

        MedicalRecord unchanged = MedicalRecord.findById(recordId);
        assertNotNull(unchanged);
        assertEquals("Προγραμματισμένος έλεγχος", unchanged.sickness);
    }

    @Test
    void createGetAndDeleteRecordLifecycle() {
        String token = login(TestData.DOCTOR_OWNER_AMKA, TestData.DOCTOR_OWNER_PASSWORD);

        LocalDate visitDate = LocalDate.now();
        LocalDate followUp = visitDate.plusDays(14);

        Map<String, Object> payload = Map.ofEntries(
                entry("patientAmka", TestData.PATIENT_AMKA),
                entry("date", visitDate.toString()),
                entry("sickness", "Δοκιμαστική επίσκεψη"),
                entry("medication", "Παρακεταμόλη"),
                entry("exams", "Γενική αίματος"),
                entry("visitType", "Τακτικό ραντεβού"),
                entry("facility", "Ιδιωτικό ιατρείο Συγγρού"),
                entry("doctorSpecialty", "Καρδιολογία"),
                entry("symptoms", "Ήπιος πυρετός"),
                entry("diagnosisCode", "B34"),
                entry("dosage", "1 δισκίο|5 ημέρες"),
                entry("followUpDate", followUp.toString()),
                entry("notes", "Παρακολούθηση συμπτωμάτων στο σπίτι")
        );

        Number recordIdNumber =
                given()
                        .contentType(JSON)
                        .header("Authorization", "Bearer " + token)
                        .body(payload)
                        .when()
                        .post("/medicalrecords")
                        .then()
                        .statusCode(201)
                        .body("sickness", equalTo("Δοκιμαστική επίσκεψη"))
                        .extract()
                        .path("id");
        Long recordId = recordIdNumber.longValue();

        given()
                .header("Authorization", "Bearer " + token)
                .when()
                .get("/medicalrecords/" + recordId)
                .then()
                .statusCode(200)
                .body("diagnosisCode", equalTo("B34"));

        given()
                .header("Authorization", "Bearer " + token)
                .when()
                .get("/medicalrecords/patient/" + TestData.PATIENT_AMKA)
                .then()
                .statusCode(200)
                .body("sickness", hasItem("Δοκιμαστική επίσκεψη"));

        given()
                .header("Authorization", "Bearer " + token)
                .when()
                .delete("/medicalrecords/" + recordId)
                .then()
                .statusCode(204);

        MedicalRecord deleted = MedicalRecord.findById(recordId);
        assertNull(deleted);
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
