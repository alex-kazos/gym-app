package gr.aueb.gym.domain;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link Member}.
 *
 * Tests cover:
 * - Construction (valid member, PersonalInfo)
 * - Subscription relationship (addSubscription back-reference, gate checks,
 * overlap prevention, duplicate handling)
 * - Equality / identity
 */
@DisplayName("Member")
class MemberTest {


    private PersonalInfo info(String first, String last, String email) {
        return new PersonalInfo(first, last, email);
    }

    /** Creates a transient Member with the given PersonalInfo. */
    private Member member(PersonalInfo pi) {
        Member m = new Member();
        m.setPersonalInfo(pi);
        return m;
    }

    /** Creates a transient Member with a stock PersonalInfo. */
    private Member anyMember() {
        return member(info("Alice", "Smith", "alice@example.com"));
    }

    /**
     * Attaches an ACCEPTED RegisterRequest to the member so that addSubscription() can proceed past the gate check.
     */
    private RegisterRequest acceptedRequest(Member m) {
        RegisterRequest rr = new RegisterRequest();
        rr.setDecision(DecisionType.ACCEPTED);
        rr.setDateTime(LocalDateTime.now());
        m.setRegisterRequest(rr);
        rr.setMember(m);
        return rr;
    }

    /**
     * Builds a transient Subscription spanning the given date range with ACTIVE status.
     */
    private Subscription subscription(LocalDate start, LocalDate end) {
        Subscription s = new Subscription();
        s.setStartDate(start);
        s.setEndDate(end);
        s.setStatus(SubscriptionStatus.ACTIVE);
        return s;
    }

    // Construction

    @Nested
    @DisplayName("Construction")
    class ConstructionTests {

        @Test
        @DisplayName("No-arg constructor creates a Member with null PersonalInfo and empty collections")
        void noArgConstructorCreatesEmptyMember() {
            Member m = new Member();

            assertAll(
                    () -> assertNull(m.getId(), "id should be null (transient)"),
                    () -> assertNull(m.getPersonalInfo(), "PersonalInfo should be null before set"),
                    () -> assertNotNull(m.getSubscriptions(), "subscriptions set must never be null"),
                    () -> assertTrue(m.getSubscriptions().isEmpty(), "subscriptions must start empty"));
        }

        @Test
        @DisplayName("setPersonalInfo stores the PersonalInfo correctly")
        void setPersonalInfoStoresValue() {
            PersonalInfo pi = info("Bob", "Jones", "bob@example.com");
            Member m = new Member();
            m.setPersonalInfo(pi);

            assertSame(pi, m.getPersonalInfo(),
                    "getPersonalInfo() must return the exact object that was set");
        }

        @Test
        @DisplayName("PersonalInfo fields are accessible after construction")
        void personalInfoFieldsAccessible() {
            PersonalInfo pi = info("Carol", "White", "carol@example.com");
            Member m = member(pi);

            assertAll(
                    () -> assertEquals("Carol", m.getPersonalInfo().getFirstName()),
                    () -> assertEquals("White", m.getPersonalInfo().getLastName()),
                    () -> assertEquals("carol@example.com", m.getPersonalInfo().getEmail()));
        }

        @Test
        @DisplayName("Full-arg constructor sets all provided fields")
        void fullArgConstructorSetsAllFields() {
            PersonalInfo pi = info("Dan", "Brown", "dan@example.com");
            Set<Subscription> subs = new HashSet<>();

            Member m = new Member(99L, pi, new HashSet<>(), null, subs);

            assertAll(
                    () -> assertEquals(99L, m.getId(), "id"),
                    () -> assertSame(pi, m.getPersonalInfo(), "personalInfo"),
                    () -> assertSame(subs, m.getSubscriptions(), "subscriptions"));
        }

        @Test
        @DisplayName("setPersonalInfo(null) is accepted by the setter (runtime @Nonnull is advisory only)")
        void setPersonalInfoAcceptsNullAtRuntime() {
            Member m = new Member();
            assertDoesNotThrow(() -> m.setPersonalInfo(null),
                    "setter does not throw at runtime — null enforcement is DB-level only");
        }
    }

    // Subscription Relationship

    @Nested
    @DisplayName("Subscription Relationship")
    class SubscriptionRelationshipTests {

        @Test
        @DisplayName("addSubscription returns false when subscription is null")
        void addSubscriptionReturnsFalseForNull() {
            Member m = anyMember();
            acceptedRequest(m);

            assertFalse(m.addSubscription(null),
                    "addSubscription(null) must return false");
        }

        @Test
        @DisplayName("addSubscription returns false when member has no RegisterRequest")
        void addSubscriptionReturnsFalseWithNoRegisterRequest() {
            Member m = anyMember();
            // No register request attached
            Subscription sub = subscription(
                    LocalDate.of(2025, 1, 1),
                    LocalDate.of(2025, 12, 31));

            assertFalse(m.addSubscription(sub),
                    "addSubscription must return false when registerRequest is null");
        }

        @Test
        @DisplayName("addSubscription returns false when RegisterRequest decision is REJECTED")
        void addSubscriptionReturnsFalseWithRejectedRequest() {
            Member m = anyMember();
            RegisterRequest rr = new RegisterRequest();
            rr.setDecision(DecisionType.REJECTED);
            m.setRegisterRequest(rr);

            Subscription sub = subscription(
                    LocalDate.of(2025, 1, 1),
                    LocalDate.of(2025, 12, 31));

            assertFalse(m.addSubscription(sub),
                    "addSubscription must return false when decision is REJECTED");
        }

        @Test
        @DisplayName("addSubscription returns false when RegisterRequest decision is PENDING")
        void addSubscriptionReturnsFalseWithPendingRequest() {
            Member m = anyMember();
            RegisterRequest rr = new RegisterRequest();
            rr.setDecision(DecisionType.PENDING);
            m.setRegisterRequest(rr);

            Subscription sub = subscription(
                    LocalDate.of(2025, 1, 1),
                    LocalDate.of(2025, 12, 31));

            assertFalse(m.addSubscription(sub),
                    "addSubscription must return false when decision is PENDING");
        }

        @Test
        @DisplayName("addSubscription succeeds and sets the back-reference on the Subscription")
        void addSubscriptionSetsBackReference() {
            Member m = anyMember();
            acceptedRequest(m);

            Subscription sub = subscription(
                    LocalDate.of(2025, 1, 1),
                    LocalDate.of(2025, 12, 31));

            boolean added = m.addSubscription(sub);

            assertAll(
                    () -> assertTrue(added, "addSubscription must return true"),
                    () -> assertTrue(m.getSubscriptions().contains(sub), "Member must contain the subscription"),
                    () -> assertSame(m, sub.getMember(), "Subscription.getMember() must point back to the Member"));
        }

        @Test
        @DisplayName("Member contains the added subscription")
        void memberContainsAddedSubscription() {
            Member m = anyMember();
            acceptedRequest(m);

            Subscription sub = subscription(
                    LocalDate.of(2025, 6, 1),
                    LocalDate.of(2025, 8, 31));

            m.addSubscription(sub);

            assertTrue(m.getSubscriptions().contains(sub),
                    "getSubscriptions() must contain the subscription after addSubscription()");
        }

        @Test
        @DisplayName("addSubscription rejects overlapping ACTIVE subscription (overlap guard)")
        void addSubscriptionRejectsOverlappingActiveSub() {
            Member m = anyMember();
            acceptedRequest(m);

            // First subscription: Jan–Dec 2025
            Subscription first = subscription(
                    LocalDate.of(2025, 1, 1),
                    LocalDate.of(2025, 12, 31));
            m.addSubscription(first);

            // Second subscription overlaps (Jun 2025–Jun 2026)
            Subscription overlapping = subscription(
                    LocalDate.of(2025, 6, 1),
                    LocalDate.of(2026, 6, 30));

            boolean added = m.addSubscription(overlapping);

            assertFalse(added,
                    "addSubscription must return false when an ACTIVE subscription overlaps the new one");
            assertEquals(1, m.getSubscriptions().size(),
                    "Size must remain 1 after rejected overlap");
        }

        @Test
        @DisplayName("addSubscription allows a non-overlapping subscription after an existing one")
        void addSubscriptionAllowsNonOverlapping() {
            Member m = anyMember();
            acceptedRequest(m);

            // First subscription: Jan–Jun 2025
            Subscription first = subscription(
                    LocalDate.of(2025, 1, 1),
                    LocalDate.of(2025, 6, 30));
            m.addSubscription(first);

            // Second subscription: Jul–Dec 2025 (starts right after first ends)
            Subscription second = subscription(
                    LocalDate.of(2025, 7, 1),
                    LocalDate.of(2025, 12, 31));

            boolean added = m.addSubscription(second);

            assertTrue(added, "A non-overlapping subscription must be accepted");
            assertEquals(2, m.getSubscriptions().size(),
                    "Both subscriptions must be present after the second addSubscription()");
        }

        @Test
        @DisplayName("addSubscription allows a new subscription when the existing one is EXPIRED (not active)")
        void addSubscriptionAllowsWhenExistingIsExpired() {
            Member m = anyMember();
            acceptedRequest(m);

            // First subscription: EXPIRED (even though dates would overlap, status is not ACTIVE)
            Subscription expired = new Subscription();
            expired.setStartDate(LocalDate.of(2025, 1, 1));
            expired.setEndDate(LocalDate.of(2025, 12, 31));
            expired.setStatus(SubscriptionStatus.EXPIRED);
            m.getSubscriptions().add(expired);

            // New subscription with overlapping dates but the existing one is EXPIRED
            Subscription newSub = subscription(
                    LocalDate.of(2025, 6, 1),
                    LocalDate.of(2026, 6, 30));

            boolean added = m.addSubscription(newSub);

            assertTrue(added,
                    "Overlap check only applies to ACTIVE subscriptions — EXPIRED must not block");
        }

    }

    // Equality / Identity

    @Nested
    @DisplayName("Equality / Identity")
    class EqualityTests {

        @Test
        @DisplayName("Two transient Members (id == null) are NOT equal to each other")
        void transientMembersAreNotEqual() {
            Member a = anyMember();
            Member b = anyMember();

            assertNotEquals(a, b,
                    "Two transient (id=null) Members must not be equal");
        }

        @Test
        @DisplayName("A Member is equal to itself by reference (this == o guard)")
        void memberIsEqualToItself() {
            Member m = anyMember();
            assertEquals(m, m,
                    "A Member must be equal to itself");
        }

        @Test
        @DisplayName("Two Members with the same persisted id are equal")
        void samePersistedIdIsEqual() {
            Member a = anyMember();
            a.setId(7L);
            Member b = anyMember();
            b.setId(7L);

            assertEquals(a, b,
                    "Members with the same non-null id must be equal");
        }

        @Test
        @DisplayName("Two Members with different persisted ids are NOT equal")
        void differentPersistedIdsAreNotEqual() {
            Member a = anyMember();
            a.setId(1L);
            Member b = anyMember();
            b.setId(2L);

            assertNotEquals(a, b,
                    "Members with different ids must NOT be equal");
        }

        @Test
        @DisplayName("equals() returns false when compared to null")
        void notEqualToNull() {
            Member m = anyMember();
            m.setId(1L);

            assertNotEquals(null, m);
        }

        @Test
        @DisplayName("equals() returns false when compared to a different type")
        void notEqualToDifferentType() {
            Member m = anyMember();
            m.setId(1L);

            assertNotEquals("not a member", m);
        }

        @Test
        @DisplayName("HashSet contains works correctly for persisted Members")
        void hashSetContainsWorksForPersistedMembers() {
            Member a = anyMember();
            a.setId(42L);
            Member twin = anyMember();
            twin.setId(42L);

            Set<Member> set = new HashSet<>();
            set.add(a);

            assertTrue(set.contains(twin),
                    "HashSet.contains() must return true for a Member with the same id");
        }

        @Test
        @DisplayName("HashSet does NOT contain a Member with a different id")
        void hashSetDoesNotContainDifferentId() {
            Member a = anyMember();
            a.setId(1L);
            Member other = anyMember();
            other.setId(99L);

            Set<Member> set = new HashSet<>();
            set.add(a);

            assertFalse(set.contains(other),
                    "HashSet.contains() must return false for a Member with a different id");
        }

        @Test
        @DisplayName("HashSet treats transient Members as distinct entries")
        void hashSetTreatsTransientMembersAsDistinct() {
            Member a = anyMember();
            Member b = anyMember();

            Set<Member> set = new HashSet<>();
            set.add(a);
            set.add(b);

            assertEquals(2, set.size(),
                    "Two transient Members should be stored as separate entries in a HashSet");
        }
    }
}
