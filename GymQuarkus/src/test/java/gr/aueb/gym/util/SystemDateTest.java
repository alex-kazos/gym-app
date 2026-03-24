package gr.aueb.gym.util;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

public class SystemDateTest {

    @AfterEach
    public void tearDown() {
        SystemDate.removeStub();
    }


    @Test
    public void testSetStub() {
        LocalDate stubDate = LocalDate.of(2025, 1, 1);
        SystemDate.setStub(stubDate);
        
        Assertions.assertEquals(stubDate, SystemDate.now());
    }

    @Test
    public void testRemoveStub() {
        LocalDate stubDate = LocalDate.of(2025, 1, 1);
        SystemDate.setStub(stubDate);
        Assertions.assertEquals(stubDate, SystemDate.now());
        
        SystemDate.removeStub();
        
        LocalDate now = SystemDate.now();
        LocalDate realNow = LocalDate.now();
        Assertions.assertTrue(!now.isBefore(realNow) || now.equals(realNow));
    }
}
