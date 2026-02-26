package gr.aueb.gym.domain;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class RegisterRequestTest {

    private Member anyMember() {
        Member member = new Member();
        member.setPersonalInfo(new PersonalInfo("John", "Doe", "john.doe@example.com"));
        return member;
    }


    @Test
    void noArgConstructor() {
        RegisterRequest request = new RegisterRequest();
        assertNull(request.getId());
        assertNull(request.getDateTime());
        assertNull(request.getDecision());
        assertNull(request.getMember());
    }


    @Test
    void transientNotSavedRequestsAreNotEqual() {
        RegisterRequest r1 = new RegisterRequest(LocalDateTime.now(), DecisionType.PENDING, anyMember());
        RegisterRequest r2 = new RegisterRequest(LocalDateTime.now(), DecisionType.PENDING, anyMember());
        assertNotEquals(r1, r2);
    }


    @Test
    void requestsWithSameIdAreEqual() {
        RegisterRequest r1 = new RegisterRequest();
        r1.setId(10L);
        RegisterRequest r2 = new RegisterRequest();
        r2.setId(10L);
        assertEquals(r1, r2);
    }

    @Test
    void requestsWithDifferentIdsAreNotEqual() {
        RegisterRequest r1 = new RegisterRequest();
        r1.setId(10L);
        RegisterRequest r2 = new RegisterRequest();
        r2.setId(20L);
        assertNotEquals(r1, r2);
    }

    @Test
    void notEqualToNullOrDifferentType() {
        RegisterRequest r1 = new RegisterRequest();
        r1.setId(1L);
        assertNotEquals(null, r1);
        assertNotEquals("a string", r1);
    }
}