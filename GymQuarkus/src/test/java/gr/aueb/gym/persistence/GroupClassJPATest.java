package gr.aueb.gym.persistence;

import gr.aueb.gym.domain.GroupClass;
import jakarta.persistence.EntityTransaction;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class GroupClassJPATest extends JPATest {

    @Test
    public void testGroupClassCRUD() {
        EntityTransaction tx = em.getTransaction();
        tx.begin();
        List<GroupClass> groupClasses = em.createQuery("select c from GroupClass c", GroupClass.class).getResultList();
        assertEquals(1, groupClasses.size());
        GroupClass groupClass = groupClasses.get(0);

        // Update
        groupClass.setCapacity(99);
        em.merge(groupClass);
        tx.commit();

        tx.begin();
        GroupClass updatedGroupClass = em.find(GroupClass.class, groupClass.getId());
        assertEquals(99, updatedGroupClass.getCapacity());
        tx.commit();
    }

    @Test
    public void testGroupClassRelationships() {
        List<GroupClass> results = em
                .createQuery("select c from GroupClass c join fetch c.gym join fetch c.trainer", GroupClass.class)
                .getResultList();
        assertEquals(1, results.size());
        GroupClass groupClass = results.get(0);

        assertNotNull(groupClass.getGym());
        assertEquals("The Iron Gym", groupClass.getGym().getName());

        assertNotNull(groupClass.getTrainer());
        assertEquals("Jack", groupClass.getTrainer().getPersonalInfo().getFirstName());
    }
}
