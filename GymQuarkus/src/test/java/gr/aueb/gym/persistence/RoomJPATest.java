package gr.aueb.gym.persistence;

import gr.aueb.gym.domain.GroupClass;
import gr.aueb.gym.domain.GroupSession;
import gr.aueb.gym.domain.Room;
import jakarta.persistence.EntityTransaction;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class RoomJPATest extends JPATest {

    @Test
    public void testCreateRoom() {
        EntityTransaction tx = em.getTransaction();
        tx.begin();

        Room newRoom = new Room();
        newRoom.setRoomName("Test Room");
        newRoom.setCapacity(10);
        em.persist(newRoom);

        tx.commit();

        Room foundRoom = em.find(Room.class, newRoom.getId());
        assertNotNull(foundRoom);
        assertEquals("Test Room", foundRoom.getRoomName());
        assertEquals(10, foundRoom.getCapacity());
    }

    @Test
    public void testUpdateRoom() {
        List<Room> rooms = em.createQuery("select r from Room r where r.roomName = 'Room A'", Room.class).getResultList();
        assertFalse(rooms.isEmpty());
        Room room = rooms.get(0);

        EntityTransaction tx = em.getTransaction();
        tx.begin();
        room.setRoomName("Updated Room A");
        room.setCapacity(25);
        tx.commit();

        Room updatedRoom = em.find(Room.class, room.getId());
        assertEquals("Updated Room A", updatedRoom.getRoomName());
        assertEquals(25, updatedRoom.getCapacity());
    }

    @Test
    public void testDeleteRoom() {
        Room roomToDelete = new Room();
        roomToDelete.setRoomName("Room to be Deleted");
        roomToDelete.setCapacity(5);

        EntityTransaction tx = em.getTransaction();
        tx.begin();
        em.persist(roomToDelete);
        tx.commit();

        Long roomId = roomToDelete.getId();

        tx.begin();
        Room persistedRoom = em.find(Room.class, roomId);
        assertNotNull(persistedRoom);
        em.remove(persistedRoom);
        tx.commit();

        Room deletedRoom = em.find(Room.class, roomId);
        assertNull(deletedRoom);
    }

    @Test
    public void testRoomWithGroupSessions() {
        List<GroupClass> groupClasses = em.createQuery("select gc from GroupClass gc", GroupClass.class).getResultList();
        assertFalse(groupClasses.isEmpty());
        GroupClass groupClass = groupClasses.get(0);

        Room room = new Room();
        room.setRoomName("Yoga Room");
        room.setCapacity(15);

        GroupSession session = new GroupSession();
        session.setDate(LocalDate.now().plusDays(1));
        session.setTime(LocalTime.of(9, 0));
        session.setGroupClass(groupClass);
        room.addGroupSession(session);

        EntityTransaction tx = em.getTransaction();
        tx.begin();
        em.persist(room);
        tx.commit();

        em.clear();

        Room foundRoom = em.find(Room.class, room.getId());
        assertNotNull(foundRoom);
        assertFalse(foundRoom.getGroupSessions().isEmpty());
        assertEquals(1, foundRoom.getGroupSessions().size());
        assertEquals("Yoga Room", foundRoom.getGroupSessions().iterator().next().getRoom().getRoomName());
    }
}
