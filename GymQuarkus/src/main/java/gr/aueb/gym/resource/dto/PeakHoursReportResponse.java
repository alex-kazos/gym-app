package gr.aueb.gym.resource.dto;

import java.util.List;

public class PeakHoursReportResponse {
    public String report_type = "attendance_tracking";
    public String month;
    public long total_check_ins;
    public List<PeakDay> peak_days_by_weekday;
    public List<PeakTimeZone> peak_time_zones;

    public static class PeakDay {
        public String weekday;
        public long average_check_ins;

        public PeakDay(String day, long avg) {
            this.weekday = day;
            this.average_check_ins = avg;
        }
    }

    public static class PeakTimeZone {
        public String time_zone;
        public String time_range;
        public long average_check_ins;

        public PeakTimeZone(String zone, String range, long avg) {
            this.time_zone = zone;
            this.time_range = range;
            this.average_check_ins = avg;
        }
    }
}
