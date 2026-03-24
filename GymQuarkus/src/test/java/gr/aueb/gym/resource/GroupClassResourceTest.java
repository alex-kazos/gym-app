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
import static org.hamcrest.Matchers.*;

@QuarkusTest
@DisplayName("Group Class Endpoints")
class GroupClassResourceTest extends IntegrationBase {

    @Test
    @DisplayName("GET /group-classes – returns all classes from import.sql")
    void listAllClasses() {
        given()
            .when().get("/group-classes")
            .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("$", hasSize(greaterThanOrEqualTo(3)))
                .body("programType", containsInAnyOrder("YOGA", "CROSS_TRAINING", "SPINNING"));
    }

    @Test
    @DisplayName("GET /group-classes/{id} – returns specific class details")
    void getSpecificClass() {
        given()
            .when().get("/group-classes/1")
            .then()
                .statusCode(200)
                .body("id", equalTo(1))
                .body("programType", equalTo("YOGA"))
                .body("weekDay", equalTo("MONDAY"))
                .body("startTime", startsWith("09:00"))
                .body("capacity", equalTo(15))
                .body("roomId", equalTo(1));
    }

    @Test
    @DisplayName("GET /group-classes/{id} – returns 404 for non-existent class")
    void getNonExistentClass() {
        given()
            .when().get("/group-classes/9999")
            .then()
                .statusCode(404);
    }

    @Test
    @DisplayName("POST /group-classes – creates a new recurring class")
    void createGroupClass() {
        GroupClassRepresentation rep = new GroupClassRepresentation();
        rep.programType = ProgramType.SPINNING;
        rep.weekDay = DayOfWeek.TUESDAY;
        rep.startTime = LocalTime.of(10, 30);
        rep.capacity = 10; // Changed from 12 to match Room 2 capacity (10)
        rep.trainerId = 1L;
        rep.roomId = 2L;
        rep.gymId = 1L;

        given()
            .contentType(ContentType.JSON)
            .body(rep)
        .when()
            .post("/group-classes")
        .then()
            .statusCode(201)
            .body("id", notNullValue())
            .body("programType", equalTo("SPINNING"))
            .body("weekDay", equalTo("TUESDAY"))
            .body("startTime", startsWith("10:30"))
            .body("capacity", equalTo(10));
    }

    @Test
    @DisplayName("PUT /group-classes/{id} – updates class capacity and time")
    void updateGroupClass() {
        GroupClassRepresentation rep = new GroupClassRepresentation();
        rep.programType = ProgramType.YOGA;
        rep.weekDay = DayOfWeek.MONDAY;
        rep.startTime = LocalTime.of(11, 0); // Changed from 09:00 to avoid conflict
        rep.capacity = 15;                   // Kept within Room 1 capacity (15)
        rep.trainerId = 1L;
        rep.roomId = 1L;
        rep.gymId = 1L;

        given()
            .contentType(ContentType.JSON)
            .body(rep)
        .when()
            .put("/group-classes/1")
        .then()
            .statusCode(200)
            .body("startTime", startsWith("11:00"))
            .body("capacity", equalTo(15));
    }

    @Test
    @DisplayName("DELETE /group-classes/{id} – removes a class definition")
    void deleteGroupClass() {
        // First create one to delete
        GroupClassRepresentation rep = new GroupClassRepresentation();
        rep.programType = ProgramType.YOGA;
        rep.weekDay = DayOfWeek.FRIDAY;
        rep.startTime = LocalTime.of(15, 0);
        rep.capacity = 10;
        rep.trainerId = 1L;
        rep.roomId = 1L;
        rep.gymId = 1L;

        int id = given()
            .contentType(ContentType.JSON)
            .body(rep)
            .post("/group-classes")
            .then().extract().path("id");

        // Now delete it
        given()
            .when().delete("/group-classes/" + id)
            .then().statusCode(204);

        // Verify it is gone
        given()
            .when().get("/group-classes/" + id)
            .then().statusCode(404);
    }
}
