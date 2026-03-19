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
@DisplayName("Report Endpoints")
class ReportResourceTest extends IntegrationBase {


// revenue tests

    @Nested
    @DisplayName("GET /reports/revenue")
    class RevenueReport {

        @Test
        @DisplayName("200 – returns a valid revenue report with required fields")
        void returnsRevenueReportWithRequiredFields() {
            given()
                .queryParam("month", "2026-03")
            .when()
                .get("/reports/revenue")
            .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("report_type",         equalTo("monthly_revenue"))
                .body("month",               equalTo("2026-03"))
                .body("currency",            equalTo("EUR"))
                .body("total_revenue",       notNullValue())
                .body("revenue_per_program", notNullValue())
                .body("monthly_trend",       notNullValue());
        }

        @Test
        @DisplayName("200 – January total revenue is 150.00 (Alice 70 + Bob 80)")
        void januaryTotalRevenue() {
            given()
                .queryParam("month", "2026-01")
            .when()
                .get("/reports/revenue")
            .then()
                .statusCode(200)
                .body("total_revenue", equalTo(150.0f));
        }

        @Test
        @DisplayName("200 – February total revenue is 210.00 (Alice 80 + Bob 80 + Charlie 50)")
        void februaryTotalRevenue() {
            given()
                .queryParam("month", "2026-02")
            .when()
                .get("/reports/revenue")
            .then()
                .statusCode(200)
                .body("total_revenue", equalTo(210.0f));
        }

        @Test
        @DisplayName("200 – March total revenue is 270.00 (Alice 95 + Bob 80 + Charlie 95)")
        void marchTotalRevenue() {
            given()
                .queryParam("month", "2026-03")
            .when()
                .get("/reports/revenue")
            .then()
                .statusCode(200)
                .body("total_revenue", equalTo(270.0f));
        }

        @Test
        @DisplayName("200 – revenue_per_program contains at least one entry")
        void revenuePerProgramContainsEntries() {
            given()
                .queryParam("month", "2026-03")
            .when()
                .get("/reports/revenue")
            .then()
                .statusCode(200)
                .body("revenue_per_program", hasSize(greaterThan(0)));
        }

        @Test
        @DisplayName("200 – monthly_trend contains previous_month_revenue, change_percentage and trend_direction")
        void monthlyTrendFieldsPresent() {
            given()
                .queryParam("month", "2026-02")
            .when()
                .get("/reports/revenue")
            .then()
                .statusCode(200)
                .body("monthly_trend.previous_month_revenue", notNullValue())
                .body("monthly_trend.change_percentage",      notNullValue())
                .body("monthly_trend.trend_direction",        oneOf("up", "down"));
        }

        @Test
        @DisplayName("200 – February trend is 'up' relative to January (210 > 150)")
        void februaryTrendIsUp() {
            given()
                .queryParam("month", "2026-02")
            .when()
                .get("/reports/revenue")
            .then()
                .statusCode(200)
                .body("monthly_trend.trend_direction", equalTo("up"))
                .body("monthly_trend.previous_month_revenue", equalTo(150.0f));
        }

        @Test
        @DisplayName("200 – works without a month param (defaults to current month)")
        void worksWithoutMonthParam() {
            given()
            .when()
                .get("/reports/revenue")
            .then()
                .statusCode(200)
                .body("report_type", equalTo("monthly_revenue"))
                .body("total_revenue", notNullValue());
        }

        @Test
        @DisplayName("200 – month with no data returns zero total_revenue")
        void monthWithNoDataReturnsZero() {
            given()
                .queryParam("month", "2000-01")
            .when()
                .get("/reports/revenue")
            .then()
                .statusCode(200)
                .body("total_revenue", equalTo(0));
        }
    }



// peak-hours tests

    @Nested
    @DisplayName("GET /reports/peak-hours")
    class PeakHoursReport {

        @Test
        @DisplayName("200 – returns a valid peak-hours report with required fields")
        void returnsPeakHoursReportWithRequiredFields() {
            given()
                .queryParam("month", "2026-03")
            .when()
                .get("/reports/peak-hours")
            .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("report_type",          equalTo("attendance_tracking"))
                .body("month",                equalTo("2026-03"))
                .body("total_check_ins",      notNullValue())
                .body("peak_days_by_weekday", notNullValue())
                .body("peak_time_zones",      notNullValue());
        }

        @Test
        @DisplayName("200 – peak_time_zones has exactly 4 entries (morning, afternoon, evening, night)")
        void peakTimeZonesHasFourEntries() {
            given()
                .queryParam("month", "2026-03")
            .when()
                .get("/reports/peak-hours")
            .then()
                .statusCode(200)
                .body("peak_time_zones", hasSize(4));
        }

        @Test
        @DisplayName("200 – peak_time_zones all have time_zone, time_range and average_check_ins fields")
        void peakTimeZonesHaveRequiredFields() {
            given()
                .queryParam("month", "2026-03")
            .when()
                .get("/reports/peak-hours")
            .then()
                .statusCode(200)
                .body("peak_time_zones[0].time_zone",          notNullValue())
                .body("peak_time_zones[0].time_range",         notNullValue())
                .body("peak_time_zones[0].average_check_ins",  notNullValue());
        }

        @Test
        @DisplayName("200 – peak_time_zones contain all four expected zones")
        void peakTimeZonesContainAllZones() {
            given()
                .queryParam("month", "2026-03")
            .when()
                .get("/reports/peak-hours")
            .then()
                .statusCode(200)
                .body("peak_time_zones.time_zone",
                      hasItems("morning", "afternoon", "evening", "night"));
        }

        @Test
        @DisplayName("200 – March total_check_ins is greater than 0 (seeded attendance records)")
        void marchHasCheckIns() {
            given()
                .queryParam("month", "2026-03")
            .when()
                .get("/reports/peak-hours")
            .then()
                .statusCode(200)
                .body("total_check_ins", greaterThan(0));
        }

        @Test
        @DisplayName("200 – peak_days_by_weekday contains at least one weekday entry")
        void peakDaysByWeekdayNotEmpty() {
            given()
                .queryParam("month", "2026-03")
            .when()
                .get("/reports/peak-hours")
            .then()
                .statusCode(200)
                .body("peak_days_by_weekday", hasSize(greaterThan(0)));
        }

        @Test
        @DisplayName("200 – each weekday entry has weekday and average_check_ins")
        void peakDaysByWeekdayHaveRequiredFields() {
            given()
                .queryParam("month", "2026-03")
            .when()
                .get("/reports/peak-hours")
            .then()
                .statusCode(200)
                .body("peak_days_by_weekday[0].weekday",           notNullValue())
                .body("peak_days_by_weekday[0].average_check_ins", notNullValue());
        }

        @Test
        @DisplayName("200 – month with no data returns total_check_ins of 0")
        void monthWithNoDataReturnsZeroCheckIns() {
            given()
                .queryParam("month", "2000-01")
            .when()
                .get("/reports/peak-hours")
            .then()
                .statusCode(200)
                .body("total_check_ins", equalTo(0));
        }

        @Test
        @DisplayName("200 – works without a month param (defaults to current month)")
        void worksWithoutMonthParam() {
            given()
            .when()
                .get("/reports/peak-hours")
            .then()
                .statusCode(200)
                .body("report_type", equalTo("attendance_tracking"));
        }
    }
}
