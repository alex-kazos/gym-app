package gr.aueb.gym.persistence;

import gr.aueb.gym.domain.AttendanceRecord;
import gr.aueb.gym.domain.AttendanceStatus;
import jakarta.persistence.EntityTransaction;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class AttendanceRecordJPATest extends JPATest {

    @Test
    public void testAttendanceRecordCRUD() {
        EntityTransaction tx = em.getTransaction();
        tx.begin();
        List<AttendanceRecord> attendanceRecords = em
                .createQuery("select a from AttendanceRecord a", AttendanceRecord.class).getResultList();
        assertEquals(1, attendanceRecords.size());
        AttendanceRecord attendanceRecord = attendanceRecords.get(0);

        // Update
        attendanceRecord.setAttendanceStatus(AttendanceStatus.NO_SHOW);
        em.merge(attendanceRecord);
        tx.commit();

        tx.begin();
        AttendanceRecord updatedAttendanceRecord = em.find(AttendanceRecord.class, attendanceRecord.getId());
        assertEquals(AttendanceStatus.NO_SHOW, updatedAttendanceRecord.getAttendanceStatus());
        tx.commit();
    }

    @Test
    public void testFetchAttendanceWithBookingAndMember() {
        List<AttendanceRecord> results = em
                .createQuery("select a from AttendanceRecord a join fetch a.member left join fetch a.booking",
                        AttendanceRecord.class)
                .getResultList();
        assertEquals(1, results.size());
        AttendanceRecord record = results.get(0);

        assertNotNull(record.getMember());
        assertEquals("Alice", record.getMember().getPersonalInfo().getFirstName());

        assertNotNull(record.getBooking());
    }
}
