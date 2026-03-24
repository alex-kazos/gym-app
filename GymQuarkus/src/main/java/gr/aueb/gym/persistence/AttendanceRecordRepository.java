package gr.aueb.gym.persistence;

import gr.aueb.gym.domain.AttendanceRecord;
import gr.aueb.gym.domain.AttendanceStatus;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

import java.time.YearMonth;
import java.util.List;

@ApplicationScoped
public class AttendanceRecordRepository implements PanacheRepository<AttendanceRecord> {

    public List<AttendanceRecord> findByMonthAndStatus(YearMonth ym, AttendanceStatus status) {
        return find("attendanceStatus = ?1 AND YEAR(dateTime) = ?2 AND MONTH(dateTime) = ?3",
                status, ym.getYear(), ym.getMonthValue()).list();
    }
}
