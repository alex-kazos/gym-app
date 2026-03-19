package gr.aueb.gym.resource;

import gr.aueb.gym.util.IntegrationBase;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;


@QuarkusTest
@DisplayName("Subscription Endpoints")
class SubscriptionResourceTest extends IntegrationBase {


// GET Tests

    @Nested
    @DisplayName("GET /members/{id}/subscriptions")
    class GetSubscriptions {

        @Test
        @DisplayName("200 – returns active subscriptions for an existing member")
        void returnsSubscriptionsForExistingMember() {
            given()
                .when().get("/members/1/subscriptions")
                .then()
                    .statusCode(200)
                    .contentType(ContentType.JSON)
                    .body("$", hasSize(greaterThanOrEqualTo(1)))
                    .body("[0].memberId", equalTo(1))
                    .body("[0].status", notNullValue());
        }

        @Test
        @DisplayName("200 – subscription fields are all present")
        void subscriptionFieldsArePresent() {
            given()
                .when().get("/members/1/subscriptions")
                .then()
                    .statusCode(200)
                    .body("[0].id",          notNullValue())
                    .body("[0].memberId",     equalTo(1))
                    .body("[0].startDate",   notNullValue())
                    .body("[0].endDate",     notNullValue())
                    .body("[0].status",      notNullValue())
                    .body("[0].monthlyFee",  notNullValue());
        }

        @Test
        @DisplayName("200 – Alice's subscription has status ACTIVE and monthly fee 50.00")
        void aliceHasActiveSubscriptionWith50Fee() {
            given()
                .when().get("/members/1/subscriptions")
                .then()
                    .statusCode(200)
                    .body("[0].status", equalTo("ACTIVE"))
                    .body("[0].monthlyFee", equalTo(50.0f));
        }

        @Test
        @DisplayName("404 – returns 404 for a non-existent member")
        void returns404ForNonExistentMember() {
            given()
                .when().get("/members/9999/subscriptions")
                .then()
                    .statusCode(404);
        }
    }


// POST tests

    @Nested
    @DisplayName("POST /members/{id}/subscriptions")
    class AddSubscription {

        private static final String NON_OVERLAPPING_BODY = """
                {
                  "startDate": "2027-01-01",
                  "endDate":   "2027-12-31",
                  "monthlyFee": 60.00
                }
                """;

        private static final String OVERLAPPING_BODY = """
                {
                  "startDate": "2026-06-01",
                  "endDate":   "2026-09-30",
                  "monthlyFee": 60.00
                }
                """;

        @Test
        @DisplayName("201 – creates a non-overlapping subscription for an accepted member")
        void createsNonOverlappingSubscription() {
            given()
                .contentType(ContentType.JSON)
                .body(NON_OVERLAPPING_BODY)
            .when()
                .post("/members/1/subscriptions")
            .then()
                .statusCode(201)
                .contentType(ContentType.JSON)
                .body("id",          notNullValue())
                .body("memberId",    equalTo(1))
                .body("startDate",   equalTo("2027-01-01"))
                .body("endDate",     equalTo("2027-12-31"))
                .body("status",      equalTo("ACTIVE"))
                .body("monthlyFee",  equalTo(60.0f));
        }

        @Test
        @DisplayName("400 – rejects a subscription that overlaps an existing ACTIVE one")
        void rejectsOverlappingSubscription() {
            given()
                .contentType(ContentType.JSON)
                .body(OVERLAPPING_BODY)
            .when()
                .post("/members/1/subscriptions")
            .then()
                .statusCode(400);
        }

        @Test
        @DisplayName("404 – returns 404 when member does not exist")
        void returns404ForNonExistentMember() {
            given()
                .contentType(ContentType.JSON)
                .body(NON_OVERLAPPING_BODY)
            .when()
                .post("/members/9999/subscriptions")
            .then()
                .statusCode(404);
        }

        @Test
        @DisplayName("201 – multiple non-overlapping subscriptions can be added sequentially")
        void multipleNonOverlappingSubscriptionsAccepted() {
            // First non-overlapping sub
            given()
                .contentType(ContentType.JSON)
                .body(NON_OVERLAPPING_BODY)
            .when()
                .post("/members/2/subscriptions")
            .then()
                .statusCode(201);

            // A second subscription with different, non-overlapping dates
            String secondBody = """
                    {
                      "startDate": "2028-01-01",
                      "endDate":   "2028-06-30",
                      "monthlyFee": 55.00
                    }
                    """;

            given()
                .contentType(ContentType.JSON)
                .body(secondBody)
            .when()
                .post("/members/2/subscriptions")
            .then()
                .statusCode(201);
        }
    }
}
