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
@DisplayName("Trainer Endpoints")
class TrainerResourceTest extends IntegrationBase {

    @Test
    @DisplayName("GET /trainers – lists all trainers")
    void listAllTrainers() {
        given()
        .when()
            .get("/trainers")
        .then()
            .statusCode(200)
            .contentType(ContentType.JSON)
            .body("size()", is(2))
            .body("firstName", containsInAnyOrder("Jack", "Jane"));
    }

    @Test
    @DisplayName("GET /trainers/{id} – retrieves a specific trainer")
    void getTrainer() {
        given()
        .when()
            .get("/trainers/1")
        .then()
            .statusCode(200)
            .body("id", equalTo(1))
            .body("firstName", equalTo("Jack"))
            .body("lastName", equalTo("Black"))
            .body("email", equalTo("jack.black@gym.com"))
            .body("specialty", equalTo("GROUP_TRAINER"));
    }

    @Test
    @DisplayName("GET /trainers/{id} – returns 404 for non-existent trainer")
    void getNonExistentTrainer() {
        given()
        .when()
            .get("/trainers/9999")
        .then()
            .statusCode(404);
    }

    @Test
    @DisplayName("POST /trainers – creates a new trainer")
    void createTrainer() {
        given()
            .contentType(ContentType.JSON)
            .body(Map.of(
                "firstName", "New",
                "lastName", "Trainer",
                "email", "new.trainer@gym.com",
                "specialty", "GROUP_TRAINER"
            ))
        .when()
            .post("/trainers")
        .then()
            .statusCode(201)
            .body("id", notNullValue())
            .body("firstName", equalTo("New"))
            .body("lastName", equalTo("Trainer"))
            .body("email", equalTo("new.trainer@gym.com"))
            .body("specialty", equalTo("GROUP_TRAINER"));
    }

    @Test
    @DisplayName("PUT /trainers/{id} – updates trainer info")
    void updateTrainer() {
        given()
            .contentType(ContentType.JSON)
            .body(Map.of(
                "firstName", "Jack Updated",
                "lastName", "Black",
                "email", "jack.updated@gym.com"
            ))
        .when()
            .put("/trainers/1")
        .then()
            .statusCode(200)
            .body("firstName", equalTo("Jack Updated"))
            .body("email", equalTo("jack.updated@gym.com"));
    }

    @Test
    @DisplayName("DELETE /trainers/{id} – removes a trainer")
    void deleteTrainer() {
        given()
        .when()
            .delete("/trainers/2")
        .then()
            .statusCode(204);

        // Verify it's gone
        given()
        .when()
            .get("/trainers/2")
        .then()
            .statusCode(404);
    }

    @Test
    @DisplayName("DELETE /trainers/{id} – returns 404 for non-existent trainer")
    void deleteNonExistentTrainer() {
        given()
        .when()
            .delete("/trainers/9999")
        .then()
            .statusCode(404);
    }
}
