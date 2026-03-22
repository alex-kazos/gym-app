package gr.aueb.gym.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link PayPerAttendanceSubscription}.
 *
 * Inheritance chain:
 * PayPerAttendanceSubscription → GroupClassSubscription (abstract)
 *
 * Tests cover:
 * - Inheritance (is-a GroupClassSubscription, getId/setId, getSubscription,
 * etc.)
 * - attendanceFee / noShowFee accessors and validation
 * - calculateFee() integration (ATTENDED, NO_SHOW, mixed bookings, null guards)
 * - Attendance-count and booking-limit behaviour (spec-driven; disabled pending
 * implementation)
 */
@DisplayName("PayPerAttendanceSubscription")
class PayPerAttendanceSubscriptionTest {

    /**
     * Builds a GroupSession whose date falls within billingMonth and whose
     * getGroupClass() returns the given GroupClass.
     */
    private GroupSession sessionFor(GroupClass gc, LocalDate date) {
        GroupSession session = new GroupSession();
        session.setGroupClass(gc);
        session.setDate(date);
        return session;
    }

    /**
     * Builds a Booking wired to the given GroupSession, with an AttendanceRecord
     * carrying the supplied status.
     */
    private Booking bookingWith(GroupSession session, AttendanceStatus status) {
        Booking booking = new Booking();
        booking.setGroupSession(session);

        AttendanceRecord record = new AttendanceRecord();
        record.setAttendanceStatus(status);
        booking.setAttendanceRecord(record);
        return booking;
    }

    /**
     * Builds a Booking for the given session with NO AttendanceRecord (not yet
     * marked).
     */
    private Booking bookingWithoutRecord(GroupSession session) {
        Booking booking = new Booking();
        booking.setGroupSession(session);
        return booking;
    }

    // Inheritance

    @Nested
    @DisplayName("Inheritance")
    class InheritanceTests {

        @Test
        @DisplayName("PayPerAttendanceSubscription is an instance of GroupClassSubscription")
        void isInstanceOfGroupClassSubscription() {
            PayPerAttendanceSubscription ppas = new PayPerAttendanceSubscription();
            assertInstanceOf(GroupClassSubscription.class, ppas,
                    "PayPerAttendanceSubscription must extend GroupClassSubscription");
        }

        @Test
        @DisplayName("Inherits getId / setId from GroupClassSubscription")
        void inheritsIdAccessors() {
            PayPerAttendanceSubscription ppas = new PayPerAttendanceSubscription();
            assertNull(ppas.getId(), "Transient id should be null");

            ppas.setId(5L);
            assertEquals(5L, ppas.getId(), "setId / getId must work after manual assignment");
        }

        @Test
        @DisplayName("Inherits getSubscription / setSubscription from GroupClassSubscription")
        void inheritsSubscriptionAccessors() {
            Subscription sub = new Subscription();
            sub.setStartDate(LocalDate.of(2025, 1, 1));
            sub.setEndDate(LocalDate.of(2025, 12, 31));

            PayPerAttendanceSubscription ppas = new PayPerAttendanceSubscription();
            assertNull(ppas.getSubscription(), "Subscription should be null before set");

            ppas.setSubscription(sub);
            assertSame(sub, ppas.getSubscription(),
                    "getSubscription() must return the same instance that was set");
        }

        @Test
        @DisplayName("Inherits getGroupClass / setGroupClass from GroupClassSubscription")
        void inheritsGroupClassAccessors() {
            GroupClass gc = new GroupClass();
            PayPerAttendanceSubscription ppas = new PayPerAttendanceSubscription();

            ppas.setGroupClass(gc);
            assertSame(gc, ppas.getGroupClass(),
                    "getGroupClass() must return the same GroupClass that was set");
        }

        @Test
        @DisplayName("Two-arg constructor sets attendanceFee and noShowFee")
        void twoArgConstructorSetsFields() {
            BigDecimal attendance = BigDecimal.valueOf(10);
            BigDecimal noShow = BigDecimal.valueOf(5);

            PayPerAttendanceSubscription ppas = new PayPerAttendanceSubscription(attendance, noShow);

            assertAll(
                    () -> assertEquals(attendance, ppas.getAttendanceFee(), "attendanceFee"),
                    () -> assertEquals(noShow, ppas.getNoShowFee(), "noShowFee"));
        }

        @Test
        @DisplayName("Full-arg constructor sets all inherited + own fields")
        void fullArgConstructorSetsAllFields() {
            Subscription sub = new Subscription();
            sub.setStartDate(LocalDate.of(2025, 1, 1));
            sub.setEndDate(LocalDate.of(2025, 12, 31));
            GroupClass gc = new GroupClass();
            BigDecimal att = BigDecimal.valueOf(12.50);
            BigDecimal noSh = BigDecimal.valueOf(3.00);

            PayPerAttendanceSubscription ppas = new PayPerAttendanceSubscription(42L, sub, gc, att, noSh);

            assertAll(
                    () -> assertEquals(42L, ppas.getId(), "id from parent ctor"),
                    () -> assertSame(sub, ppas.getSubscription(), "subscription from parent ctor"),
                    () -> assertSame(gc, ppas.getGroupClass(), "groupClass from parent ctor"),
                    () -> assertEquals(att, ppas.getAttendanceFee(), "attendanceFee from own ctor"),
                    () -> assertEquals(noSh, ppas.getNoShowFee(), "noShowFee from own ctor"));
        }

        @Test
        @DisplayName("Inherits JPA identity equals: same id → equal")
        void inheritsEqualsWithSameId() {
            PayPerAttendanceSubscription a = new PayPerAttendanceSubscription();
            a.setId(1L);
            PayPerAttendanceSubscription b = new PayPerAttendanceSubscription();
            b.setId(1L);

            assertEquals(a, b,
                    "Two PayPerAttendanceSubscription instances with the same id must be equal");
        }

        @Test
        @DisplayName("Inherits JPA identity equals: different id → not equal")
        void inheritsEqualsWithDifferentId() {
            PayPerAttendanceSubscription a = new PayPerAttendanceSubscription();
            a.setId(1L);
            PayPerAttendanceSubscription b = new PayPerAttendanceSubscription();
            b.setId(2L);

            assertNotEquals(a, b,
                    "PayPerAttendanceSubscription instances with different ids must NOT be equal");
        }

        @Test
        @DisplayName("Inherits JPA identity equals: transient instances are not equal")
        void inheritsEqualsTransientNotEqual() {
            PayPerAttendanceSubscription a = new PayPerAttendanceSubscription();
            PayPerAttendanceSubscription b = new PayPerAttendanceSubscription();

            assertNotEquals(a, b,
                    "Two transient (id=null) PayPerAttendanceSubscription instances must NOT be equal");
        }
    }

    // Attendance starts at zero (construction)

    @Nested
    @DisplayName("Initial state")
    class InitialStateTests {

        @Test
        @DisplayName("attendanceFee is null when constructed with no-arg constructor")
        void attendanceFeeIsNullOnNoArgConstruction() {
            PayPerAttendanceSubscription ppas = new PayPerAttendanceSubscription();
            assertNull(ppas.getAttendanceFee(),
                    "attendanceFee must be null when not explicitly set");
        }

        @Test
        @DisplayName("noShowFee is null when constructed with no-arg constructor")
        void noShowFeeIsNullOnNoArgConstruction() {
            PayPerAttendanceSubscription ppas = new PayPerAttendanceSubscription();
            assertNull(ppas.getNoShowFee(),
                    "noShowFee must be null when not explicitly set");
        }

        @Test
        @DisplayName("calculateFee returns ZERO with empty booking list (zero attendance)")
        void calculateFeeReturnsZeroWithNoBookings() {
            PayPerAttendanceSubscription ppas = new PayPerAttendanceSubscription(BigDecimal.valueOf(10),
                    BigDecimal.valueOf(5));

            Subscription sub = new Subscription();
            sub.setStartDate(LocalDate.of(2025, 1, 1));
            sub.setEndDate(LocalDate.of(2025, 12, 31));
            ppas.setSubscription(sub);

            BigDecimal result = ppas.calculateFee(Collections.emptyList(), LocalDate.of(2025, 6, 1));

            assertEquals(BigDecimal.ZERO, result,
                    "With zero bookings, calculateFee() must return ZERO");
        }
    }

    // calculateFee — core behaviour

    @Nested
    @DisplayName("calculateFee behaviour")
    class CalculateFeeTests {

        private static final LocalDate BILLING_MONTH = LocalDate.of(2025, 6, 1);
        private static final LocalDate IN_MONTH = LocalDate.of(2025, 6, 15);
        private static final LocalDate OUT_OF_MONTH = LocalDate.of(2025, 5, 15);

        private PayPerAttendanceSubscription subscription(BigDecimal att, BigDecimal noShow) {
            GroupClass gc = new GroupClass();
            PayPerAttendanceSubscription ppas = new PayPerAttendanceSubscription(att, noShow);
            ppas.setGroupClass(gc);
            return ppas;
        }

        @Test
        @DisplayName("Charges attendanceFee for each ATTENDED booking in billing month")
        void chargesAttendanceFeePerAttendedBooking() {
            BigDecimal fee = BigDecimal.valueOf(10);
            PayPerAttendanceSubscription ppas = subscription(fee, BigDecimal.valueOf(5));

            GroupSession session = sessionFor(ppas.getGroupClass(), IN_MONTH);

            List<Booking> bookings = List.of(
                    bookingWith(session, AttendanceStatus.ATTENDED),
                    bookingWith(session, AttendanceStatus.ATTENDED));

            BigDecimal result = ppas.calculateFee(bookings, BILLING_MONTH);

            assertEquals(BigDecimal.valueOf(20), result,
                    "Two ATTENDED bookings at €10 each should total €20");
        }

        @Test
        @DisplayName("Charges noShowFee for each NO_SHOW booking in billing month")
        void chargesNoShowFeePerNoShowBooking() {
            BigDecimal noShowFee = BigDecimal.valueOf(3);
            PayPerAttendanceSubscription ppas = subscription(BigDecimal.valueOf(10), noShowFee);

            GroupSession session = sessionFor(ppas.getGroupClass(), IN_MONTH);

            List<Booking> bookings = List.of(
                    bookingWith(session, AttendanceStatus.NO_SHOW),
                    bookingWith(session, AttendanceStatus.NO_SHOW));

            BigDecimal result = ppas.calculateFee(bookings, BILLING_MONTH);

            assertEquals(BigDecimal.valueOf(6), result,
                    "Two NO_SHOW bookings at €3 each should total €6");
        }

        @Test
        @DisplayName("Correctly totals a mix of ATTENDED and NO_SHOW bookings")
        void totalsMixedBookings() {
            BigDecimal att = BigDecimal.valueOf(10);
            BigDecimal noShow = BigDecimal.valueOf(3);
            PayPerAttendanceSubscription ppas = subscription(att, noShow);

            GroupSession session = sessionFor(ppas.getGroupClass(), IN_MONTH);

            List<Booking> bookings = List.of(
                    bookingWith(session, AttendanceStatus.ATTENDED), // +10
                    bookingWith(session, AttendanceStatus.NO_SHOW), // +3
                    bookingWith(session, AttendanceStatus.ATTENDED)); // +10

            BigDecimal result = ppas.calculateFee(bookings, BILLING_MONTH);

            assertEquals(BigDecimal.valueOf(23), result,
                    "2×ATTENDED(€10) + 1×NO_SHOW(€3) should total €23");
        }

        @Test
        @DisplayName("Ignores bookings from a different month")
        void ignoresBookingsOutsideBillingMonth() {
            PayPerAttendanceSubscription ppas = subscription(BigDecimal.valueOf(10), BigDecimal.valueOf(3));

            GroupSession pastSession = sessionFor(ppas.getGroupClass(), OUT_OF_MONTH);

            List<Booking> bookings = List.of(
                    bookingWith(pastSession, AttendanceStatus.ATTENDED),
                    bookingWith(pastSession, AttendanceStatus.ATTENDED));

            BigDecimal result = ppas.calculateFee(bookings, BILLING_MONTH);

            assertEquals(BigDecimal.ZERO, result,
                    "Bookings outside the billing month must not contribute to the total");
        }

        @Test
        @DisplayName("Ignores bookings for a different GroupClass")
        void ignoresBookingsForDifferentGroupClass() {
            GroupClass ownClass = new GroupClass();
            GroupClass otherClass = new GroupClass();

            PayPerAttendanceSubscription ppas = new PayPerAttendanceSubscription(BigDecimal.valueOf(10),
                    BigDecimal.valueOf(3));
            ppas.setGroupClass(ownClass);

            // session belongs to a *different* class
            GroupSession otherSession = sessionFor(otherClass, IN_MONTH);

            List<Booking> bookings = List.of(
                    bookingWith(otherSession, AttendanceStatus.ATTENDED));

            BigDecimal result = ppas.calculateFee(bookings, BILLING_MONTH);

            assertEquals(BigDecimal.ZERO, result,
                    "Bookings for a different GroupClass must not be counted");
        }

        @Test
        @DisplayName("Charges for different section if it has same program type")
        void chargesForDifferentSectionSameType() {
            GroupClass ownClass = new GroupClass();
            ownClass.setProgramType(ProgramType.YOGA);
            
            GroupClass otherClass = new GroupClass();
            otherClass.setProgramType(ProgramType.YOGA);

            PayPerAttendanceSubscription ppas = new PayPerAttendanceSubscription(BigDecimal.valueOf(15), BigDecimal.valueOf(5));
            ppas.setGroupClass(ownClass);

            // Booking is for otherClass, but same type YOGA
            GroupSession otherSession = sessionFor(otherClass, IN_MONTH);
            List<Booking> bookings = List.of(bookingWith(otherSession, AttendanceStatus.ATTENDED));

            BigDecimal result = ppas.calculateFee(bookings, BILLING_MONTH);

            assertEquals(BigDecimal.valueOf(15), result,
                    "Should charge for different section of same program type");
        }

        @Test
        @DisplayName("Ignores bookings for different program type")
        void ignoresDifferentProgramType() {
            GroupClass ownClass = new GroupClass();
            ownClass.setProgramType(ProgramType.YOGA);
            
            GroupClass otherClass = new GroupClass();
            otherClass.setProgramType(ProgramType.SPINNING);

            PayPerAttendanceSubscription ppas = new PayPerAttendanceSubscription(BigDecimal.valueOf(15), BigDecimal.valueOf(5));
            ppas.setGroupClass(ownClass);

            GroupSession otherSession = sessionFor(otherClass, IN_MONTH);
            List<Booking> bookings = List.of(bookingWith(otherSession, AttendanceStatus.ATTENDED));

            BigDecimal result = ppas.calculateFee(bookings, BILLING_MONTH);

            assertEquals(BigDecimal.ZERO, result,
                    "Should not charge for different program type");
        }

        @Test
        @DisplayName("Ignores bookings with no AttendanceRecord (not yet marked)")
        void ignoresBookingsWithoutAttendanceRecord() {
            PayPerAttendanceSubscription ppas = subscription(BigDecimal.valueOf(10), BigDecimal.valueOf(3));

            GroupSession session = sessionFor(ppas.getGroupClass(), IN_MONTH);

            List<Booking> bookings = List.of(bookingWithoutRecord(session));

            BigDecimal result = ppas.calculateFee(bookings, BILLING_MONTH);

            assertEquals(BigDecimal.ZERO, result,
                    "Bookings with no attendance record must not contribute to the fee");
        }

        @Test
        @DisplayName("Returns ZERO when attendanceFee field is null (treats as zero gracefully)")
        void returnsZeroWhenAttendanceFeeIsNull() {
            // Simulates a DB-loaded entity with null attendance_fee column.
            // The full-arg constructor bypasses the setter.
            GroupClass gc = new GroupClass();
            PayPerAttendanceSubscription ppas = new PayPerAttendanceSubscription(null, null, gc, null, null);

            GroupSession session = sessionFor(gc, IN_MONTH);

            List<Booking> bookings = List.of(
                    bookingWith(session, AttendanceStatus.ATTENDED));

            BigDecimal result = ppas.calculateFee(bookings, BILLING_MONTH);

            assertEquals(BigDecimal.ZERO, result,
                    "calculateFee() must treat null attendanceFee as ZERO");
        }

        @Test
        @DisplayName("Returns ZERO when noShowFee field is null (treats as zero gracefully)")
        void returnsZeroWhenNoShowFeeIsNull() {
            GroupClass gc = new GroupClass();
            PayPerAttendanceSubscription ppas = new PayPerAttendanceSubscription(null, null, gc, BigDecimal.valueOf(10),
                    null);

            GroupSession session = sessionFor(gc, IN_MONTH);

            List<Booking> bookings = List.of(
                    bookingWith(session, AttendanceStatus.NO_SHOW));

            BigDecimal result = ppas.calculateFee(bookings, BILLING_MONTH);

            assertEquals(BigDecimal.ZERO, result,
                    "calculateFee() must treat null noShowFee as ZERO");
        }

        @Test
        @DisplayName("Returns ZERO when bookings list is null")
        void returnsZeroWhenBookingsIsNull() {
            PayPerAttendanceSubscription ppas = subscription(BigDecimal.valueOf(10), BigDecimal.valueOf(3));

            BigDecimal result = ppas.calculateFee(null, BILLING_MONTH);

            assertEquals(BigDecimal.ZERO, result,
                    "calculateFee(null, ...) must return ZERO");
        }

        @Test
        @DisplayName("Returns ZERO when billingMonth is null")
        void returnsZeroWhenBillingMonthIsNull() {
            PayPerAttendanceSubscription ppas = subscription(BigDecimal.valueOf(10), BigDecimal.valueOf(3));

            GroupSession session = sessionFor(ppas.getGroupClass(), IN_MONTH);
            List<Booking> bookings = List.of(bookingWith(session, AttendanceStatus.ATTENDED));

            BigDecimal result = ppas.calculateFee(bookings, null);

            assertEquals(BigDecimal.ZERO, result,
                    "calculateFee(..., null) must return ZERO");
        }
    }

}
