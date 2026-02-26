package gr.aueb.gym.persistence;

import gr.aueb.gym.domain.RegisterRequest;
import gr.aueb.gym.domain.DecisionType;
import jakarta.persistence.EntityTransaction;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class RegisterRequestJPATest extends JPATest {

    @Test
    public void testRegisterRequestCRUD() {
        EntityTransaction tx = em.getTransaction();
        tx.begin();
        List<RegisterRequest> registerRequests = em
                .createQuery("select r from RegisterRequest r", RegisterRequest.class).getResultList();
        assertEquals(1, registerRequests.size());
        RegisterRequest registerRequest = registerRequests.get(0);

        // Update
        registerRequest.setDecision(DecisionType.REJECTED);
        em.merge(registerRequest);
        tx.commit();

        tx.begin();
        RegisterRequest updatedRegisterRequest = em.find(RegisterRequest.class, registerRequest.getId());
        assertEquals(DecisionType.REJECTED, updatedRegisterRequest.getDecision());
        tx.commit();
    }

    @Test
    public void testFetchRegisterRequestWithMember() {
        List<RegisterRequest> results = em
                .createQuery("select r from RegisterRequest r join fetch r.member", RegisterRequest.class)
                .getResultList();
        assertEquals(1, results.size());
        RegisterRequest request = results.get(0);

        assertNotNull(request.getMember());
        assertEquals("Alice", request.getMember().getPersonalInfo().getFirstName());
    }
}
