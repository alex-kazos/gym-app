package gr.aueb.gym.persistence;

import gr.aueb.gym.domain.Payment;
import gr.aueb.gym.domain.PaymentStatus;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

import java.time.LocalDate;
import java.util.List;

@ApplicationScoped
public class PaymentRepository implements PanacheRepository<Payment> {

    public List<Payment> findPaidPaymentsWithDetails(LocalDate month) {
        return find("""
        SELECT DISTINCT p FROM Payment p
        JOIN FETCH p.member m
        JOIN FETCH m.subscriptions s
        JOIN FETCH s.groupSubscriptions
        LEFT JOIN FETCH m.bookings
        WHERE p.paymentStatus = ?1 AND p.month = ?2
    """, PaymentStatus.PAID, month).list();
    }
}
