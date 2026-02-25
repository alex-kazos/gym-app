package gr.aueb.gym.domain;

import gr.aueb.gym.util.SystemDateStub;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.*;

class BookingTest {

    private LocalDate now = LocalDate.of(2024, 5, 20);
    private LocalDate sessionDate = LocalDate.of(2024, 5, 22);

    private Member member;
    private GroupSession session;
    private Room room;
    private GroupClass pilates;
    private Subscription subscription;

    @BeforeEach
    void setup() {
        SystemDateStub.setStub(now);

        member = createValidMember(1L);

        room = new Room();
        room.setCapacity(10);

        pilates = new GroupClass();
        pilates.setCapacity(15);
        pilates.setProgramType(ProgramType.PILATES);

        session = new GroupSession();
        session.setId(100L);
        session.setDate(sessionDate);
        session.setTime(LocalTime.of(18, 0));
        session.setRoom(room);
        session.setGroupClass(pilates);

        subscription = new Subscription();
        subscription.setStartDate(now.minusDays(5));
        subscription.setEndDate(now.plusMonths(1));
        subscription.setStatus(SubscriptionStatus.ACTIVE);

        GroupMonthlySubscription groupSub = new GroupMonthlySubscription();
        groupSub.setGroupClass(pilates);
        subscription.addGroupSubscriptions(groupSub);

        member.addSubscription(subscription);
    }

    // ---------------------------------------------------------
    // Booking rules
    // ---------------------------------------------------------

    @Test
    void allowValidBooking() {
        Booking booking = new Booking();
        booking.setGroupSession(session);

        boolean result = member.addBooking(booking);

        assertTrue(result);
        assertEquals(1, member.getBookings().size());
        assertEquals(1, session.getBookings().size());
    }

    @Test
    void denyDuplicateBookingForSameMember() {
        Booking first = new Booking();
        first.setGroupSession(session);

        Booking second = new Booking();
        second.setGroupSession(session);

        assertTrue(member.addBooking(first));
        assertFalse(member.addBooking(second));

        assertEquals(1, session.getBookings().size());
    }

    @Test
    void denyBookingWithoutActiveSubscription() {
        subscription.setStatus(SubscriptionStatus.EXPIRED);

        Booking booking = new Booking();
        booking.setGroupSession(session);

        assertFalse(member.addBooking(booking));
    }

    @Test
    void denyBookingWhenSessionIsFull() {
        room.setCapacity(5);

        for (int i = 0; i < 5; i++) {
            Member m = createValidMember((long) i + 10);
            m.addSubscription(subscription);

            Booking booking = new Booking();
            booking.setGroupSession(session);

            assertTrue(m.addBooking(booking));
        }

        Booking extra = new Booking();
        extra.setGroupSession(session);

        assertFalse(member.addBooking(extra));
        assertEquals(5, session.getBookings().size());
    }

    // ---------------------------------------------------------
    // Attendance rules
    // ---------------------------------------------------------

    @Test
    void allowAttendanceForPastSession() {
        session.setDate(now.minusDays(1));

        Booking booking = new Booking();
        booking.setGroupSession(session);
        member.addBooking(booking);

        boolean marked = booking.markAttendance(AttendanceStatus.ATTENDED);

        assertTrue(marked);
        assertNotNull(booking.getAttendanceRecord());
    }

    @Test
    void denyAttendanceForFutureSession() {
        Booking booking = new Booking();
        booking.setGroupSession(session);
        member.addBooking(booking);

        boolean marked = booking.markAttendance(AttendanceStatus.ATTENDED);

        assertFalse(marked);
        assertNull(booking.getAttendanceRecord());
    }

    // ✅ 1.3 groupSession == null
    @Test
    void denyAttendanceWhenGroupSessionIsNull() {
        Booking booking = new Booking();
        booking.setGroupSession(null);

        boolean marked = booking.markAttendance(AttendanceStatus.ATTENDED);

        assertFalse(marked);
        assertNull(booking.getAttendanceRecord());
    }

    // ---------------------------------------------------------
    // Equality rules (αυτό που σου είπαν)
    // ---------------------------------------------------------

    @Test
    void bookingsWithSameIdShouldBeEqual() {
        Booking b1 = new Booking();
        Booking b2 = new Booking();

        b1.setId(10L);
        b2.setId(10L);

        assertEquals(b1, b2);
    }

    @Test
    void bookingsWithDifferentIdShouldNotBeEqual() {
        Booking b1 = new Booking();
        Booking b2 = new Booking();

        b1.setId(10L);
        b2.setId(20L);

        assertNotEquals(b1, b2);
    }

    @Test
    void bookingsWithNullIdShouldNotBeEqual() {
        Booking b1 = new Booking();
        Booking b2 = new Booking();

        assertNotEquals(b1, b2);
    }

    // ---------------------------------------------------------
    // Helpers
    // ---------------------------------------------------------

    private Member createValidMember(Long id) {
        Member m = new Member();
        m.setId(id);
        m.setBookings(new HashSet<>());
        m.setSubscriptions(new HashSet<>());

        RegisterRequest req = new RegisterRequest();
        req.setDecision(DecisionType.ACCEPTED);
        m.addRegisterRequest(req);

        return m;
    }
}