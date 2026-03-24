package gr.aueb.gym.resource;

import gr.aueb.gym.domain.ProgramType;
import gr.aueb.gym.representation.GroupClassRepresentation;
import gr.aueb.gym.representation.GroupSessionRepresentation;
import gr.aueb.gym.util.IntegrationBase;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;

@QuarkusTest
@DisplayName("Capacity Integrity Tests")
class CapacityIntegrityTest extends IntegrationBase {

    @Test
    @DisplayName("GroupClass – should fail if requested capacity exceeds room physical limit")
    void failIfClassCapacityExceedsRoom() {
        // Room 2 has capacity 10 (from import.sql)
        GroupClassRepresentation rep = new GroupClassRepresentation();
        rep.programType = ProgramType.YOGA;
        rep.weekDay = DayOfWeek.TUESDAY;
        rep.startTime = LocalTime.of(14, 0);
        rep.capacity = 15; // Exceeds 10
        rep.trainerId = 1L;
        rep.roomId = 2L;
        rep.gymId = 1L;

        given()
            .contentType(ContentType.JSON)
            .body(rep)
        .when()
            .post("/group-classes")
        .then()
            .statusCode(400)
            .body(containsString("exceeds room capacity"));
    }

    @Test
    @DisplayName("GroupSession – should fail if override capacity exceeds room physical limit")
    void failIfSessionCapacityExceedsRoom() {
        // Session 1 is in Room 1 (cap 20)
        GroupSessionRepresentation rep = new GroupSessionRepresentation();
        rep.date = LocalDate.of(2026, 1, 5);
        rep.time = LocalTime.of(9, 0);
        rep.capacity = 50; // Exceeds Room 1 (20)
        rep.roomId = 1L;

        given()
            .contentType(ContentType.JSON)
            .body(rep)
        .when()
            .put("/group-sessions/1")
        .then()
            .statusCode(400)
            .body(containsString("exceeds room capacity"));
    }

    @Test
    @DisplayName("GroupSession – should fail if lowering capacity below current enrollments")
    void failIfLoweringBelowEnrollment() {
        // Session 1 has Alice booked (1 booking)
        GroupSessionRepresentation rep = new GroupSessionRepresentation();
        rep.date = LocalDate.of(2026, 1, 5);
        rep.time = LocalTime.of(9, 0);
        rep.capacity = 0; // Below current enrollment (1)
        rep.roomId = 1L;

        given()
            .contentType(ContentType.JSON)
            .body(rep)
        .when()
            .put("/group-sessions/1")
        .then()
            .statusCode(400)
            .body(containsString("there are already 1 active bookings"));
    }

    @Test
    @DisplayName("GroupClass – should fail if updating capacity below current enrollments in active sessions")
    void failIfClassUpdateBelowEnrollment() {
        // Session 1 belongs to GroupClass 1 and has 1 booking
        GroupClassRepresentation rep = new GroupClassRepresentation();
        rep.programType = ProgramType.YOGA;
        rep.weekDay = DayOfWeek.MONDAY;
        rep.startTime = LocalTime.of(9, 0);
        rep.capacity = 0; // Below Session 1 enrollment (1)
        rep.trainerId = 1L;
        rep.roomId = 1L;
        rep.gymId = 1L;

        given()
            .contentType(ContentType.JSON)
            .body(rep)
        .when()
            .put("/group-classes/1")
        .then()
            .statusCode(400)
            .body(containsString("already has 1 active bookings"));
    }
}
