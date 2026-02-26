package gr.aueb.gym.persistence;

import gr.aueb.gym.domain.Gym;
import jakarta.persistence.EntityTransaction;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class GymJPATest extends JPATest {

    @Test
    public void testGymCRUD() {
        EntityTransaction tx = em.getTransaction();
        tx.begin();
        List<Gym> gyms = em.createQuery("select g from Gym g", Gym.class).getResultList();
        assertEquals(1, gyms.size());
        Gym gym = gyms.get(0);

        // Update
        gym.setName("UpdatedGymName");
        em.merge(gym);
        tx.commit();

        tx.begin();
        Gym updatedGym = em.find(Gym.class, gym.getId());
        assertEquals("UpdatedGymName", updatedGym.getName());
        tx.commit();
    }

    @Test
    public void testGymWithTrainers() {
        List<Gym> gyms = em.createQuery("select distinct g from Gym g join fetch g.trainers", Gym.class)
                .getResultList();
        assertEquals(1, gyms.size());
        Gym gym = gyms.get(0);

        assertFalse(gym.getTrainers().isEmpty());
        assertEquals(1, gym.getTrainers().size());
        assertEquals("Jack", gym.getTrainers().iterator().next().getPersonalInfo().getFirstName());
    }
}
