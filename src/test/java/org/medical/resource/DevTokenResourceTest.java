package org.medical.resource;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.notNullValue;

@QuarkusTest
class DevTokenResourceTest {

    @Test
    void devAuditTokenAvailableInTestProfile() {
        given()
                .when()
                .get("/dev/audit-token")
                .then()
                .statusCode(200)
                .body("token", notNullValue());
    }
}
