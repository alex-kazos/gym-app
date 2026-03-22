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
@DisplayName("Booking Endpoints")
class BookingResourceTest extends IntegrationBase {

    @Test
    @DisplayName("GET /bookings – lists all bookings")
    void listAllBookings() {
        given()
        .when()
            .get("/bookings")
        .then()
            .statusCode(200)
            .contentType(ContentType.JSON)
            .body("size()", greaterThanOrEqualTo(1));
    }

    @Test
    @DisplayName("GET /bookings/{id} – retrieves a specific booking")
    void getBooking() {
        given()
        .when()
            .get("/bookings/1")
        .then()
            .statusCode(200)
            .body("id", equalTo(1))
            .body("memberId", equalTo(1))
            .body("groupSessionId", equalTo(1));
    }

    @Test
    @DisplayName("GET /bookings/{id} – returns 404 for non-existent booking")
    void getNonExistentBooking() {
        given()
        .when()
            .get("/bookings/9999")
        .then()
            .statusCode(404);
    }

    @Test
    @DisplayName("POST /bookings – creates a manual booking for pay-per-attendance member")
    void createManualBooking() {
        // Charlie (id=3) has pay-per-attendance for Cross Training (gc id=2)
        // Session 2 is Cross Training on 2026-02-04
        // Charlie's subscription starts on 2026-02-01
        
        given()
            .contentType(ContentType.JSON)
            .body(Map.of(
                "memberId", 3,
                "groupSessionId", 2
            ))
        .when()
            .post("/bookings")
        .then()
            .statusCode(201)
            .body("memberId", equalTo(3))
            .body("groupSessionId", equalTo(2))
            .body("bookingStatus", equalTo("CONFIRMED"));
    }

    @Test
    @DisplayName("POST /bookings – returns 400 when member not found")
    void createBookingMemberNotFound() {
        given()
            .contentType(ContentType.JSON)
            .body(Map.of(
                "memberId", 9999,
                "groupSessionId", 2
            ))
        .when()
            .post("/bookings")
        .then()
            .statusCode(400)
            .body(containsString("Member not found"));
    }

    @Test
    @DisplayName("POST /bookings – returns 400 when session not found")
    void createBookingSessionNotFound() {
        given()
            .contentType(ContentType.JSON)
            .body(Map.of(
                "memberId", 3,
                "groupSessionId", 9999
            ))
        .when()
            .post("/bookings")
        .then()
            .statusCode(400)
            .body(containsString("Group session not found"));
    }

    @Test
    @DisplayName("POST /bookings – returns 400 when member already has a booking")
    void createDuplicateBooking() {
        // Alice (id=1) already has booking 1 for session 1
        given()
            .contentType(ContentType.JSON)
            .body(Map.of(
                "memberId", 1,
                "groupSessionId", 1
            ))
        .when()
            .post("/bookings")
        .then()
            .statusCode(400)
            .body(containsString("Member already has a booking for this session"));
    }

    @Test
    @DisplayName("POST /bookings – returns 400 when member has no active subscription for the date")
    void createBookingNoActiveSubscription() {
        // Dave (id=4) has no active base subscription in imports (only register_request)
        given()
            .contentType(ContentType.JSON)
            .body(Map.of(
                "memberId", 4,
                "groupSessionId", 1
            ))
        .when()
            .post("/bookings")
        .then()
            .statusCode(400)
            .body(containsString("Member does not have an active base subscription for this date"));
    }

    @Test
    @DisplayName("DELETE /bookings/{id} – cancels a booking")
    void cancelBooking() {
        // Alice (id=1) has booking 1 for session 1
        given()
        .when()
            .delete("/bookings/1")
        .then()
            .statusCode(204);

        // Verify it's gone
        given()
        .when()
            .get("/bookings/1")
        .then()
            .statusCode(404);
    }

    @Test
    @DisplayName("DELETE /bookings/{id} – returns 404 for non-existent booking")
    void cancelNonExistentBooking() {
        given()
        .when()
            .delete("/bookings/9999")
        .then()
            .statusCode(404);
    }
}
