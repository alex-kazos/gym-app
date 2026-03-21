package gr.aueb.gym.resource;

import gr.aueb.gym.util.IntegrationBase;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.math.BigDecimal;
import gr.aueb.gym.util.Fixture;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;



@QuarkusTest
@DisplayName("Payment Endpoints")
class PaymentResourceTest extends IntegrationBase {

    // The endpoint sets billing_month to the first day of the current month
    private static final String EXPECTED_BILLING_MONTH =
            LocalDate.now().withDayOfMonth(1).format(DateTimeFormatter.ISO_LOCAL_DATE);

    @Nested
    @DisplayName("POST /payments")
    class CreatePayment {

        @Test
        @DisplayName("201 – creates a payment for an existing member and returns expected fields")
        void createsPaymentForExistingMember() {
            given()
                .contentType(ContentType.JSON)
                .body(Fixture.getPaymentRequest(4L, new BigDecimal("70.00"), "CREDIT_CARD"))
            .when()
                .post("/payments")
            .then()
                .statusCode(201)
                .contentType(ContentType.JSON)
                .body("id",          notNullValue())
                .body("memberId",    equalTo(4))
                .body("amount",      equalTo(70.0f))
                .body("status",      equalTo("PAID"))
                .body("paymentDate", equalTo(EXPECTED_BILLING_MONTH));
        }

        @Test
        @DisplayName("201 – payment status is always PAID")
        void paymentStatusIsAlwaysPaid() {
            given()
                .contentType(ContentType.JSON)
                .body(Fixture.getPaymentRequest(4L, new BigDecimal("80.00"), "CASH"))
            .when()
                .post("/payments")
            .then()
                .statusCode(201)
                .body("status", equalTo("PAID"));
        }

        @Test
        @DisplayName("201 – paymentDate is automatically set to the first day of the current month")
        void paymentDateIsFirstDayOfCurrentMonth() {
            given()
                .contentType(ContentType.JSON)
                .body(Fixture.getPaymentRequest(4L, new BigDecimal("50.00"), "DEBIT_CARD"))
            .when()
                .post("/payments")
            .then()
                .statusCode(201)
                .body("paymentDate", equalTo(EXPECTED_BILLING_MONTH));
        }

        @Test
        @DisplayName("201 – memberId in response matches the request")
        void memberIdInResponseMatchesRequest() {
            given()
                .contentType(ContentType.JSON)
                .body(Fixture.getPaymentRequest(4L, new BigDecimal("80.00"), "CREDIT_CARD"))
            .when()
                .post("/payments")
            .then()
                .statusCode(201)
                .body("memberId", equalTo(4));
        }

        @Test
        @DisplayName("201 – payment id is generated (non-null)")
        void paymentIdIsGenerated() {
            given()
                .contentType(ContentType.JSON)
                .body(Fixture.getPaymentRequest(4L, new BigDecimal("95.00"), "BANK_TRANSFER"))
            .when()
                .post("/payments")
            .then()
                .statusCode(201)
                .body("id", notNullValue());
        }

        @Test
        @DisplayName("404 – returns 404 when the member does not exist")
        void returns404ForNonExistentMember() {
            given()
                .contentType(ContentType.JSON)
                .body(Fixture.getPaymentRequest(9999L, new BigDecimal("50.00"), "CREDIT_CARD"))
            .when()
                .post("/payments")
            .then()
                .statusCode(404);
        }
    }
}
