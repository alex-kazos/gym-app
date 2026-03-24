package gr.aueb.gym.resource;

import gr.aueb.gym.util.IntegrationBase;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@QuarkusTest
@DisplayName("Register Request Endpoints")
class RegisterRequestResourceTest extends IntegrationBase {

    @Test
    @DisplayName("GET /register-requests/pending – returns empty when all requests are accepted")
    void listPendingRequestsEmpty() {
        given()
        .when()
            .get("/register-requests/pending")
        .then()
            .statusCode(200)
            .contentType(ContentType.JSON)
            .body("size()", is(0));
    }

    @Test
    @DisplayName("GET /register-requests/pending – returns requests with DecisionType.PENDING")
    void listPendingRequests() {
        // Create a new member which creates a pending request
        given()
            .contentType(ContentType.JSON)
            .body(Map.of(
                "firstName", "John",
                "lastName", "Pending",
                "email", "pending@example.com"
            ))
        .when()
            .post("/members")
        .then()
            .statusCode(201);

        // Verify it shows up in pending
        given()
        .when()
            .get("/register-requests/pending")
        .then()
            .statusCode(200)
            .contentType(ContentType.JSON)
            .body("size()", is(1))
            .body("[0].member.email", equalTo("pending@example.com"))
            .body("[0].decision", equalTo("PENDING"));
    }

    @Test
    @DisplayName("GET /register-requests/{id} – retrieves a specific request")
    void getRegisterRequest() {
        given()
        .when()
            .get("/register-requests/1")
        .then()
            .statusCode(200)
            .body("id", equalTo(1))
            .body("decision", equalTo("ACCEPTED"))
            .body("member.id", equalTo(1));
    }

    @Test
    @DisplayName("GET /register-requests/{id} – returns 404 for non-existent request")
    void getNonExistentRequest() {
        given()
        .when()
            .get("/register-requests/9999")
        .then()
            .statusCode(404);
    }

    @Test
    @DisplayName("POST /register-requests/{id}/accept – accepts a pending request")
    void acceptRequest() {
        // Create a pending request
        int requestId = given()
            .contentType(ContentType.JSON)
            .body(Map.of(
                "firstName", "Alice",
                "lastName", "Accept",
                "email", "alice.accept@example.com"
            ))
            .post("/members")
            .then()
                .statusCode(201)
                .extract().path("id");

        // Accept it
        given()
        .when()
            .post("/register-requests/" + requestId + "/accept")
        .then()
            .statusCode(200)
            .body("id", equalTo(requestId))
            .body("decision", equalTo("ACCEPTED"));

        // Verify it is no longer pending
        given()
        .when()
            .get("/register-requests/pending")
        .then()
            .statusCode(200)
            .body("size()", is(0));
    }

    @Test
    @DisplayName("POST /register-requests/{id}/decline – declines a pending request")
    void declineRequest() {
        // Create a pending request
        int requestId = given()
            .contentType(ContentType.JSON)
            .body(Map.of(
                "firstName", "Bob",
                "lastName", "Decline",
                "email", "bob.decline@example.com"
            ))
            .post("/members")
            .then()
                .statusCode(201)
                .extract().path("id");

        // Decline it
        given()
        .when()
            .post("/register-requests/" + requestId + "/decline")
        .then()
            .statusCode(200)
            .body("id", equalTo(requestId))
            .body("decision", equalTo("REJECTED"));

        // Verify it is no longer pending
        given()
        .when()
            .get("/register-requests/pending")
        .then()
            .statusCode(200)
            .body("size()", is(0));
    }

    @Test
    @DisplayName("POST /register-requests/{id}/accept – returns 404 for non-existent request")
    void acceptNonExistentRequest() {
        given()
        .when()
            .post("/register-requests/9999/accept")
        .then()
            .statusCode(404);
    }

    @Test
    @DisplayName("POST /register-requests/{id}/decline – returns 404 for non-existent request")
    void declineNonExistentRequest() {
        given()
        .when()
            .post("/register-requests/9999/decline")
        .then()
            .statusCode(404);
    }
}
