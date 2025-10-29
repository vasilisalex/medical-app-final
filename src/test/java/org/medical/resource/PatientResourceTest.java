package org.medical.resource;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.medical.support.TestData;

import java.time.LocalDate;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

import static io.restassured.RestAssured.given;
import static io.restassured.http.ContentType.JSON;
import static org.hamcrest.Matchers.*;
import static java.util.Map.entry;

@QuarkusTest
class PatientResourceTest {

    @Inject
    TestData testData;

    private static final AtomicLong AMKA_SEQ = new AtomicLong(68000000000L);

    @BeforeEach
    void setUp() {
        testData.ensureDataset();
    }

    @Test
    void listPatientsIncludesSeededEntries() {
        String token = loginOwner();

        given()
                .header("Authorization", "Bearer " + token)
                .when()
                .get("/patients")
                .then()
                .statusCode(200)
                .body("firstName", hasItems("Παναγιώτης", "Σοφία", "Χρήστος"));
    }

    @Test
    void registerAndUpdatePatientLifecycle() {
        String token = loginOwner();
        String amka = nextAmka();

        Map<String, Object> payload = Map.ofEntries(
                entry("amka", amka),
                entry("firstName", "Ελευθερία"),
                entry("lastName", "Διαμαντή"),
                entry("dateOfBirth", "1995-03-14"),
                entry("phone", "6933001144"),
                entry("email", "eleftheria.diamanti+" + amka + "@example.gr"),
                entry("afm", "123456789"),
                entry("idNumber", "ΑΒ123456"),
                entry("insuranceType", "public"),
                entry("addressStreet", "Κηφισίας 120"),
                entry("addressCity", "Μαρούσι"),
                entry("addressPostalCode", "15125")
        );

        Long patientId =
                given()
                        .contentType(JSON)
                        .header("Authorization", "Bearer " + token)
                        .body(payload)
                        .when()
                        .post("/patients")
                        .then()
                        .statusCode(201)
                        .body("firstName", equalTo("Ελευθερία"))
                        .extract()
                        .path("id");

        Map<String, Object> updateBody = Map.ofEntries(
                entry("amka", amka),
                entry("firstName", "Ελευθερία"),
                entry("lastName", "Διαμαντή"),
                entry("dateOfBirth", "1995-03-14"),
                entry("phone", "6933002244"),
                entry("email", "eleftheria.diamanti+" + amka + "@example.gr"),
                entry("afm", "123456789"),
                entry("idNumber", "ΑΒ123456"),
                entry("insuranceType", "public"),
                entry("addressStreet", "Κηφισίας 145"),
                entry("addressCity", "Μαρούσι"),
                entry("addressPostalCode", "15126")
        );

        given()
                .contentType(JSON)
                .header("Authorization", "Bearer " + token)
                .body(updateBody)
                .when()
                .put("/patients/" + patientId)
                .then()
                .statusCode(200)
                .body("phone", equalTo("6933002244"))
                .body("addressPostalCode", equalTo("15126"));

        given()
                .header("Authorization", "Bearer " + token)
                .queryParam("amka", amka)
                .when()
                .get("/patients/search")
                .then()
                .statusCode(200)
                .body("addressStreet", equalTo("Κηφισίας 145"));
    }

    @Test
    void deletePatientRemovesData() {
        String token = loginOwner();
        String amka = nextAmka();

        Long patientId =
                given()
                        .contentType(JSON)
                        .header("Authorization", "Bearer " + token)
                        .body(basePatientPayload(amka, "Μαρία", "Στεργίου"))
                        .when()
                        .post("/patients")
                        .then()
                        .statusCode(201)
                        .extract()
                        .path("id");

        given()
                .header("Authorization", "Bearer " + token)
                .when()
                .delete("/patients/" + patientId)
                .then()
                .statusCode(204);

        given()
                .header("Authorization", "Bearer " + token)
                .queryParam("amka", amka)
                .when()
                .get("/patients/search")
                .then()
                .statusCode(404);
    }

    @Test
    void searchEndpointsReturnMatches() {
        String token = loginOwner();

        // Διασφαλίζουμε ότι ο γιατρός έχει τουλάχιστον ένα περιστατικό ώστε το /mine να επιστρέφει αποτέλεσμα
        testData.createOwnedRecord("Καταχώρηση για δοκιμή mine", LocalDate.now().minusDays(1));

        given()
                .header("Authorization", "Bearer " + token)
                .queryParam("amka", TestData.PATIENT_AMKA)
                .when()
                .get("/patients/search")
                .then()
                .statusCode(200)
                .body("firstName", equalTo("Αθηνά"));

        given()
                .header("Authorization", "Bearer " + token)
                .queryParam("q", "Αθηνά")
                .when()
                .get("/patients/search-any")
                .then()
                .statusCode(200)
                .body("firstName", hasItem("Αθηνά"));

        given()
                .header("Authorization", "Bearer " + token)
                .queryParam("amka", TestData.PATIENT_AMKA)
                .queryParam("first", "Αθηνά")
                .queryParam("last", "Λεβέντη")
                .when()
                .get("/patients/search-adv")
                .then()
                .statusCode(200)
                .body("size()", greaterThan(0));

        given()
                .header("Authorization", "Bearer " + token)
                .when()
                .get("/patients/mine")
                .then()
                .statusCode(200)
                .body("firstName", hasItem("Αθηνά"));
    }

    private Map<String, Object> basePatientPayload(String amka, String first, String last) {
        return Map.ofEntries(
                entry("amka", amka),
                entry("firstName", first),
                entry("lastName", last),
                entry("dateOfBirth", "1988-02-21"),
                entry("phone", "6933112233"),
                entry("email", (first + "." + last + "+" + amka + "@example.gr").toLowerCase()),
                entry("afm", "987654321"),
                entry("idNumber", "ΒΧ654321"),
                entry("insuranceType", "public"),
                entry("addressStreet", "Αγίου Αντωνίου 5"),
                entry("addressCity", "Ηράκλειο"),
                entry("addressPostalCode", "71305")
        );
    }

    private String loginOwner() {
        return given()
                .contentType(JSON)
                .body(Map.of("amka", TestData.DOCTOR_OWNER_AMKA, "password", TestData.DOCTOR_OWNER_PASSWORD))
                .when()
                .post("/doctors/login")
                .then()
                .statusCode(200)
                .extract()
                .path("token");
    }

    private String nextAmka() {
        return String.format("%011d", AMKA_SEQ.incrementAndGet());
    }
}
