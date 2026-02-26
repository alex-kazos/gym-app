package gr.aueb.gym.persistence;

import gr.aueb.gym.domain.Room;
import jakarta.persistence.EntityTransaction;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class RoomJPATest extends JPATest {

    @Test
    public void testRoomCRUD() {
        EntityTransaction tx = em.getTransaction();
        tx.begin();
        List<Room> rooms = em.createQuery("select r from Room r", Room.class).getResultList();
        assertEquals(1, rooms.size());
        Room room = rooms.get(0);

        // Update
        room.setRoomName("UpdatedRoomName");
        em.merge(room);
        tx.commit();

        tx.begin();
        Room updatedRoom = em.find(Room.class, room.getId());
        assertEquals("UpdatedRoomName", updatedRoom.getRoomName());
        tx.commit();
    }
}
