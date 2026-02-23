package gr.aueb.gym.domain;

import gr.aueb.gym.util.SystemDate;
import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(name = "bookings",
        uniqueConstraints = @UniqueConstraint(
                name = "unique_booking_member_session",
                columnNames = {"member_id", "group_session_id"}))
public class Booking {

    @Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @Column(name = "date_time")
    private LocalDateTime localDateTime;

    @Enumerated(EnumType.STRING)
    @Column(name = "booking_status")
    private BookingStatus bookingStatus;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "group_session_id", referencedColumnName = "id", nullable = false)
    private GroupSession groupSession;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "member_id", referencedColumnName = "id", nullable = false)
    private Member member;

    @OneToOne(mappedBy = "booking", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private AttendanceRecord attendanceRecord;

    public Booking() {
    }

    public Booking(Long id, LocalDateTime localDateTime, BookingStatus bookingStatus, GroupSession groupSession, Member member) {
        this.id = id;
        this.localDateTime = localDateTime;
        this.bookingStatus = bookingStatus;
        this.groupSession = groupSession;
        this.member = member;
    }


    public boolean markAttendance(AttendanceStatus status) {
        if (status == null || attendanceRecord != null || groupSession == null) {
            return false;
        }

        LocalDate today = SystemDate.now();
        LocalTime now = LocalTime.now();

        if (groupSession.getDate().isAfter(today)) {
            return false;
        }

        if (groupSession.getDate().equals(today) && groupSession.getTime().isAfter(now)) {
            return false;
        }

        AttendanceRecord record = new AttendanceRecord();
        AttendanceType type = AttendanceType.GROUP_CLASS;
        record.setAttendanceType(type);
        record.setAttendanceStatus(status);
        record.setDateTime(LocalDateTime.now());
        record.setMember(this.member);
        this.setAttendanceRecord(record);
        if (this.member != null) {
            this.member.addAttendanceRecord(record);
        }
        
        return true;
    }

    public AttendanceRecord getAttendanceRecord() {
        return attendanceRecord;
    }

    public void setAttendanceRecord(AttendanceRecord attendanceRecord) {
        this.attendanceRecord = attendanceRecord;
        if (attendanceRecord != null && attendanceRecord.getBooking() != this) {
            attendanceRecord.setBooking(this);
        }
    }


    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDateTime getLocalDateTime() {
        return localDateTime;
    }

    public void setLocalDateTime(LocalDateTime localDateTime) {
        this.localDateTime = localDateTime;
    }

    public BookingStatus getBookingStatus() {
        return bookingStatus;
    }

    public void setBookingStatus(BookingStatus bookingStatus) {
        this.bookingStatus = bookingStatus;
    }

    public GroupSession getGroupSession() {
        return groupSession;
    }

    public void setGroupSession(GroupSession groupSession) {
        this.groupSession = groupSession;
    }

    public Member getMember() {
        return member;
    }

    public void setMember(Member member) {
        this.member = member;
    }

    @Override
    public final boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Booking that)) return false;
        return id != null && id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
