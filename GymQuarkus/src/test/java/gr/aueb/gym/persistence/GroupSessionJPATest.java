package gr.aueb.gym.persistence;

import gr.aueb.gym.domain.GroupSession;
import jakarta.persistence.EntityTransaction;
import org.junit.jupiter.api.Test;
import java.time.LocalTime;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class GroupSessionJPATest extends JPATest {

    @Test
    public void testGroupSessionCRUD() {
        EntityTransaction tx = em.getTransaction();
        tx.begin();
        List<GroupSession> groupSessions = em.createQuery("select s from GroupSession s", GroupSession.class)
                .getResultList();
        assertEquals(1, groupSessions.size());
        GroupSession groupSession = groupSessions.get(0);

        // Update
        LocalTime newTime = LocalTime.of(15, 0);
        groupSession.setTime(newTime);
        em.merge(groupSession);
        tx.commit();

        tx.begin();
        GroupSession updatedGroupSession = em.find(GroupSession.class, groupSession.getId());
        assertEquals(newTime, updatedGroupSession.getTime());
        tx.commit();
    }

    @Test
    public void testGroupSessionWithRoomAndClass() {
        List<GroupSession> sessions = em
                .createQuery("select s from GroupSession s join fetch s.room join fetch s.groupClass",
                        GroupSession.class)
                .getResultList();
        assertEquals(1, sessions.size());
        GroupSession session = sessions.get(0);

        assertNotNull(session.getRoom());
        assertEquals("Room A", session.getRoom().getRoomName());

        assertNotNull(session.getGroupClass());
        assertEquals(15, session.getGroupClass().getCapacity());
    }
}
