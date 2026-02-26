package gr.aueb.gym.persistence;

import gr.aueb.gym.domain.PayPerAttendanceSubscription;
import jakarta.persistence.EntityTransaction;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class PayPerAttendanceSubscriptionJPATest extends JPATest {

    @Test
    public void testPayPerAttendanceSubscriptionCRUD() {
        EntityTransaction tx = em.getTransaction();
        tx.begin();
        List<PayPerAttendanceSubscription> payPerAttendanceSubscriptions = em
                .createQuery("select p from PayPerAttendanceSubscription p", PayPerAttendanceSubscription.class)
                .getResultList();
        assertEquals(1, payPerAttendanceSubscriptions.size());
        PayPerAttendanceSubscription payPerAttendanceSubscription = payPerAttendanceSubscriptions.get(0);

        // Update
        BigDecimal newFee = new BigDecimal("15.00");
        payPerAttendanceSubscription.setAttendanceFee(newFee);
        em.merge(payPerAttendanceSubscription);
        tx.commit();

        tx.begin();
        PayPerAttendanceSubscription updatedPayPerAttendanceSubscription = em.find(PayPerAttendanceSubscription.class,
                payPerAttendanceSubscription.getId());
        assertEquals(newFee, updatedPayPerAttendanceSubscription.getAttendanceFee());
        tx.commit();
    }

    @Test
    public void testFetchPayPerAttendanceSubscriptionWithGroupClassAndSubscription() {
        List<PayPerAttendanceSubscription> results = em.createQuery(
                "select p from PayPerAttendanceSubscription p join fetch p.groupClass join fetch p.subscription",
                PayPerAttendanceSubscription.class).getResultList();
        assertEquals(1, results.size());
        PayPerAttendanceSubscription sub = results.get(0);

        assertNotNull(sub.getGroupClass());
        assertNotNull(sub.getSubscription());
    }
}
