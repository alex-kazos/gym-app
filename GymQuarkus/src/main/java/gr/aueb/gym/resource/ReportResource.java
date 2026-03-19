package gr.aueb.gym.resource;

import gr.aueb.gym.domain.*;
import gr.aueb.gym.persistence.AttendanceRecordRepository;
import gr.aueb.gym.persistence.PaymentRepository;
import gr.aueb.gym.resource.dto.PeakHoursReportResponse;
import gr.aueb.gym.resource.dto.RevenueReportResponse;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.QueryParam;
import jakarta.ws.rs.core.MediaType;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@Path("reports")
@Produces(MediaType.APPLICATION_JSON)
@RequestScoped
public class ReportResource {

    @Inject
    PaymentRepository paymentRepository;

    @Inject
    AttendanceRecordRepository attendanceRecordRepository;

    @GET
    @Path("/revenue")
    public RevenueReportResponse getRevenueReport(@QueryParam("month") String monthStr) {
        if (monthStr == null) {
            monthStr = YearMonth.now().toString();
        }
        YearMonth currentYM = YearMonth.parse(monthStr);
        LocalDate startOfMonth = currentYM.atDay(1);
        
        List<Payment> currentPayments = paymentRepository.findPaidPaymentsWithDetails(startOfMonth);
        BigDecimal totalRevenue = currentPayments.stream()
                .map(Payment::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        Map<ProgramType, BigDecimal> revenuePerProgram = new HashMap<>();
        for (ProgramType type : ProgramType.values()) {
            revenuePerProgram.put(type, BigDecimal.ZERO);
        }

        // Logic to breakdown revenue per program
        for (Payment p : currentPayments) {
            Member m = p.getMember();
            List<Booking> bookings = new ArrayList<>(m.getBookings());
            for (Subscription s : m.getSubscriptions()) {
                if (!s.getStartDate().isAfter(currentYM.atEndOfMonth()) && !s.getEndDate().isBefore(startOfMonth)) {
                    for (GroupClassSubscription gcs : s.getGroupSubscriptions()) {
                        BigDecimal fee = gcs.calculateFee(bookings, startOfMonth);
                        revenuePerProgram.merge(gcs.getGroupClass().getProgramType(), fee, BigDecimal::add);
                    }
                }
            }
        }

        RevenueReportResponse response = new RevenueReportResponse();
        response.month = monthStr;
        response.total_revenue = totalRevenue;
        response.revenue_per_program = revenuePerProgram.entrySet().stream()
                .map(e -> new RevenueReportResponse.ProgramRevenue(e.getKey().name().toLowerCase(), e.getKey().name(), e.getValue()))
                .collect(Collectors.toList());

        // Monthly Trend
        YearMonth prevYM = currentYM.minusMonths(1);
        List<Payment> prevPayments = paymentRepository.findPaidPaymentsWithDetails(prevYM.atDay(1));
        BigDecimal prevRevenue = prevPayments.stream()
                .map(Payment::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        response.monthly_trend = new RevenueReportResponse.MonthlyTrend();
        response.monthly_trend.previous_month_revenue = prevRevenue;
        if (prevRevenue.compareTo(BigDecimal.ZERO) > 0) {
            response.monthly_trend.change_percentage = totalRevenue.subtract(prevRevenue)
                    .divide(prevRevenue, 4, RoundingMode.HALF_UP)
                    .multiply(new BigDecimal("100")).doubleValue();
        } else {
            response.monthly_trend.change_percentage = totalRevenue.compareTo(BigDecimal.ZERO) > 0 ? 100.0 : 0.0;
        }
        response.monthly_trend.trend_direction = totalRevenue.compareTo(prevRevenue) >= 0 ? "up" : "down";

        return response;
    }

    @GET
    @Path("/peak-hours")
    public PeakHoursReportResponse getPeakHoursReport(@QueryParam("month") String monthStr) {
        if (monthStr == null) monthStr = YearMonth.now().toString();
        YearMonth ym = YearMonth.parse(monthStr);
        
        List<AttendanceRecord> records = attendanceRecordRepository.findByMonthAndStatus(ym,AttendanceStatus.ATTENDED);
        List<AttendanceRecord> monthRecords = records.stream()
                .filter(r -> YearMonth.from(r.getDateTime()).equals(ym))
                .collect(Collectors.toList());

        PeakHoursReportResponse response = new PeakHoursReportResponse();
        response.month = monthStr;
        response.total_check_ins = monthRecords.size();

        // Peak Days
        Map<String, Long> checkInsByDay = monthRecords.stream()
                .collect(Collectors.groupingBy(r -> r.getDateTime().getDayOfWeek().name(), Collectors.counting()));
        
        response.peak_days_by_weekday = checkInsByDay.entrySet().stream()
                .map(e -> new PeakHoursReportResponse.PeakDay(e.getKey().substring(0,1).toUpperCase() + e.getKey().substring(1).toLowerCase(), e.getValue()))
                .collect(Collectors.toList());

        // Peak Time Zones
        // Morning 06:00 - 12:00
        // Afternoon 12:00 - 17:00
        // Evening 17:00 - 21:00
        // Night 21:00 - 00:00
        Map<String, Long> zonesCount = new HashMap<>();
        zonesCount.put("morning", 0L);
        zonesCount.put("afternoon", 0L);
        zonesCount.put("evening", 0L);
        zonesCount.put("night", 0L);

        for (AttendanceRecord r : monthRecords) {
            int h = r.getDateTime().getHour();
            if (h >= 6 && h < 12) zonesCount.merge("morning", 1L, Long::sum);
            else if (h >= 12 && h < 17) zonesCount.merge("afternoon", 1L, Long::sum);
            else if (h >= 17 && h < 21) zonesCount.merge("evening", 1L, Long::sum);
            else if (h >= 21 || h < 6) zonesCount.merge("night", 1L, Long::sum);
        }

        response.peak_time_zones = new ArrayList<>();
        response.peak_time_zones.add(new PeakHoursReportResponse.PeakTimeZone("morning", "06:00-12:00", zonesCount.get("morning")));
        response.peak_time_zones.add(new PeakHoursReportResponse.PeakTimeZone("afternoon", "12:00-17:00", zonesCount.get("afternoon")));
        response.peak_time_zones.add(new PeakHoursReportResponse.PeakTimeZone("evening", "17:00-21:00", zonesCount.get("evening")));
        response.peak_time_zones.add(new PeakHoursReportResponse.PeakTimeZone("night", "21:00-00:00", zonesCount.get("night")));

        return response;
    }
}
