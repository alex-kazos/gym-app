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
@DisplayName("Group Session Endpoints")
class GroupSessionResourceTest extends IntegrationBase {

    @Test
    @DisplayName("GET /group-sessions – returns list of sessions")
    void listSessions() {
        given()
            .when().get("/group-sessions")
            .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("$", hasSize(greaterThanOrEqualTo(10)));
    }

    @Test
    @DisplayName("GET /group-sessions – filters by program type")
    void filterByProgramType() {
        given()
            .queryParam("programType", "YOGA")
        .when()
            .get("/group-sessions")
        .then()
            .statusCode(200)
            .body("size()", greaterThan(0))
            .body("every { it.programType == 'YOGA' }", is(true));
    }

    @Test
    @DisplayName("GET /group-sessions – filters by date range")
    void filterByDateRange() {
        given()
            .queryParam("startDate", "2026-01-01")
            .queryParam("endDate", "2026-01-31")
        .when()
            .get("/group-sessions")
        .then()
            .statusCode(200)
            .body("size()", is(1))
            .body("[0].date", startsWith("2026-01"));
    }

    @Test
    @DisplayName("GET /group-sessions/{id} – retrieves a specific session")
    void getSession() {
        given()
        .when()
            .get("/group-sessions/1")
        .then()
            .statusCode(200)
            .body("id", equalTo(1))
            .body("date", equalTo("2026-01-05"));
    }

    @Test
    @DisplayName("GET /group-sessions/{id} – returns 404 for non-existent session")
    void getNonExistentSession() {
        given()
        .when()
            .get("/group-sessions/9999")
        .then()
            .statusCode(404);
    }

    @Test
    @DisplayName("PUT /group-sessions/{id} – updates a session")
    void updateSession() {
        given()
            .contentType(ContentType.JSON)
            .body(Map.of(
                "date", "2026-01-06",
                "time", "10:00:00",
                "capacity", 15,
                "roomId", 1
            ))
        .when()
            .put("/group-sessions/1")
        .then()
            .statusCode(200)
            .body("date", equalTo("2026-01-06"))
            .body("time", equalTo("10:00:00"))
            .body("capacity", equalTo(15))
            .body("roomId", equalTo(1));
    }

    @Test
    @DisplayName("PUT /group-sessions/{id} – returns 400 when capacity exceeds room capacity")
    void updateSessionExceedsRoomCapacity() {
        // Room 2 has capacity 10
        given()
            .contentType(ContentType.JSON)
            .body(Map.of(
                "capacity", 50,
                "roomId", 2
            ))
        .when()
            .put("/group-sessions/1")
        .then()
            .statusCode(400)
            .body(containsString("Requested capacity (50) exceeds room capacity (10)"));
    }

    @Test
    @DisplayName("DELETE /group-sessions/{id} – deletes a session")
    void deleteSession() {
        given()
        .when()
            .delete("/group-sessions/1")
        .then()
            .statusCode(204);

        given()
        .when()
            .get("/group-sessions/1")
        .then()
            .statusCode(404);
    }

    @Test
    @DisplayName("POST /group-sessions/generate – returns 400 when period exceeds one month")
    void generateSessionsTooLong() {
        given()
            .queryParam("startDate", "2026-04-01")
            .queryParam("endDate", "2026-05-15")
        .when()
            .post("/group-sessions/generate")
        .then()
            .statusCode(400)
            .body(containsString("Generation period cannot exceed one month"));
    }

    @Test
    @DisplayName("POST /group-sessions/generate – generates sessions and enrolls monthly subscribers")
    void generateSessionsAndEnroll() {
        // Generate for one week in April 2026
        // April 6, 2026 is a Monday. Group Class 1 is Yoga on Monday.
        given()
            .queryParam("startDate", "2026-04-01")
            .queryParam("endDate", "2026-04-07")
        .when()
            .post("/group-sessions/generate")
        .then()
            .statusCode(200);

        // Verify session was created for April 6 and get its ID
        int sessionId = given()
            .queryParam("startDate", "2026-04-06")
            .queryParam("endDate", "2026-04-06")
        .when()
            .get("/group-sessions")
        .then()
            .statusCode(200)
            .body("$", hasSize(1))
            .body("[0].date", equalTo("2026-04-06"))
            .body("[0].groupClassId", equalTo(1))
            .body("[0].currentBookings", greaterThanOrEqualTo(1))
            .extract().path("[0].id");

        // Verify Alice's booking exists for this session
        given()
            .when().get("/bookings")
        .then()
            .statusCode(200)
            .body("find { it.memberId == 1 && it.groupSessionId == " + sessionId + " }.bookingStatus", equalTo("CONFIRMED"));
    }
}
