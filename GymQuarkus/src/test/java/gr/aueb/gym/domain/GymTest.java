package gr.aueb.gym.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class GymTest {

    PersonalInfo personalInfo;
    Gym gym;


    @BeforeEach
    public void setUp(){
        personalInfo = new PersonalInfo("johnathan", "banks", "bank@gmail.com");
        gym = new Gym();
    }

    @Test
    public void setOwnerReference() {
        gym.setName("stars");
        gym.setLocation("athens");

        Owner owner = new Owner();
        owner.setPersonalInfo(personalInfo);

        gym.setOwner(owner);

        assertEquals("athens", gym.getLocation());
        assertEquals(gym.getOwner(), owner);
        assertEquals(owner.getGym(), gym);
    }


    @Test
    public void ownerShouldNotBelongToTwoGyms() {
        gym.setName("A");

        Gym gym2 = new Gym();
        gym2.setName("B");

        Owner owner = new Owner();

        gym.setOwner(owner);

        assertThrows(IllegalStateException.class,
                () -> gym2.setOwner(owner));
    }

    @Test
    public void gymCanExistWithoutOwner() {
        gym = new Gym(2L, "new", "patras", null, new HashSet<>());

        assertNull(gym.getOwner());
    }


    @Test
    public void trainerReferenceToGym(){
        gym.setName("diamonds");

        Trainer trainer = new Trainer();
        trainer.setPersonalInfo(personalInfo);

        boolean trainerAdded = gym.addTrainer(trainer);
        assertTrue(trainerAdded);
        assertTrue(gym.getTrainers().stream().anyMatch(trainerStream -> trainerStream.equals(trainer)));
        assertEquals(gym, trainer.getGym());
    }


    @Test
    public void addNullTrainerThrowsException(){
        gym.setName("skies");
        Trainer trainer = null;
        assertThrows(IllegalArgumentException.class, () -> gym.addTrainer(trainer));
    }

    @Test
    public void addSameTrainerThrowsException(){
        gym.setName("twice a trainer");

        Trainer trainer = new Trainer();
        trainer.setPersonalInfo(personalInfo);
        gym.addTrainer(trainer);

        assertThrows(IllegalArgumentException.class, ()-> gym.addTrainer(trainer));
    }

    @Test
    public void testTrainersSet() {
        Set<Trainer> trainerSet  = new HashSet<>();
        Trainer trainer;
        for (int i = 0; i < 5; i++) {
            trainer = new Trainer();
            trainerSet.add(trainer);
        }

        gym.setTrainers(trainerSet);
        assertEquals(5, gym.getTrainers().size());
    }
}