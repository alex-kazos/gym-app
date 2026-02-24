package gr.aueb.gym.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link GroupMonthlySubscription}.
 *
 * Inheritance chain:
 * GroupMonthlySubscription → GroupClassSubscription (abstract) → (separate from
 * Subscription)
 *
 * Tests cover:
 * - Inheritance (is-a GroupClassSubscription, has calculateFee, getId,
 * getSubscription, etc.)
 * - Accepts a valid (non-negative) monthlyFee
 * - Rejects null or negative monthlyFee
 */
@DisplayName("GroupMonthlySubscription")
class GroupMonthlySubscriptionTest {

        /** Minimal transient GroupMonthlySubscription with a given monthlyFee. */
        private GroupMonthlySubscription build(BigDecimal fee) {
                GroupMonthlySubscription gms = new GroupMonthlySubscription();
                gms.setMonthlyFee(fee);
                return gms;
        }

        // Inheritance

        @Nested
        @DisplayName("Inheritance")
        class InheritanceTests {

                @Test
                @DisplayName("GroupMonthlySubscription is an instance of GroupClassSubscription")
                void isInstanceOfGroupClassSubscription() {
                        GroupMonthlySubscription gms = new GroupMonthlySubscription();
                        assertInstanceOf(GroupClassSubscription.class, gms,
                                        "GroupMonthlySubscription must extend GroupClassSubscription");
                }

                @Test
                @DisplayName("Inherits getId / setId from GroupClassSubscription")
                void inheritsIdAccessors() {
                        GroupMonthlySubscription gms = new GroupMonthlySubscription();
                        assertNull(gms.getId(), "Transient id should be null");

                        gms.setId(7L);
                        assertEquals(7L, gms.getId(), "setId / getId must work after manual assignment");
                }

                @Test
                @DisplayName("Inherits getSubscription / setSubscription from GroupClassSubscription")
                void inheritsSubscriptionAccessors() {
                        Subscription sub = new Subscription();
                        sub.setStartDate(LocalDate.of(2025, 1, 1));
                        sub.setEndDate(LocalDate.of(2025, 12, 31));

                        GroupMonthlySubscription gms = new GroupMonthlySubscription();
                        assertNull(gms.getSubscription(), "Subscription reference should be null before set");

                        gms.setSubscription(sub);
                        assertSame(sub, gms.getSubscription(),
                                        "getSubscription() must return the same instance that was set");
                }

                @Test
                @DisplayName("Inherits getGroupClass / setGroupClass from GroupClassSubscription")
                void inheritsGroupClassAccessors() {
                        GroupClass gc = new GroupClass();
                        GroupMonthlySubscription gms = new GroupMonthlySubscription();

                        gms.setGroupClass(gc);
                        assertSame(gc, gms.getGroupClass(),
                                        "getGroupClass() must return the same GroupClass that was set");
                }

                @Test
                @DisplayName("Implements calculateFee() from GroupClassSubscription (not null)")
                void implementsCalculateFee() {
                        // calculateFee is abstract in GroupClassSubscription; the concrete override
                        // must be present (no AbstractMethodError / UnsupportedOperationException).
                        GroupMonthlySubscription gms = new GroupMonthlySubscription(BigDecimal.valueOf(50));

                        // With no subscription linked the method should return ZERO gracefully
                        BigDecimal fee = gms.calculateFee(java.util.Collections.emptyList(),
                                        LocalDate.of(2025, 6, 1));

                        assertNotNull(fee, "calculateFee() must never return null");
                        assertEquals(BigDecimal.ZERO, fee,
                                        "With no subscription set, calculateFee() should return ZERO");
                }

                @Test
                @DisplayName("Full-arg constructor sets all inherited + own fields")
                void fullArgConstructorSetsAllFields() {
                        Subscription sub = new Subscription();
                        sub.setStartDate(LocalDate.of(2025, 1, 1));
                        sub.setEndDate(LocalDate.of(2025, 12, 31));
                        GroupClass gc = new GroupClass();
                        BigDecimal fee = BigDecimal.valueOf(45.00);

                        GroupMonthlySubscription gms = new GroupMonthlySubscription(99L, sub, gc, fee);

                        assertAll(
                                        () -> assertEquals(99L, gms.getId(), "id from parent ctor"),
                                        () -> assertSame(sub, gms.getSubscription(), "subscription from parent ctor"),
                                        () -> assertSame(gc, gms.getGroupClass(), "groupClass from parent ctor"),
                                        () -> assertEquals(fee, gms.getMonthlyFee(), "monthlyFee from own ctor"));
                }

                @Test
                @DisplayName("Inherits JPA identity equals: same id → equal")
                void inheritsEqualsWithSameId() {
                        GroupMonthlySubscription a = new GroupMonthlySubscription();
                        a.setId(1L);
                        GroupMonthlySubscription b = new GroupMonthlySubscription();
                        b.setId(1L);

                        assertEquals(a, b,
                                        "Two GroupMonthlySubscription instances with the same id must be equal (inherited equals)");
                }

                @Test
                @DisplayName("Inherits JPA identity equals: different id → not equal")
                void inheritsEqualsWithDifferentId() {
                        GroupMonthlySubscription a = new GroupMonthlySubscription();
                        a.setId(1L);
                        GroupMonthlySubscription b = new GroupMonthlySubscription();
                        b.setId(2L);

                        assertNotEquals(a, b,
                                        "GroupMonthlySubscription instances with different ids must NOT be equal");
                }

                @Test
                @DisplayName("Inherits JPA identity equals: transient instances are not equal")
                void inheritsEqualsTransientNotEqual() {
                        GroupMonthlySubscription a = new GroupMonthlySubscription();
                        GroupMonthlySubscription b = new GroupMonthlySubscription();

                        assertNotEquals(a, b,
                                        "Two transient (id=null) GroupMonthlySubscription instances must NOT be equal");
                }
        }

        // monthlyFee — valid values

        @Nested
        @DisplayName("monthlyFee — valid values")
        class ValidMonthlyFeeTests {

                @Test
                @DisplayName("Accepts a positive monthlyFee")
                void acceptsPositiveMonthlyFee() {
                        BigDecimal fee = BigDecimal.valueOf(49.99);
                        GroupMonthlySubscription gms = build(fee);

                        assertEquals(fee, gms.getMonthlyFee(),
                                        "getMonthlyFee() must return the positive value that was set");
                }

                @Test
                @DisplayName("Accepts zero as monthlyFee (free subscription)")
                void acceptsZeroMonthlyFee() {
                        GroupMonthlySubscription gms = build(BigDecimal.ZERO);
                        assertEquals(BigDecimal.ZERO, gms.getMonthlyFee(),
                                        "A zero monthlyFee (free subscription) must be accepted");
                }

                @Test
                @DisplayName("Single-arg constructor stores monthlyFee correctly")
                void singleArgConstructorStoresFee() {
                        BigDecimal fee = BigDecimal.valueOf(30);
                        GroupMonthlySubscription gms = new GroupMonthlySubscription(fee);

                        assertEquals(fee, gms.getMonthlyFee(),
                                        "Single-arg constructor must persist the provided fee");
                }

                @Test
                @DisplayName("monthlyFee can be updated via setter")
                void monthlyFeeCanBeUpdated() {
                        GroupMonthlySubscription gms = build(BigDecimal.valueOf(30));
                        gms.setMonthlyFee(BigDecimal.valueOf(60));

                        assertEquals(BigDecimal.valueOf(60), gms.getMonthlyFee(),
                                        "setMonthlyFee() must update the stored value");
                }
        }

        // monthlyFee — invalid values

        @Nested
        @DisplayName("monthlyFee — invalid values")
        class InvalidMonthlyFeeTests {

                @Test
                @DisplayName("Should reject a negative monthlyFee")
                void shouldRejectNegativeMonthlyFee() {
                        GroupMonthlySubscription gms = new GroupMonthlySubscription();

                        assertThrows(
                                        IllegalArgumentException.class,
                                        () -> gms.setMonthlyFee(BigDecimal.valueOf(-1)),
                                        "A negative monthlyFee should be rejected with IllegalArgumentException");
                }

                @Test
                @DisplayName("Should reject a large negative monthlyFee")
                void shouldRejectLargeNegativeMonthlyFee() {
                        GroupMonthlySubscription gms = new GroupMonthlySubscription();

                        assertThrows(
                                        IllegalArgumentException.class,
                                        () -> gms.setMonthlyFee(BigDecimal.valueOf(-9999.99)),
                                        "Any negative monthlyFee, large or small, should be rejected");
                }

                @Test
                @DisplayName("Should reject null monthlyFee")
                void shouldRejectNullMonthlyFee() {
                        GroupMonthlySubscription gms = new GroupMonthlySubscription();

                        assertThrows(
                                        IllegalArgumentException.class,
                                        () -> gms.setMonthlyFee(null),
                                        "A null monthlyFee should be rejected with IllegalArgumentException");
                }
        }

        // calculateFee integration

        @Nested
        @DisplayName("calculateFee behaviour")
        class CalculateFeeTests {

                private Subscription activeSubscription(LocalDate start, LocalDate end) {
                        Subscription sub = new Subscription();
                        sub.setStartDate(start);
                        sub.setEndDate(end);
                        return sub;
                }

                @Test
                @DisplayName("Returns monthlyFee when billingMonth overlaps active subscription")
                void returnsMonthlyFeeWhenBillingMonthOverlaps() {
                        BigDecimal fee = BigDecimal.valueOf(55);
                        Subscription sub = activeSubscription(
                                        LocalDate.of(2025, 1, 1),
                                        LocalDate.of(2025, 12, 31));

                        GroupMonthlySubscription gms = new GroupMonthlySubscription(fee);
                        gms.setSubscription(sub);

                        BigDecimal result = gms.calculateFee(
                                        java.util.Collections.emptyList(),
                                        LocalDate.of(2025, 6, 1));

                        assertEquals(fee, result,
                                        "calculateFee() must return monthlyFee when billing month is within subscription period");
                }

                @Test
                @DisplayName("Returns ZERO when billingMonth is before subscription start")
                void returnsZeroWhenBillingMonthBeforeStart() {
                        Subscription sub = activeSubscription(
                                        LocalDate.of(2025, 6, 1),
                                        LocalDate.of(2025, 12, 31));

                        GroupMonthlySubscription gms = new GroupMonthlySubscription(BigDecimal.valueOf(55));
                        gms.setSubscription(sub);

                        BigDecimal result = gms.calculateFee(
                                        java.util.Collections.emptyList(),
                                        LocalDate.of(2025, 1, 1)); // January — before start in June

                        assertEquals(BigDecimal.ZERO, result,
                                        "calculateFee() must return ZERO when billing month is before subscription start");
                }

                @Test
                @DisplayName("Returns ZERO when billingMonth is after subscription end")
                void returnsZeroWhenBillingMonthAfterEnd() {
                        Subscription sub = activeSubscription(
                                        LocalDate.of(2025, 1, 1),
                                        LocalDate.of(2025, 3, 31));

                        GroupMonthlySubscription gms = new GroupMonthlySubscription(BigDecimal.valueOf(55));
                        gms.setSubscription(sub);

                        BigDecimal result = gms.calculateFee(
                                        java.util.Collections.emptyList(),
                                        LocalDate.of(2025, 6, 1)); // June — after end in March

                        assertEquals(BigDecimal.ZERO, result,
                                        "calculateFee() must return ZERO when billing month is after subscription end");
                }

                @Test
                @DisplayName("Returns ZERO when monthlyFee field is null (e.g. JPA-loaded entity with no value)")
                void returnsZeroWhenMonthlyFeeIsNull() {
                        Subscription sub = activeSubscription(
                                        LocalDate.of(2025, 1, 1),
                                        LocalDate.of(2025, 12, 31));

                        // Pass null directly via the full-arg constructor (bypasses setter validation)
                        GroupMonthlySubscription gms = new GroupMonthlySubscription(null, sub, null, null);

                        BigDecimal result = gms.calculateFee(
                                        java.util.Collections.emptyList(),
                                        LocalDate.of(2025, 6, 1));

                        assertEquals(BigDecimal.ZERO, result,
                                        "calculateFee() must return ZERO when the internal monthlyFee field is null");
                }

                @Test
                @DisplayName("Returns ZERO when billingMonth is null")
                void returnsZeroWhenBillingMonthIsNull() {
                        GroupMonthlySubscription gms = new GroupMonthlySubscription(BigDecimal.valueOf(55));
                        gms.setSubscription(activeSubscription(
                                        LocalDate.of(2025, 1, 1),
                                        LocalDate.of(2025, 12, 31)));

                        BigDecimal result = gms.calculateFee(java.util.Collections.emptyList(), null);

                        assertEquals(BigDecimal.ZERO, result,
                                        "calculateFee() must return ZERO when billingMonth argument is null");
                }
        }
}
