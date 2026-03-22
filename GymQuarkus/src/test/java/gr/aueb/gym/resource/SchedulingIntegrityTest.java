package gr.aueb.gym.resource;

import gr.aueb.gym.domain.ProgramType;
import gr.aueb.gym.representation.GroupClassRepresentation;
import gr.aueb.gym.util.IntegrationBase;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.time.LocalTime;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.containsString;

@QuarkusTest
@DisplayName("Scheduling Integrity Tests")
class SchedulingIntegrityTest extends IntegrationBase {

    @Test
    @DisplayName("POST /group-classes – should fail if trainer is already booked at that time")
    void failIfTrainerBooked() {
        // From import.sql: Trainer 1 has YOGA on MONDAY at 09:00 in Room 1
        
        GroupClassRepresentation conflict = new GroupClassRepresentation();
        conflict.programType = ProgramType.SPINNING; // Different program
        conflict.weekDay = DayOfWeek.MONDAY;
        conflict.startTime = LocalTime.of(9, 0);
        conflict.trainerId = 1L; // Same trainer
        conflict.roomId = 2L;    // Different room
        conflict.gymId = 1L;
        conflict.capacity = 10;

        given()
            .contentType(ContentType.JSON)
            .body(conflict)
        .when()
            .post("/group-classes")
        .then()
            .statusCode(400)
            .body(containsString("Scheduling conflict"));
    }

    @Test
    @DisplayName("POST /group-classes – should fail if room is already booked at that time")
    void failIfRoomBooked() {
        // From import.sql: Room 1 has YOGA on MONDAY at 09:00 with Trainer 1
        
        GroupClassRepresentation conflict = new GroupClassRepresentation();
        conflict.programType = ProgramType.CROSS_TRAINING;
        conflict.weekDay = DayOfWeek.MONDAY;
        conflict.startTime = LocalTime.of(9, 0);
        conflict.trainerId = 2L; // Different trainer
        conflict.roomId = 1L;    // Same room
        conflict.gymId = 1L;
        conflict.capacity = 10;

        given()
            .contentType(ContentType.JSON)
            .body(conflict)
        .when()
            .post("/group-classes")
        .then()
            .statusCode(400)
            .body(containsString("Scheduling conflict"));
    }
}
