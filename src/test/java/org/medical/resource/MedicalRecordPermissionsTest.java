package org.medical.resource;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Map;

import static io.restassured.RestAssured.given;
import static java.util.Map.entry;
import static org.hamcrest.Matchers.*;

@QuarkusTest
class MedicalRecordPermissionsTest {

    private String login(String amka, String password) {
        return given()
                .contentType("application/json")
                .body("{\"amka\":\"" + amka + "\",\"password\":\"" + password + "\"}")
                .when()
                .post("/doctors/login")
                .then()
                .statusCode(200)
                .extract().path("token");
    }

    @Test
    void update_record_by_non_creator_is_forbidden() {
        // Login as A and B (seeded in dev/test)
        String tokenA = login("11111111111", "Abcdef1!");
        String tokenB = login("22222222222", "Abcdef1!");

        // Get a record id created by A for patient 99999999999
        Number recIdNum = given()
                .header("Authorization", "Bearer " + tokenA)
                .when()
                .get("/medicalrecords/patient/99999999999")
                .then()
                .statusCode(200)
                .extract().path("[0].id");
        long recId = recIdNum.longValue();

        LocalDate visitDate = LocalDate.now().minusDays(2);
        LocalDate followUp = LocalDate.now().plusDays(7);

        Map<String, Object> body = Map.ofEntries(
                entry("date", visitDate.toString()),
                entry("sickness", "Flu"),
                entry("medication", "Paracetamol"),
                entry("exams", "None"),
                entry("visitType", "Office"),
                entry("facility", "Clinic"),
                entry("doctorSpecialty", "Cardiology"),
                entry("symptoms", "Fever"),
                entry("diagnosisCode", "J10"),
                entry("dosage", "500mg"),
                entry("followUpDate", followUp.toString()),
                entry("notes", "Attempted update by B"),
                entry("patientAmka", "99999999999")
        );

        given()
                .header("Authorization", "Bearer " + tokenB)
                .contentType("application/json")
                .body(body)
        .when()
                .put("/medicalrecords/" + recId)
        .then()
                .statusCode(403)
                .body("error", is("forbidden"))
                .body("code", is("forbidden"))
                .body("message", containsString("Μόνο ο δημιουργός γιατρός"));
    }
}
