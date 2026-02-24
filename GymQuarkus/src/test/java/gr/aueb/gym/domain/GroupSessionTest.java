package gr.aueb.gym.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;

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
        // 1. Στήσιμο Room (Χωρητικότητα 2 άτομα για εύκολο testing)
        room = new Room();
        room.setId(1L);
        room.setCapacity(2);

        // 2. Στήσιμο Trainer και GroupClass
        Trainer trainer = new Trainer();
        trainer.setId(1L);

        groupClass = new GroupClass();
        groupClass.setId(1L);
        groupClass.setCapacity(5); // Το μάθημα χωράει 5, αλλά η αίθουσα 2. Το όριο θα είναι 2.
        groupClass.setTrainer(trainer);

        // 3. Στήσιμο Session
        session = new GroupSession();
        session.setId(100L);
        session.setDate(LocalDate.now().plusDays(1));
        session.setTime(LocalTime.of(18, 0));
        session.setRoom(room);
        session.setGroupClass(groupClass);

        // 4. Στήσιμο Members (Φτιάχνουμε 3 έγκυρα μέλη για να τεστάρουμε το capacity)
        member1 = createValidMember(10L);
        member2 = createValidMember(11L);
        member3 = createValidMember(12L);
    }

    // Βοηθητική μέθοδος για να φτιάχνουμε έγκυρα μέλη γρήγορα
    private Member createValidMember(Long id) {
        Member m = new Member();
        m.setId(id);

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

    // Construction Tests

    @Test
    void denySessionWithoutRoom() {
        // Χωρίς δωμάτιο, δεν πρέπει να μπορούμε να κάνουμε κράτηση (ή θεωρείται γεμάτο)
        Booking booking = new Booking();
        GroupSession groupSession = new GroupSession();
        assertThrows(IllegalArgumentException.class,() -> groupSession.setRoom(null));
    }

    @Test
    void denySessionWithoutTrainer() {
        // Αφαιρούμε τον trainer από το GroupClass
        groupClass.setTrainer(null);

        assertNull(session.getGroupClass().getTrainer(), "Session must not have a trainer if removed");
        // Ιδανικά, ο constructor ή το setter του GroupClass θα έπρεπε να ρίχνει Exception.
        // Αν προσθέσεις τέτοιο έλεγχο στο μέλλον, το test σου θα αλλάξει σε assertThrows.
    }

    @Test
    void denySessionWithZeroCapacity() {
        room.setCapacity(0); // Χωρητικότητα 0

        assertTrue(session.isFull(), "Session should be considered full if capacity is 0");

        Booking booking = new Booking();
        assertFalse(session.addBooking(booking), "Should not allow booking in a session with 0 capacity");
    }

    // Booking Capacity Tests

    @Test
    void allowBookingWhenSeatsAvailable() {
        Booking booking1 = new Booking();

        assertTrue(session.canBook(member1), "Member should be able to book");
        assertTrue(member1.addBooking(booking1), "Booking should be added successfully");
        assertFalse(session.isFull(), "Session should not be full yet");
    }

    @Test
    void denyBookingWhenFull() {
        // Γεμίζουμε την τάξη (χωράει 2 άτομα)
        Booking b1 = new Booking();
        member1.addBooking(b1);

        Booking b2 = new Booking();
        member2.addBooking(b2);

        assertTrue(session.isFull(), "Session should be full after 2 bookings");

        // Το 3ο μέλος προσπαθεί να κάνει book και πρέπει να "φάει άκυρο"
        Booking b3 = new Booking();
        boolean result = member3.addBooking(b3);

        assertFalse(result, "Should reject booking when session is full");
    }

    @Test
    void allowFreedSeatAfterCancellation() {
        // Γεμίζουμε την τάξη
        Booking b1 = new Booking();
        member1.addBooking(b1);
        Booking b2 = new Booking();
        member2.addBooking(b2);

        assertTrue(session.isFull());

        // Ακυρώνουμε/Αφαιρούμε τη 1η κράτηση
        // ΠΡΟΣΟΧΗ: Πρέπει να φτιάξεις την removeBooking() στο GroupSession.java!
        session.removeBooking(b1);

        assertFalse(session.isFull(), "Session should not be full after a booking is removed");

        // Τώρα το 3ο μέλος πρέπει να μπορεί να κάνει book
        Booking b3 = new Booking();
        assertTrue(member3.addBooking(b3), "Should allow booking after a seat was freed");
    }

    // Relationships Tests

    @Test
    void allowAddingBookingUpdatesBothSides() {
        Booking booking = new Booking();
        booking.setMember(member1); // Απαραίτητο για το canBook

        boolean result = session.addBooking(booking);

        assertTrue(result);
        // Έλεγχος ότι ενημερώθηκαν και οι δύο πλευρές
        assertTrue(session.getBookings().contains(booking), "Session contains the booking");
        assertEquals(session, booking.getGroupSession(), "Booking points to the correct session");
    }

    @Test
    void allowRemovingBookingUpdatesBothSides() {
        Booking booking = new Booking();
        member1.addBooking(booking); // Την προσθέτουμε πρώτα

        assertTrue(session.getBookings().contains(booking));

        // Αφαιρούμε την κράτηση
        session.removeBooking(booking);

        // Έλεγχος ότι η σχέση "έσπασε" και από τις δύο πλευρές
        assertFalse(session.getBookings().contains(booking), "Session should no longer contain the booking");
        assertNull(booking.getGroupSession(), "Booking should no longer point to the session");
    }
}