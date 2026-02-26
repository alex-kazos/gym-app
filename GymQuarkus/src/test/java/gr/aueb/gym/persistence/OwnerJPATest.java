package gr.aueb.gym.persistence;

import gr.aueb.gym.domain.Owner;
import jakarta.persistence.EntityTransaction;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class OwnerJPATest extends JPATest {

    @Test
    public void testOwnerCRUD() {
        EntityTransaction tx = em.getTransaction();
        tx.begin();
        List<Owner> owners = em.createQuery("select o from Owner o", Owner.class).getResultList();
        assertEquals(1, owners.size());
        Owner owner = owners.get(0);

        // Read
        assertNotNull(owner.getPersonalInfo().getFirstName());
        assertEquals("George", owner.getPersonalInfo().getFirstName());

        // Update
        owner.getPersonalInfo().setFirstName("UpdatedOwnerName");
        em.merge(owner);
        tx.commit();

        tx.begin();
        Owner updatedOwner = em.find(Owner.class, owner.getId());
        assertEquals("UpdatedOwnerName", updatedOwner.getPersonalInfo().getFirstName());
        tx.commit();
    }

    @Test
    public void testOwnerWithGym() {
        List<Owner> owners = em.createQuery("select o from Owner o join fetch o.gym", Owner.class).getResultList();
        assertEquals(1, owners.size());

        Owner owner = owners.get(0);
        assertNotNull(owner.getGym());
        assertEquals("The Iron Gym", owner.getGym().getName());
    }
}
