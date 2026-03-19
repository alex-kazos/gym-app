package gr.aueb.gym.resource.dto;

import java.math.BigDecimal;
import java.util.List;

public class RevenueReportResponse {
    public String report_type = "monthly_revenue";
    public String month;
    public String currency = "EUR";
    public BigDecimal total_revenue;
    public List<ProgramRevenue> revenue_per_program;
    public MonthlyTrend monthly_trend;

    public static class ProgramRevenue {
        public String program_id;
        public String program_name;
        public BigDecimal revenue;

        public ProgramRevenue(String id, String name, BigDecimal rev) {
            this.program_id = id;
            this.program_name = name;
            this.revenue = rev;
        }
    }

    public static class MonthlyTrend {
        public BigDecimal previous_month_revenue;
        public double change_percentage;
        public String trend_direction;
    }
}
