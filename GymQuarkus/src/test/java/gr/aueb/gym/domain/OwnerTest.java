package gr.aueb.gym.domain;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class OwnerTest {


    PersonalInfo personalInfo;
    Gym gym;


    @BeforeEach
    public void setUp(){
        personalInfo = new PersonalInfo("johnathan", "banks", "bank@gmail.com");
        gym = new Gym();
    }


    @Test
    public void ownerMustHaveAGym() {
        Owner owner = new Owner();
        owner.setPersonalInfo(personalInfo);
        assertThrows(IllegalArgumentException.class, () -> owner.setGym(null));
    }

    @Test
    public void ownerInitializeNullConstructor() {
        assertThrows(IllegalArgumentException.class, () -> {
            Owner owner = new Owner(2L, personalInfo, null);
        });
    }


    //TODO test personal info test

    @Test
    public void personalInfoTest() {
        Owner owner = new Owner(1L, personalInfo, gym);
        Owner owner2 = new Owner(2L, personalInfo, gym);
        assertEquals(owner.getPersonalInfo(), owner2.getPersonalInfo());
        assertNotEquals(owner, owner2);
    }


    @Test
    public void  checkEqualities() {
        Owner owner = new Owner(1L, personalInfo, gym);
        Owner owner1 = new Owner(2L, personalInfo, gym);
        assertEquals(owner.getGym(), owner1.getGym());
        assertNotEquals(owner.getId(), owner1.getId());
        assertNotEquals(owner, owner1);
    }
}
