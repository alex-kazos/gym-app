package gr.aueb.gym.persistence;

import gr.aueb.gym.domain.Trainer;
import gr.aueb.gym.domain.TrainerType;
import jakarta.persistence.EntityTransaction;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class TrainerJPATest extends JPATest {

    @Test
    public void testTrainerCRUD() {
        EntityTransaction tx = em.getTransaction();
        tx.begin();
        List<Trainer> trainers = em.createQuery("select t from Trainer t", Trainer.class).getResultList();
        assertEquals(1, trainers.size());
        Trainer trainer = trainers.get(0);

        // Update
        trainer.setTrainerType(TrainerType.PERSONAL_TRAINER);
        em.merge(trainer);
        tx.commit();

        tx.begin();
        Trainer updatedTrainer = em.find(Trainer.class, trainer.getId());
        assertEquals(TrainerType.PERSONAL_TRAINER, updatedTrainer.getTrainerType());
        tx.commit();
    }

    @Test
    public void testTrainerWithGym() {
        List<Trainer> trainers = em.createQuery("select t from Trainer t join fetch t.gym", Trainer.class)
                .getResultList();
        assertEquals(1, trainers.size());
        Trainer trainer = trainers.get(0);

        assertNotNull(trainer.getGym());
        assertEquals("The Iron Gym", trainer.getGym().getName());
    }
}
