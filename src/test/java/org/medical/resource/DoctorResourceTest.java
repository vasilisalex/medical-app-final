package org.medical.resource;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

import static io.restassured.RestAssured.given;
import static io.restassured.http.ContentType.JSON;
import static org.hamcrest.Matchers.*;
import static java.util.Map.entry;

@QuarkusTest
class DoctorResourceTest {

    private static final AtomicLong AMKA_SEQ = new AtomicLong(87000000000L);

    private String nextAmka() {
        return String.format("%011d", AMKA_SEQ.incrementAndGet());
    }

    @Test
    void registerAndLoginDoctor() {
        String amka = nextAmka();
        String email = "dr." + amka + "@example.gr";
        String password = "Asfaleia1!";

        Map<String, Object> payload = registerPayload(amka, email, password);

        given()
                .contentType(JSON)
                .body(payload)
                .when()
                .post("/doctors/register")
                .then()
                .statusCode(201)
                .body("amka", equalTo(amka))
                .body("email", equalTo(email));

        given()
                .contentType(JSON)
                .body(Map.of("amka", amka, "password", password))
                .when()
                .post("/doctors/login")
                .then()
                .statusCode(200)
                .body("token", notNullValue());
    }

    @Test
    void updateProfileReflectsChanges() {
        String amka = nextAmka();
        String email = "update." + amka + "@example.gr";
        String password = "Asfaleia1!";
        registerDoctor(amka, email, password);
        String token = login(amka, password);

        Map<String, Object> updateBody = Map.of(
                "firstName", "Νικόλαος",
                "lastName", "Δημητρίου",
                "email", "nikos.dimitriou+" + amka + "@example.gr",
                "specialty", "Ρευματολογία",
                "licenseNumber", "ΑΤΤ-" + amka.substring(0, 5),
                "medicalAssociation", "Ιατρικός Σύλλογος Θεσσαλονίκης",
                "phone", "2101234567",
                "officeStreet", "Μητροπόλεως 22",
                "officeCity", "Θεσσαλονίκη",
                "officePostalCode", "54624"
        );

        given()
                .contentType(JSON)
                .header("Authorization", "Bearer " + token)
                .body(updateBody)
                .when()
                .put("/doctors/me")
                .then()
                .statusCode(200)
                .body("firstName", equalTo("Νικόλαος"))
                .body("officeCity", equalTo("Θεσσαλονίκη"))
                .body("email", equalTo(updateBody.get("email")));
    }

    @Test
    void changePasswordAllowsNewLogin() {
        String amka = nextAmka();
        String email = "pw." + amka + "@example.gr";
        String initialPassword = "Asfaleia1!";
        registerDoctor(amka, email, initialPassword);
        String token = login(amka, initialPassword);

        Map<String, Object> changeBody = Map.of(
                "currentPassword", initialPassword,
                "newPassword", "NeoKwdikos1!",
                "confirmPassword", "NeoKwdikos1!"
        );

        given()
                .contentType(JSON)
                .header("Authorization", "Bearer " + token)
                .body(changeBody)
                .when()
                .put("/doctors/me/password")
                .then()
                .statusCode(204);

        // Ο παλιός κωδικός δεν ισχύει πλέον
        given()
                .contentType(JSON)
                .body(Map.of("amka", amka, "password", initialPassword))
                .when()
                .post("/doctors/login")
                .then()
                .statusCode(401);

        // Νέος κωδικός λειτουργεί
        given()
                .contentType(JSON)
                .body(Map.of("amka", amka, "password", "NeoKwdikos1!"))
                .when()
                .post("/doctors/login")
                .then()
                .statusCode(200)
                .body("token", notNullValue());
    }

    private Map<String, Object> registerPayload(String amka, String email, String password) {
        return Map.ofEntries(
                entry("amka", amka),
                entry("firstName", "Αλέξανδρος"),
                entry("lastName", "Ιωάννου"),
                entry("email", email),
                entry("password", password),
                entry("confirmPassword", password),
                entry("specialty", "Παθολογία"),
                entry("licenseNumber", "ΑΤΤ-" + amka.substring(0, 5)),
                entry("medicalAssociation", "Ιατρικός Σύλλογος Αθηνών"),
                entry("phone", "2107654321"),
                entry("officeStreet", "Ακαδημίας 14"),
                entry("officeCity", "Αθήνα"),
                entry("officePostalCode", "10671")
        );
    }

    private void registerDoctor(String amka, String email, String password) {
        given()
                .contentType(JSON)
                .body(registerPayload(amka, email, password))
                .when()
                .post("/doctors/register")
                .then()
                .statusCode(201);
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
