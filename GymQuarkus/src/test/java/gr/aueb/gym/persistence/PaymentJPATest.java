package gr.aueb.gym.persistence;

import gr.aueb.gym.domain.Payment;
import gr.aueb.gym.domain.PaymentStatus;
import jakarta.persistence.EntityTransaction;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class PaymentJPATest extends JPATest {

    @Test
    public void testPaymentCRUD() {
        EntityTransaction tx = em.getTransaction();
        tx.begin();
        List<Payment> payments = em.createQuery("select p from Payment p", Payment.class).getResultList();
        assertEquals(1, payments.size());
        Payment payment = payments.get(0);

        // Update
        payment.setPaymentStatus(PaymentStatus.PENDING);
        em.merge(payment);
        tx.commit();

        tx.begin();
        Payment updatedPayment = em.find(Payment.class, payment.getId());
        assertEquals(PaymentStatus.PENDING, updatedPayment.getPaymentStatus());
        tx.commit();
    }

    @Test
    public void testDeletePayment() {
        EntityTransaction tx = em.getTransaction();
        tx.begin();
        List<Payment> payments = em.createQuery("select p from Payment p", Payment.class).getResultList();
        assertEquals(1, payments.size());
        Payment payment = payments.get(0);

        em.remove(payment);
        tx.commit();

        tx.begin();
        Payment deletedPayment = em.find(Payment.class, payment.getId());
        assertNull(deletedPayment);
        tx.commit();
    }
}
