package gr.aueb.gym.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.*;

class GroupSessionTest {

    GroupSession session;
    Room room;
    GroupClass groupClass;
    Member member1;
    Member member2;
    Member member3;

    @BeforeEach
    void setup() {
        // ---- Room ----
        room = new Room();
        room.setId(1L);
        room.setRoomName("Studio A");
        room.setCapacity(2);

        // ---- Trainer & GroupClass ----
        Trainer trainer = new Trainer();
        trainer.setId(1L);

        groupClass = new GroupClass();
        groupClass.setId(1L);
        groupClass.setCapacity(5);
        groupClass.setTrainer(trainer);

        // ---- Session ----
        session = new GroupSession();
        session.setId(100L);
        session.setDate(LocalDate.now().plusDays(1));
        session.setTime(LocalTime.of(18, 0));
        session.setRoom(room);
        session.setGroupClass(groupClass);

        // ---- Members ----
        member1 = createValidMember(10L);
        member2 = createValidMember(11L);
        member3 = createValidMember(12L);
    }

    // -------------------------------------------------
    // Construction / Invariants
    // -------------------------------------------------

    @Test
    void denySessionWithoutRoom() {
        GroupSession groupSession = new GroupSession();
        assertThrows(IllegalArgumentException.class,
                () -> groupSession.setRoom(null));
    }

    // -------------------------------------------------
    // Capacity rules
    // -------------------------------------------------

    @Test
    void allowBookingWhenSeatsAvailable() {
        Booking booking = new Booking();
        booking.setGroupSession(session);

        assertTrue(member1.addBooking(booking));
        assertFalse(session.isFull());
    }

    @Test
    void denyBookingWhenSessionIsFull() {
        Booking b1 = new Booking();
        b1.setGroupSession(session);
        assertTrue(member1.addBooking(b1));

        Booking b2 = new Booking();
        b2.setGroupSession(session);
        assertTrue(member2.addBooking(b2));

        assertTrue(session.isFull());

        Booking b3 = new Booking();
        b3.setGroupSession(session);
        assertFalse(member3.addBooking(b3));
    }

    @Test
    void allowBookingAfterSeatIsFreed() {
        Booking b1 = new Booking();
        b1.setGroupSession(session);
        member1.addBooking(b1);

        Booking b2 = new Booking();
        b2.setGroupSession(session);
        member2.addBooking(b2);

        assertTrue(session.isFull());

        session.removeBooking(b1);

        assertFalse(session.isFull());

        Booking b3 = new Booking();
        b3.setGroupSession(session);
        assertTrue(member3.addBooking(b3));
    }

    // -------------------------------------------------
    // Relationship integrity
    // -------------------------------------------------

    @Test
    void addingBookingUpdatesBothSides() {
        Booking booking = new Booking();
        booking.setGroupSession(session);

        assertTrue(member1.addBooking(booking));

        assertTrue(session.getBookings().contains(booking));
        assertEquals(session, booking.getGroupSession());
        assertEquals(member1, booking.getMember());
    }

    @Test
    void removingBookingUpdatesBothSides() {
        Booking booking = new Booking();
        booking.setGroupSession(session);
        member1.addBooking(booking);

        assertTrue(session.getBookings().contains(booking));

        session.removeBooking(booking);

        assertFalse(session.getBookings().contains(booking));
        assertNull(booking.getGroupSession());
    }

    // -------------------------------------------------
    // Equality / HashCode
    // -------------------------------------------------

    @Test
    void sessionsWithSameIdShouldBeEqual() {
        GroupSession s1 = new GroupSession();
        GroupSession s2 = new GroupSession();

        s1.setId(1L);
        s2.setId(1L);

        assertEquals(s1, s2);
    }

    @Test
    void sessionsWithDifferentIdShouldNotBeEqual() {
        GroupSession s1 = new GroupSession();
        GroupSession s2 = new GroupSession();

        s1.setId(1L);
        s2.setId(2L);

        assertNotEquals(s1, s2);
    }

    @Test
    void sessionsWithNullIdShouldNotBeEqual() {
        GroupSession s1 = new GroupSession();
        GroupSession s2 = new GroupSession();

        assertNotEquals(s1, s2);
    }

    // -------------------------------------------------
    // canBook branch coverage
    // -------------------------------------------------

    @Test
    void cannotBookWhenMemberIsNull() {
        assertFalse(session.canBook(null));
    }

    @Test
    void cannotBookWhenSessionIsFull() {
        Booking b1 = new Booking();
        b1.setGroupSession(session);
        member1.addBooking(b1);

        Booking b2 = new Booking();
        b2.setGroupSession(session);
        member2.addBooking(b2);

        assertTrue(session.isFull());
        assertFalse(session.canBook(member3));
    }

    @Test
    void cannotBookWithoutSubscription() {
        Member m = createValidMember(20L);
        m.getSubscriptions().clear();

        assertFalse(session.canBook(m));
    }

    @Test
    void cannotBookWithoutGroupClassSubscription() {
        Member m = createValidMember(21L);
        // remove group subscriptions
        m.getSubscriptions().forEach(s -> s.getGroupSubscriptions().clear());

        assertFalse(session.canBook(m));
    }

    @Test
    void cannotBookTwiceForSameMember() {
        Booking b1 = new Booking();
        b1.setGroupSession(session);
        member1.addBooking(b1);

        assertFalse(session.canBook(member1));
    }

    @Test
    void canBookValidMember() {
        Booking b = new Booking();
        b.setGroupSession(session);

        assertTrue(session.canBook(member3));
    }

    // -------------------------------------------------
    // Room + GroupClass checks
    // -------------------------------------------------

    @Test
    void roomAndGroupClassConsistency() {
        assertEquals(room, session.getRoom());
        assertEquals(groupClass, session.getGroupClass());
    }

    // -------------------------------------------------
    // New Logic Tests (Capacity & Program Types)
    // -------------------------------------------------

    @Test
    void effectiveCapacityUsesRoomLimit() {
        // Room cap = 2, Class cap = 5
        assertEquals(2, session.getEffectiveCapacity());
    }

    @Test
    void effectiveCapacityUsesClassLimit() {
        room.setCapacity(10);
        // Room cap = 10, Class cap = 5
        assertEquals(5, session.getEffectiveCapacity());
    }

    @Test
    void effectiveCapacityUsesSessionOverride() {
        session.setCapacity(3);
        room.setCapacity(10);
        // Session cap = 3, Room cap = 10, Class cap = 5
        assertEquals(3, session.getEffectiveCapacity());
    }

    @Test
    void effectiveCapacityRespectsRoomEvenWithOverride() {
        session.setCapacity(10);
        room.setCapacity(2);
        // Session cap = 10, but Room only fits 2
        assertEquals(2, session.getEffectiveCapacity());
    }

    @Test
    void canBookWithPayPerAttendanceDifferentSectionSameType() {
        // Setup another GroupClass of same type (e.g. YOGA)
        GroupClass otherClass = new GroupClass();
        otherClass.setId(2L);
        otherClass.setProgramType(ProgramType.YOGA);
        groupClass.setProgramType(ProgramType.YOGA); // Current session class is YOGA

        Member m = createValidMember(30L);
        m.getSubscriptions().forEach(s -> {
            s.getGroupSubscriptions().clear();
            PayPerAttendanceSubscription ppa = new PayPerAttendanceSubscription();
            ppa.setGroupClass(otherClass); // Subscribed to other section
            s.addGroupSubscriptions(ppa);
        });

        // Should be allowed to book because program type matches
        assertTrue(session.canBook(m));
    }

    @Test
    void cannotBookWithPayPerAttendanceDifferentType() {
        GroupClass otherClass = new GroupClass();
        otherClass.setId(2L);
        otherClass.setProgramType(ProgramType.SPINNING);
        groupClass.setProgramType(ProgramType.YOGA);

        Member m = createValidMember(31L);
        m.getSubscriptions().forEach(s -> {
            s.getGroupSubscriptions().clear();
            PayPerAttendanceSubscription ppa = new PayPerAttendanceSubscription();
            ppa.setGroupClass(otherClass);
            s.addGroupSubscriptions(ppa);
        });

        assertFalse(session.canBook(m));
    }

    @Test
    void cannotBookWithPendingRegistration() {
        member1.getRegisterRequest().setDecision(DecisionType.PENDING);
        assertFalse(session.canBook(member1));
    }

    @Test
    void cannotBookWithExpiredBaseSubscription() {
        member1.getSubscriptions().forEach(s -> s.setEndDate(LocalDate.now().minusDays(1)));
        assertFalse(session.canBook(member1));
    }

    @Test
    void isFullRespectsEffectiveCapacity() {
        session.setCapacity(1);
        room.setCapacity(10);
        
        Booking b1 = new Booking();
        session.addBooking(member1, b1);
        
        assertTrue(session.isFull());
    }

    // -------------------------------------------------
    // Helpers
    // -------------------------------------------------

    private Member createValidMember(Long id) {
        Member m = new Member();
        m.setId(id);
        m.setBookings(new HashSet<>());
        m.setSubscriptions(new HashSet<>());

        RegisterRequest request = new RegisterRequest();
        request.setDecision(DecisionType.ACCEPTED);
        m.addRegisterRequest(request);

        Subscription sub = new Subscription();
        sub.setStartDate(LocalDate.now().minusDays(5));
        sub.setEndDate(LocalDate.now().plusMonths(1));
        sub.setStatus(SubscriptionStatus.ACTIVE);

        GroupMonthlySubscription groupSub = new GroupMonthlySubscription();
        groupSub.setGroupClass(groupClass);
        sub.addGroupSubscriptions(groupSub);

        m.addSubscription(sub);
        return m;
    }
}