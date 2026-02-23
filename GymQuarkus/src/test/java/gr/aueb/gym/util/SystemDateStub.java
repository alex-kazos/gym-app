package gr.aueb.gym.util;
import java.time.LocalDate;
import java.time.LocalDateTime;



public class SystemDateStub {

    public static void setStub(LocalDate stub) {
        SystemDate.setStub(stub);
    }
    
    public static void reset() {
        SystemDate.removeStub();
    }
    
}