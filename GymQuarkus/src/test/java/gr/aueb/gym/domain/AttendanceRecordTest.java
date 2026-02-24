package gr.aueb.gym.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link AttendanceRecord}.
 *
 * Tests cover:
 * - Construction: no-arg, two-arg (without booking), three-arg (with booking)
 * - Getters / Setters: dateTime, attendanceStatus, attendanceType, booking,
 * member
 * - Equality / Identity (JPA id-based)
 */
@DisplayName("AttendanceRecord")
class AttendanceRecordTest {

    private Member member;
    private LocalDateTime now;

    @BeforeEach
    void setup() {
        member = new Member();
        member.setId(1L);

        now = LocalDateTime.of(2026, 2, 24, 10, 0);
    }

    private Booking booking() {
        Booking b = new Booking();
        b.setId(50L);
        return b;
    }

    // Construction

    @Nested
    @DisplayName("Construction")
    class ConstructionTests {

        @Test
        @DisplayName("No-arg constructor creates an AttendanceRecord with all-null fields")
        void noArgConstructorCreatesNullFields() {
            AttendanceRecord ar = new AttendanceRecord();

            assertAll(
                    () -> assertNull(ar.getId(), "id should be null (transient)"),
                    () -> assertNull(ar.getDateTime(), "dateTime should be null"),
                    () -> assertNull(ar.getAttendanceStatus(), "attendanceStatus should be null"),
                    () -> assertNull(ar.getAttendanceType(), "attendanceType should be null"),
                    () -> assertNull(ar.getBooking(), "booking should be null"),
                    () -> assertNull(ar.getMember(), "member should be null"));
        }

        @Test
        @DisplayName("Two-arg constructor (without booking) sets dateTime, status and member")
        void twoArgConstructorSetsFields() {
            AttendanceRecord ar = new AttendanceRecord(now, AttendanceStatus.ATTENDED, member);

            assertAll(
                    () -> assertEquals(now, ar.getDateTime()),
                    () -> assertEquals(AttendanceStatus.ATTENDED, ar.getAttendanceStatus()),
                    () -> assertSame(member, ar.getMember()),
                    () -> assertNull(ar.getBooking(), "booking must be null when not provided"));
        }

        @Test
        @DisplayName("Three-arg constructor (with booking) sets dateTime, status, booking and member")
        void threeArgConstructorSetsFields() {
            Booking b = booking();
            AttendanceRecord ar = new AttendanceRecord(now, AttendanceStatus.NO_SHOW, b, member);

            assertAll(
                    () -> assertEquals(now, ar.getDateTime()),
                    () -> assertEquals(AttendanceStatus.NO_SHOW, ar.getAttendanceStatus()),
                    () -> assertSame(b, ar.getBooking()),
                    () -> assertSame(member, ar.getMember()));
        }
    }

    // Getters & Setters

    @Nested
    @DisplayName("Getters and Setters")
    class GetterSetterTests {

        private AttendanceRecord ar;

        @BeforeEach
        void init() {
            ar = new AttendanceRecord();
        }

        @Test
        @DisplayName("setDateTime / getDateTime round-trip")
        void dateTimeRoundTrip() {
            ar.setDateTime(now);
            assertEquals(now, ar.getDateTime());
        }

        @Test
        @DisplayName("setAttendanceStatus(ATTENDED) / getAttendanceStatus round-trip")
        void attendanceStatusAttended() {
            ar.setAttendanceStatus(AttendanceStatus.ATTENDED);
            assertEquals(AttendanceStatus.ATTENDED, ar.getAttendanceStatus());
        }

        @Test
        @DisplayName("setAttendanceStatus(NO_SHOW) / getAttendanceStatus round-trip")
        void attendanceStatusNoShow() {
            ar.setAttendanceStatus(AttendanceStatus.NO_SHOW);
            assertEquals(AttendanceStatus.NO_SHOW, ar.getAttendanceStatus());
        }

        @Test
        @DisplayName("setAttendanceType(OPEN_GYM) / getAttendanceType round-trip")
        void attendanceTypeOpenGym() {
            ar.setAttendanceType(AttendanceType.OPEN_GYM);
            assertEquals(AttendanceType.OPEN_GYM, ar.getAttendanceType());
        }

        @Test
        @DisplayName("setAttendanceType(GROUP_CLASS) / getAttendanceType round-trip")
        void attendanceTypeGroupClass() {
            ar.setAttendanceType(AttendanceType.GROUP_CLASS);
            assertEquals(AttendanceType.GROUP_CLASS, ar.getAttendanceType());
        }

        @Test
        @DisplayName("setBooking / getBooking round-trip")
        void bookingRoundTrip() {
            Booking b = booking();
            ar.setBooking(b);
            assertSame(b, ar.getBooking());
        }

        @Test
        @DisplayName("setBooking(null) clears the booking link")
        void bookingCanBeSetToNull() {
            ar.setBooking(booking());
            ar.setBooking(null);
            assertNull(ar.getBooking());
        }

        @Test
        @DisplayName("setMember / getMember round-trip")
        void memberRoundTrip() {
            ar.setMember(member);
            assertSame(member, ar.getMember());
        }

        @Test
        @DisplayName("setId / getId round-trip")
        void idRoundTrip() {
            ar.setId(77L);
            assertEquals(77L, ar.getId());
        }
    }

    // Equality / Identity

    @Nested
    @DisplayName("Equality / Identity")
    class EqualityTests {

        @Test
        @DisplayName("An AttendanceRecord is equal to itself (same reference)")
        void equalToItself() {
            AttendanceRecord ar = new AttendanceRecord(now, AttendanceStatus.ATTENDED, member);
            ar.setId(1L);
            assertEquals(ar, ar);
        }

        @Test
        @DisplayName("Two AttendanceRecords with the same persisted id are equal")
        void sameIdIsEqual() {
            AttendanceRecord a = new AttendanceRecord();
            a.setId(10L);
            AttendanceRecord b = new AttendanceRecord();
            b.setId(10L);

            assertEquals(a, b);
        }

        @Test
        @DisplayName("Two AttendanceRecords with different ids are NOT equal")
        void differentIdsAreNotEqual() {
            AttendanceRecord a = new AttendanceRecord();
            a.setId(1L);
            AttendanceRecord b = new AttendanceRecord();
            b.setId(2L);

            assertNotEquals(a, b);
        }

        @Test
        @DisplayName("Two transient AttendanceRecords (id == null) are NOT equal")
        void transientInstancesAreNotEqual() {
            AttendanceRecord a = new AttendanceRecord();
            AttendanceRecord b = new AttendanceRecord();

            assertNotEquals(a, b,
                    "Transient (id=null) instances must not be equal");
        }

        @Test
        @DisplayName("equals() returns false when compared to null")
        void notEqualToNull() {
            AttendanceRecord ar = new AttendanceRecord();
            ar.setId(1L);
            assertNotEquals(null, ar);
        }

        @Test
        @DisplayName("equals() returns false when compared to a different type")
        void notEqualToDifferentType() {
            AttendanceRecord ar = new AttendanceRecord();
            ar.setId(1L);
            assertNotEquals("not an AttendanceRecord", ar);
        }

        @Test
        @DisplayName("hashCode() is consistent across equal instances")
        void hashCodeIsConsistent() {
            AttendanceRecord a = new AttendanceRecord();
            a.setId(5L);
            AttendanceRecord b = new AttendanceRecord();
            b.setId(5L);

            assertEquals(a.hashCode(), b.hashCode());
        }

        @Test
        @DisplayName("HashSet contains works correctly for persisted AttendanceRecord instances")
        void hashSetContainsWorksForPersistedInstances() {
            AttendanceRecord ar = new AttendanceRecord();
            ar.setId(42L);
            AttendanceRecord twin = new AttendanceRecord();
            twin.setId(42L);

            Set<AttendanceRecord> set = new HashSet<>();
            set.add(ar);

            assertTrue(set.contains(twin));
        }
    }
}
