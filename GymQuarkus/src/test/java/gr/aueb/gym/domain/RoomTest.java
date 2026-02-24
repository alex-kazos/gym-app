package gr.aueb.gym.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

class RoomTest {

    Room room;

    @BeforeEach
    void setup() {
        room = new Room();
        room.setId(1L);
        room.setGroupSessions(new ArrayList<>());
    }

    @Test
    void allowSettingPositiveCapacity() {
        room.setCapacity(20);

        assertEquals(20, room.getCapacity());
    }

    @Test
    void denySettingNegativeOrZeroCapacity() {
        // Περιμένουμε RuntimeException αν η χωρητικότητα δεν είναι θετική
        assertThrows(RuntimeException.class, () -> {
            room.setCapacity(-5);
        });

        assertThrows(RuntimeException.class, () -> {
            room.setCapacity(0);
        });
    }

    @Test
    void allowAddingGroupSession() {
        GroupSession session = new GroupSession();
        boolean result = room.addGroupSession(session);

        assertTrue(result);
        assertTrue(room.getGroupSessions().contains(session));
        assertEquals(room, session.getRoom());
    }

    @Test
    void denyAddingNullGroupSession() {
        boolean result = room.addGroupSession(null);

        assertFalse(result);
        assertTrue(room.getGroupSessions().isEmpty());
    }

    @Test
    void allowEqualityBasedOnId() {
        Room room1 = new Room();
        room1.setId(5L);

        Room room2 = new Room();
        room2.setId(5L);

        assertEquals(room1, room2);
    }

    @Test
    void denyEqualityForDifferentIds() {
        Room room1 = new Room();
        room1.setId(5L);

        Room room2 = new Room();
        room2.setId(10L);

        assertNotEquals(room1, room2);
    }
}