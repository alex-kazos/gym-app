package gr.aueb.gym.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the Subscription domain entity.
 *
 * Tests cover:
 * - Construction (valid dates, invalid date ordering, negative monthlyFee)
 * - Status logic (ACTIVE / EXPIRED / FUTURE via isActive() and status field)
 * - Equality / identity semantics (JPA-style id-based equals/hashCode)
 */
@DisplayName("Subscription")
class SubscriptionTest {

    /** Returns a minimal, transient (id == null) Subscription with valid dates. */
    private Subscription buildTransient(LocalDate start, LocalDate end) {
        Subscription s = new Subscription();
        s.setStartDate(start);
        s.setEndDate(end);
        return s;
    }

    /**
     * Clones date setup but assigns an explicit id to simulate a persisted entity.
     */
    private Subscription buildPersisted(Long id, LocalDate start, LocalDate end) {
        Subscription s = buildTransient(start, end);
        s.setId(id);
        return s;
    }


    // Construction and Validation

    @Nested
    @DisplayName("Construction")
    class ConstructionTests {

        @Test
        @DisplayName("Should create subscription with valid start and end dates")
        void shouldCreateWithValidDates() {
            LocalDate start = LocalDate.of(2025, 1, 1);
            LocalDate end = LocalDate.of(2025, 12, 31);

            Subscription sub = buildTransient(start, end);

            assertAll(
                    () -> assertEquals(start, sub.getStartDate(), "startDate"),
                    () -> assertEquals(end, sub.getEndDate(), "endDate"));
        }

        @Test
        @DisplayName("Should create subscription when start equals end date (same-day boundary)")
        void shouldCreateWhenStartEqualsEnd() {
            LocalDate date = LocalDate.of(2025, 6, 15);
            assertDoesNotThrow(() -> buildTransient(date, date));
        }

        @Test
        @DisplayName("Should reject endDate set before startDate")
        void shouldRejectEndDateBeforeStartDate() {
            LocalDate start = LocalDate.of(2025, 6, 1);
            LocalDate end = LocalDate.of(2025, 5, 1); // before start

            Subscription sub = new Subscription();
            sub.setStartDate(start);

            assertThrows(
                    IllegalArgumentException.class,
                    () -> sub.setEndDate(end),
                    "Setting endDate before startDate should throw IllegalArgumentException");
        }

        @Test
        @DisplayName("Should reject startDate set after endDate")
        void shouldRejectStartDateAfterEndDate() {
            LocalDate start = LocalDate.of(2025, 12, 1);
            LocalDate end = LocalDate.of(2025, 6, 1); // before the intended start

            Subscription sub = new Subscription();
            sub.setEndDate(end);

            assertThrows(
                    IllegalArgumentException.class,
                    () -> sub.setStartDate(start),
                    "Setting startDate after endDate should throw IllegalArgumentException");
        }

        @Test
        @DisplayName("Should reject negative monthlyFee")
        void shouldRejectNegativeMonthlyFee() {
            Subscription sub = new Subscription();
            assertThrows(
                    IllegalArgumentException.class,
                    () -> sub.setMonthlyFee(BigDecimal.valueOf(-1)),
                    "A negative monthlyFee should be rejected with IllegalArgumentException");
        }
    }

    // Status Logic

    @Nested
    @DisplayName("Status Logic")
    class StatusLogicTests {

        private static final LocalDate TODAY = LocalDate.now();

        @Test
        @DisplayName("Should be ACTIVE when today is between startDate and endDate (inclusive)")
        void shouldBeActiveWhenTodayBetweenStartAndEnd() {
            LocalDate start = TODAY.minusMonths(1);
            LocalDate end = TODAY.plusMonths(1);

            Subscription sub = buildTransient(start, end);
            sub.setStatus(SubscriptionStatus.ACTIVE);

            assertTrue(
                    sub.isActive(TODAY),
                    "isActive(today) must return true when status=ACTIVE and today is within [start, end]");
        }

        @Test
        @DisplayName("Should be ACTIVE on the start date boundary")
        void shouldBeActiveOnStartDate() {
            Subscription sub = buildTransient(TODAY, TODAY.plusMonths(1));
            sub.setStatus(SubscriptionStatus.ACTIVE);

            assertTrue(sub.isActive(TODAY), "isActive(startDate) must be true");
        }

        @Test
        @DisplayName("Should be ACTIVE on the end date boundary")
        void shouldBeActiveOnEndDate() {
            LocalDate end = TODAY;
            Subscription sub = buildTransient(TODAY.minusMonths(1), end);
            sub.setStatus(SubscriptionStatus.ACTIVE);

            assertTrue(sub.isActive(end), "isActive(endDate) must be true");
        }

        @Test
        @DisplayName("Should NOT be active (EXPIRED) when today is after endDate")
        void shouldNotBeActiveWhenTodayAfterEndDate() {
            LocalDate start = TODAY.minusMonths(3);
            LocalDate end = TODAY.minusDays(1); // yesterday → expired

            Subscription sub = buildTransient(start, end);
            sub.setStatus(SubscriptionStatus.EXPIRED);

            assertAll(
                    () -> assertEquals(SubscriptionStatus.EXPIRED, sub.getStatus(),
                            "Status enum should be EXPIRED"),
                    () -> assertFalse(sub.isActive(TODAY),
                            "isActive(today) must return false when status=EXPIRED"));
        }

        @Test
        @DisplayName("Should NOT be active (FUTURE) when today is before startDate")
        void shouldNotBeActiveWhenTodayBeforeStartDate() {
            LocalDate start = TODAY.plusDays(1); // tomorrow = future
            LocalDate end = TODAY.plusMonths(1);

            Subscription sub = buildTransient(start, end);
            sub.setStatus(SubscriptionStatus.ACTIVE);

            assertFalse(
                    sub.isActive(TODAY),
                    "isActive(today) must return false when today < startDate, even if status=ACTIVE");
        }

        @Test
        @DisplayName("Should NOT be active when status is INACTIVE regardless of dates")
        void shouldNotBeActiveWhenStatusIsInactive() {
            Subscription sub = buildTransient(TODAY.minusMonths(1), TODAY.plusMonths(1));
            sub.setStatus(SubscriptionStatus.INACTIVE);

            assertFalse(sub.isActive(TODAY), "isActive() must return false when status != ACTIVE");
        }

        @Test
        @DisplayName("Should NOT be active when status is CANCELLED regardless of dates")
        void shouldNotBeActiveWhenStatusIsCancelled() {
            Subscription sub = buildTransient(TODAY.minusMonths(1), TODAY.plusMonths(1));
            sub.setStatus(SubscriptionStatus.CANCELLED);

            assertFalse(sub.isActive(TODAY), "isActive() must return false when status=CANCELLED");
        }

        @Test
        @DisplayName("Should NOT be active when date argument is null")
        void shouldNotBeActiveWhenDateIsNull() {
            Subscription sub = buildTransient(TODAY.minusMonths(1), TODAY.plusMonths(1));
            sub.setStatus(SubscriptionStatus.ACTIVE);

            assertFalse(sub.isActive(null), "isActive(null) must return false");
        }
    }


    // Equality / Identity

    @Nested
    @DisplayName("Equality / Identity")
    class EqualityTests {

        @Test
        @DisplayName("Two transient subscriptions (id == null) are NOT equal")
        void transientSubscriptionsAreNotEqual() {
            LocalDate start = LocalDate.of(2025, 1, 1);
            LocalDate end = LocalDate.of(2025, 12, 31);

            Subscription a = buildTransient(start, end);
            Subscription b = buildTransient(start, end);

            // The JPA identity contract: null id → equals() returns false
            assertNotEquals(a, b,
                    "Two transient (id=null) subscriptions must NOT be equal");
        }

        @Test
        @DisplayName("A transient subscription IS equal to itself by reference (this == o guard)")
        void transientSubscriptionIsEqualToItselfByReference() {
            // Subscription.equals() starts with `if (this == o) return true`, so a
            // transient
            // object (id==null) still returns true when compared to itself by reference.
            // This is standard Java / JPA practice.
            Subscription a = buildTransient(LocalDate.of(2025, 1, 1), LocalDate.of(2025, 12, 31));

            assertTrue(a.equals(a),
                    "A subscription must be equal to itself (reference identity guard)");
        }

        @Test
        @DisplayName("Same persisted ID → equal")
        void samePersistedIdIsEqual() {
            LocalDate start = LocalDate.of(2025, 1, 1);
            LocalDate end = LocalDate.of(2025, 12, 31);

            Subscription a = buildPersisted(42L, start, end);
            Subscription b = buildPersisted(42L, start, end);

            assertEquals(a, b, "Two subscriptions with the same non-null id must be equal");
        }

        @Test
        @DisplayName("Different persisted IDs → not equal")
        void differentPersistedIdsAreNotEqual() {
            LocalDate start = LocalDate.of(2025, 1, 1);
            LocalDate end = LocalDate.of(2025, 12, 31);

            Subscription a = buildPersisted(1L, start, end);
            Subscription b = buildPersisted(2L, start, end);

            assertNotEquals(a, b, "Subscriptions with different ids must NOT be equal");
        }

        @Test
        @DisplayName("equals() returns false when compared to null")
        void notEqualToNull() {
            Subscription a = buildPersisted(1L, LocalDate.of(2025, 1, 1), LocalDate.of(2025, 12, 31));
            assertNotEquals(null, a);
        }

        @Test
        @DisplayName("equals() returns false when compared to a different type")
        void notEqualToDifferentType() {
            Subscription a = buildPersisted(1L, LocalDate.of(2025, 1, 1), LocalDate.of(2025, 12, 31));
            assertNotEquals("not a subscription", a);
        }

        @Test
        @DisplayName("HashSet contains works correctly for persisted subscriptions")
        void hashSetContainsWorksForPersistedSubscriptions() {
            LocalDate start = LocalDate.of(2025, 1, 1);
            LocalDate end = LocalDate.of(2025, 12, 31);

            Subscription a = buildPersisted(10L, start, end);
            Subscription twin = buildPersisted(10L, start, end); // same id, different instance

            Set<Subscription> set = new HashSet<>();
            set.add(a);

            assertTrue(set.contains(twin),
                    "HashSet.contains() must return true for a subscription with the same id");
        }

        @Test
        @DisplayName("HashSet does NOT contain a subscription with a different id")
        void hashSetDoesNotContainDifferentId() {
            LocalDate start = LocalDate.of(2025, 1, 1);
            LocalDate end = LocalDate.of(2025, 12, 31);

            Subscription a = buildPersisted(10L, start, end);
            Subscription other = buildPersisted(99L, start, end);

            Set<Subscription> set = new HashSet<>();
            set.add(a);

            assertFalse(set.contains(other),
                    "HashSet.contains() must return false for a subscription with a different id");
        }

        @Test
        @DisplayName("HashSet treats transient subscriptions as distinct entries")
        void hashSetTreatsTransientSubscriptionsAsDistinct() {
            LocalDate start = LocalDate.of(2025, 1, 1);
            LocalDate end = LocalDate.of(2025, 12, 31);

            Subscription a = buildTransient(start, end);
            Subscription b = buildTransient(start, end);

            Set<Subscription> set = new HashSet<>();
            set.add(a);
            set.add(b);

            assertEquals(2, set.size(),
                    "Two transient subscriptions should both be stored in the HashSet as separate entries");
        }
    }
}
