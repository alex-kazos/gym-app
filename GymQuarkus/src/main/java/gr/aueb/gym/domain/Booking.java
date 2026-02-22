package gr.aueb.gym.domain;

import jakarta.persistence.*;

import java.time.LocalDateTime;
import java.util.Objects;

@Entity
@Table(name = "bookings")
public class Booking {

    @Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @Column(name = "date_time")
    private LocalDateTime localDateTime;

    /// TODO enum
    @Column(name = "booking_status")
    private String bookingStatus;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "group_session_id", referencedColumnName = "id", nullable = false)
    private GroupSession groupSession;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "member_id", referencedColumnName = "id", nullable = false)
    private Member member;


    public Booking() {
    }

    public Booking(Long id, LocalDateTime localDateTime, String bookingStatus, GroupSession groupSession, Member member) {
        this.id = id;
        this.localDateTime = localDateTime;
        this.bookingStatus = bookingStatus;
        this.groupSession = groupSession;
        this.member = member;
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

    public String getBookingStatus() {
        return bookingStatus;
    }

    public void setBookingStatus(String bookingStatus) {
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
        if (!(o instanceof Booking booking)) return false;

        return Objects.equals(id, booking.id) && Objects.equals(localDateTime, booking.localDateTime) && Objects.equals(bookingStatus, booking.bookingStatus) && Objects.equals(groupSession, booking.groupSession) && Objects.equals(member, booking.member);
    }

    @Override
    public int hashCode() {
        int result = Objects.hashCode(id);
        result = 31 * result + Objects.hashCode(localDateTime);
        result = 31 * result + Objects.hashCode(bookingStatus);
        result = 31 * result + Objects.hashCode(groupSession);
        result = 31 * result + Objects.hashCode(member);
        return result;
    }
}
