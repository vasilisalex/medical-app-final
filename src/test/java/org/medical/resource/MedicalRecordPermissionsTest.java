package org.medical.resource;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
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

        // Try to update as B
        String body = "{\n" +
                "  \"date\": \"2024-02-01\",\n" +
                "  \"sickness\": \"Flu\",\n" +
                "  \"medication\": \"Paracetamol\",\n" +
                "  \"exams\": \"None\",\n" +
                "  \"visitType\": \"Office\",\n" +
                "  \"facility\": \"Clinic\",\n" +
                "  \"doctorSpecialty\": \"Cardiology\",\n" +
                "  \"symptoms\": \"Fever\",\n" +
                "  \"diagnosisCode\": \"J10\",\n" +
                "  \"dosage\": \"500mg\",\n" +
                "  \"followUpDate\": \"2024-02-08\",\n" +
                "  \"notes\": \"Attempted update by B\",\n" +
                "  \"patientAmka\": \"99999999999\"\n" +
                "}";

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
                .body("message", containsString("Only the creating doctor"));
    }
}
