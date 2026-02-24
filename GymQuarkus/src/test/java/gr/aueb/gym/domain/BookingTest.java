package gr.aueb.gym.domain;

import gr.aueb.gym.util.SystemDateStub;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.*;

class BookingTest {

    LocalDate now = LocalDate.of(2024, 5, 20);
    LocalDate sessionDate = LocalDate.of(2024, 5, 22);

    Booking booking;
    Member member;
    GroupSession session;
    Subscription subscription;
    Room room;

    @BeforeEach
    public void setup() {
        // Παγώνουμε τον χρόνο
        SystemDateStub.setStub(now);

        member = new Member();
        member.setId(1L);
        member.setBookings(new HashSet<>());

        // Ο χρήστης πρέπει να είναι ACCEPTED
        RegisterRequest request = new RegisterRequest();
        request.setDecision(DecisionType.ACCEPTED);
        member.addRegisterRequest(request);

        // Στήσιμο Δωματίου και Μαθήματος
        room = new Room();
        room.setCapacity(10);

        GroupClass pilates = new GroupClass();
        pilates.setCapacity(15);
        pilates.setProgramType(ProgramType.PILATES);

        // Στήσιμο Session (για 2 μέρες μετά)
        session = new GroupSession();
        session.setId(100L);
        session.setDate(sessionDate);
        session.setTime(LocalTime.of(18, 0));
        session.setRoom(room);
        session.setGroupClass(pilates);

        // Ενεργή συνδρομή που καλύπτει το μάθημα
        subscription = new Subscription();
        subscription.setStartDate(now.minusDays(5));
        subscription.setEndDate(now.plusMonths(1));
        subscription.setStatus(SubscriptionStatus.ACTIVE);

        GroupMonthlySubscription groupSub = new GroupMonthlySubscription();
        groupSub.setGroupClass(pilates);
        subscription.addGroupSubscriptions(groupSub);

        member.setSubscriptions(new HashSet<>());
        member.addSubscription(subscription);

        // Αρχικοποίηση του βασικού booking
        booking = new Booking();
        booking.setGroupSession(session);
    }

    // --- Creation Tests ---

    @Test
    void denyBookingWithNullGroupSession() {
        Booking invalidBooking = new Booking();
        invalidBooking.setGroupSession(null);

        boolean result = member.addBooking(invalidBooking);

        assertFalse(result, "Should not allow booking with a null GroupSession");
    }

    @Test
    void denyBookingWithNullMember() {
        Booking invalidBooking = new Booking();
        invalidBooking.setGroupSession(session);

        Member nullMember = null;

        assertThrows(NullPointerException.class, () -> {
            nullMember.addBooking(invalidBooking);
        }, "Should throw exception when calling method on null member");
    }

    // --- Business Rules Tests ---

    @Test
    void allowValidBooking() {
        boolean result = member.addBooking(booking);

        assertTrue(result);
        assertEquals(1, member.getBookings().size());
        assertTrue(session.getBookings().contains(booking));
    }

    @Test
    void denyDuplicateBooking() {
        // Η πρώτη κράτηση πετυχαίνει
        member.addBooking(booking);

        // Προσπάθεια για δεύτερη κράτηση στο ίδιο session
        Booking duplicateBooking = new Booking();
        duplicateBooking.setGroupSession(session);

        boolean result = member.addBooking(duplicateBooking);

        assertFalse(result);
        assertEquals(1, member.getBookings().size());
    }

    @Test
    void denyBookingWithoutActiveSubscription() {
        subscription.setStatus(SubscriptionStatus.EXPIRED);

        boolean result = member.addBooking(booking);

        assertFalse(result);
    }

    @Test
    void denyBookingWhenSessionIsFull() {
        Member member1;
        room.setCapacity(5); // Κάνουμε το δωμάτιο να μη χωράει κανέναν
        GroupSession groupSession = new GroupSession();
        groupSession.setRoom(room);
        for (int i = 0; i < 500; i++){
            member1 = new Member();
            member1.addBooking(booking);

        }
        boolean result = member.addBooking(booking);
        assertFalse(result);
        //-- room capacity na enimeronete --//
    }

    @Test
    void allowAttendanceForPastSession() {
        // Αλλάζουμε την ημερομηνία του session σε χθεσινή για να επιτραπεί η παρουσία
        session.setDate(now.minusDays(1));
        member.addBooking(booking);

        boolean marked = booking.markAttendance(AttendanceStatus.ATTENDED);

        assertTrue(marked);
        assertNotNull(booking.getAttendanceRecord());
        assertEquals(AttendanceStatus.ATTENDED, booking.getAttendanceRecord().getAttendanceStatus());
    }

    @Test
    void denyAttendanceForFutureSession() {
        // Το sessionDate είναι στο μέλλον (2024-05-22 ενώ το now είναι 2024-05-20)
        member.addBooking(booking);

        boolean marked = booking.markAttendance(AttendanceStatus.ATTENDED);

        assertFalse(marked);
        assertNull(booking.getAttendanceRecord());
    }

    @Test
    void allowStatusTransition() {
        booking.setBookingStatus(BookingStatus.CONFIRMED);
        assertEquals(BookingStatus.CONFIRMED, booking.getBookingStatus());

        booking.setBookingStatus(BookingStatus.CANCELLED);
        assertEquals(BookingStatus.CANCELLED, booking.getBookingStatus());
    }
}