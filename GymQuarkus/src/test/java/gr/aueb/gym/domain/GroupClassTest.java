package gr.aueb.gym.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.DayOfWeek;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for {@link GroupClass}.
 *
 * Tests cover:
 * - Construction (defaults, getters/setters)
 * - Capacity validation (positive-only guard)
 * - addGroupSession() relationship management (null guard, back-reference)
 * - addSubscription() relationship management (null guard, back-reference)
 * - Equality / identity (JPA id-based)
 */
@DisplayName("GroupClass")
class GroupClassTest {

    private GroupClass groupClass;
    private Trainer trainer;

    @BeforeEach
    void setup() {
        trainer = new Trainer();
        trainer.setId(1L);

        groupClass = new GroupClass();
        groupClass.setId(1L);
        groupClass.setCapacity(10);
        groupClass.setTrainer(trainer);
        groupClass.setProgramType(ProgramType.YOGA);
        groupClass.setWeekDay(DayOfWeek.MONDAY);
    }

    // Construction / Getters & Setters

    @Nested
    @DisplayName("Construction")
    class ConstructionTests {

        @Test
        @DisplayName("No-arg constructor creates a GroupClass with empty session and subscription sets")
        void noArgConstructorCreatesEmptyCollections() {
            GroupClass gc = new GroupClass();

            assertAll(
                    () -> assertNull(gc.getId(), "id should be null (transient)"),
                    () -> assertNotNull(gc.getGroupSessions(), "groupSessions must never be null"),
                    () -> assertTrue(gc.getGroupSessions().isEmpty(), "groupSessions must start empty"),
                    () -> assertNotNull(gc.getSubscriptions(), "subscriptions must never be null"),
                    () -> assertTrue(gc.getSubscriptions().isEmpty(), "subscriptions must start empty"));
        }

        @Test
        @DisplayName("setProgramType and getProgramType round-trip")
        void programTypeIsStoredCorrectly() {
            groupClass.setProgramType(ProgramType.SPINNING);

            assertEquals(ProgramType.SPINNING, groupClass.getProgramType());
        }

        @Test
        @DisplayName("setWeekDay and getWeekDay round-trip")
        void weekDayIsStoredCorrectly() {
            groupClass.setWeekDay(DayOfWeek.WEDNESDAY);

            assertEquals(DayOfWeek.WEDNESDAY, groupClass.getWeekDay());
        }

        @Test
        @DisplayName("setTrainer and getTrainer round-trip")
        void trainerIsStoredCorrectly() {
            Trainer t = new Trainer();
            t.setId(99L);
            groupClass.setTrainer(t);

            assertSame(t, groupClass.getTrainer());
        }

        @Test
        @DisplayName("setGym and getGym round-trip")
        void gymIsStoredCorrectly() {
            Gym gym = new Gym();
            gym.setId(42L);
            groupClass.setGym(gym);

            assertSame(gym, groupClass.getGym());
        }
    }

    // Capacity validation

    @Nested
    @DisplayName("Capacity")
    class CapacityTests {

        @Test
        @DisplayName("setCapacity accepts a positive value")
        void setCapacityAcceptsPositiveValue() {
            groupClass.setCapacity(20);

            assertEquals(20, groupClass.getCapacity());
        }

        @Test
        @DisplayName("setCapacity(0) throws RuntimeException")
        void setCapacityZeroThrows() {
            assertThrows(RuntimeException.class,
                    () -> groupClass.setCapacity(0),
                    "Capacity of 0 must be rejected");
        }

        @Test
        @DisplayName("setCapacity with a negative value throws RuntimeException")
        void setCapacityNegativeThrows() {
            assertThrows(RuntimeException.class,
                    () -> groupClass.setCapacity(-5),
                    "Negative capacity must be rejected");
        }
    }

    // addGroupSession

    @Nested
    @DisplayName("addGroupSession")
    class AddGroupSessionTests {

        @Test
        @DisplayName("addGroupSession(null) returns false and leaves sessions unchanged")
        void addNullGroupSessionReturnsFalse() {
            boolean result = groupClass.addGroupSession(null);

            assertFalse(result, "addGroupSession(null) must return false");
            assertTrue(groupClass.getGroupSessions().isEmpty());
        }

        @Test
        @DisplayName("addGroupSession with a valid session returns true")
        void addValidGroupSessionReturnsTrue() {
            GroupSession session = new GroupSession();
            session.setId(10L);

            boolean result = groupClass.addGroupSession(session);

            assertTrue(result, "addGroupSession must return true for a valid session");
        }

        @Test
        @DisplayName("addGroupSession adds the session to the groupSessions set")
        void addGroupSessionPopulatesSet() {
            GroupSession session = new GroupSession();
            session.setId(10L);

            groupClass.addGroupSession(session);

            assertTrue(groupClass.getGroupSessions().contains(session));
        }

        @Test
        @DisplayName("addGroupSession sets the back-reference on the session")
        void addGroupSessionSetsBackReference() {
            GroupSession session = new GroupSession();
            session.setId(10L);

            groupClass.addGroupSession(session);

            assertSame(groupClass, session.getGroupClass(),
                    "GroupSession.getGroupClass() must point back to the GroupClass");
        }

        @Test
        @DisplayName("addGroupSession can add multiple distinct sessions")
        void addMultipleGroupSessions() {
            GroupSession s1 = new GroupSession();
            s1.setId(1L);
            GroupSession s2 = new GroupSession();
            s2.setId(2L);

            groupClass.addGroupSession(s1);
            groupClass.addGroupSession(s2);

            assertEquals(2, groupClass.getGroupSessions().size());
        }
    }

    // addSubscription

    @Nested
    @DisplayName("addSubscription")
    class AddSubscriptionTests {

        /**
         * Concrete subclass of the abstract GroupClassSubscription used only for testing.
         */
        private GroupMonthlySubscription subscription() {
            GroupMonthlySubscription sub = new GroupMonthlySubscription();
            sub.setId(100L);
            return sub;
        }

        @Test
        @DisplayName("addSubscription(null) returns false and leaves subscriptions unchanged")
        void addNullSubscriptionReturnsFalse() {
            boolean result = groupClass.addSubscription(null);

            assertFalse(result, "addSubscription(null) must return false");
            assertTrue(groupClass.getSubscriptions().isEmpty());
        }

        @Test
        @DisplayName("addSubscription with a valid subscription returns true")
        void addValidSubscriptionReturnsTrue() {
            boolean result = groupClass.addSubscription(subscription());

            assertTrue(result, "addSubscription must return true for a valid subscription");
        }

        @Test
        @DisplayName("addSubscription adds the subscription to the subscriptions set")
        void addSubscriptionPopulatesSet() {
            GroupMonthlySubscription sub = subscription();

            groupClass.addSubscription(sub);

            assertTrue(groupClass.getSubscriptions().contains(sub));
        }

        @Test
        @DisplayName("addSubscription sets the back-reference on the subscription")
        void addSubscriptionSetsBackReference() {
            GroupMonthlySubscription sub = subscription();

            groupClass.addSubscription(sub);

            assertSame(groupClass, sub.getGroupClass(),
                    "GroupClassSubscription.getGroupClass() must point back to the GroupClass");
        }

        @Test
        @DisplayName("addSubscription can add multiple distinct subscriptions")
        void addMultipleSubscriptions() {
            GroupMonthlySubscription sub1 = subscription();
            sub1.setId(101L);
            GroupMonthlySubscription sub2 = subscription();
            sub2.setId(102L);

            groupClass.addSubscription(sub1);
            groupClass.addSubscription(sub2);

            assertEquals(2, groupClass.getSubscriptions().size());
        }
    }

    // Equality / Identity (JPA id-based)

    @Nested
    @DisplayName("Equality / Identity")
    class EqualityTests {

        @Test
        @DisplayName("A GroupClass is equal to itself (same reference)")
        void equalToItself() {
            assertEquals(groupClass, groupClass);
        }

        @Test
        @DisplayName("Two GroupClass instances with the same id are equal")
        void sameIdIsEqual() {
            GroupClass other = new GroupClass();
            other.setId(1L);

            assertEquals(groupClass, other);
        }

        @Test
        @DisplayName("Two GroupClass instances with different ids are NOT equal")
        void differentIdsAreNotEqual() {
            GroupClass other = new GroupClass();
            other.setId(999L);

            assertNotEquals(groupClass, other);
        }

        @Test
        @DisplayName("Two transient GroupClass instances (id == null) are NOT equal to each other")
        void transientInstancesAreNotEqual() {
            GroupClass a = new GroupClass();
            GroupClass b = new GroupClass();

            assertNotEquals(a, b,
                    "Transient (id=null) instances must not be equal");
        }

        @Test
        @DisplayName("equals() returns false when compared to null")
        void notEqualToNull() {
            assertNotEquals(null, groupClass);
        }

        @Test
        @DisplayName("equals() returns false when compared to a different type")
        void notEqualToDifferentType() {
            assertNotEquals("not a GroupClass", groupClass);
        }

        @Test
        @DisplayName("hashCode() is consistent (getClass().hashCode())")
        void hashCodeIsConsistent() {
            GroupClass a = new GroupClass();
            a.setId(5L);
            GroupClass b = new GroupClass();
            b.setId(5L);

            assertEquals(a.hashCode(), b.hashCode(),
                    "Equal GroupClass instances must have the same hashCode");
        }

        @Test
        @DisplayName("HashSet contains works correctly for persisted GroupClass instances")
        void hashSetContainsWorksForPersistedInstances() {
            GroupClass twin = new GroupClass();
            twin.setId(1L); // same id as groupClass

            Set<GroupClass> set = new HashSet<>();
            set.add(groupClass);

            assertTrue(set.contains(twin));
        }
    }
}
