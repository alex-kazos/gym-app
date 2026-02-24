package gr.aueb.gym.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashSet;

import static org.junit.jupiter.api.Assertions.*;

class TrainerTest {

    Trainer trainer;

    @BeforeEach
    void setup() {
        trainer = new Trainer();
        trainer.setGroupClasses(new HashSet<>());
    }

    @Test
    void allowTrainerTypeToBeStoredCorrectly() {
        trainer.setTrainerType(TrainerType.PERSONAL_TRAINER);

        assertEquals(TrainerType.PERSONAL_TRAINER, trainer.getTrainerType());
    }

    @Test
    void denyCreationWithoutRequiredFields() {
        // Δοκιμάζουμε να φτιάξουμε έναν Trainer χωρίς τα απαραίτητα πεδία (PersonalInfo, Gym)
        Trainer incompleteTrainer = new Trainer(null, null, null, null);

        assertNull(incompleteTrainer.getPersonalInfo());
        assertNull(incompleteTrainer.getGym());
        assertNull(incompleteTrainer.getId());
    }

    @Test
    void allowEqualityBasedOnId() {
        Trainer trainer1 = new Trainer();
        trainer1.setId(1L);

        Trainer trainer2 = new Trainer();
        trainer2.setId(1L);

        assertEquals(trainer1, trainer2);
        assertEquals(trainer1.hashCode(), trainer2.hashCode());
    }

    @Test
    void denyEqualityForDifferentIds() {
        Trainer trainer1 = new Trainer();
        trainer1.setId(1L);

        Trainer trainer2 = new Trainer();
        trainer2.setId(2L);

        assertNotEquals(trainer1, trainer2);
    }

    @Test
    void allowAddingGroupClass() {
        GroupClass groupClass = new GroupClass();
        boolean result = trainer.addGroupClass(groupClass);

        assertTrue(result);
        assertTrue(trainer.getGroupClasses().contains(groupClass));
        assertEquals(trainer, groupClass.getTrainer());
    }

    @Test
    void denyAddingNullGroupClass() {
        boolean result = trainer.addGroupClass(null);

        assertFalse(result);
        assertTrue(trainer.getGroupClasses().isEmpty());
    }
}