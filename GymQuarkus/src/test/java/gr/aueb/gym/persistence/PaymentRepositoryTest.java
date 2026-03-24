package gr.aueb.gym.persistence;

import gr.aueb.gym.domain.Payment;
import gr.aueb.gym.domain.PaymentStatus;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@QuarkusTest
public class PaymentRepositoryTest {

    @Inject
    PaymentRepository paymentRepository;

    @Inject
    MemberRepository memberRepository;

    @Test
    @Transactional
    void testPersistPayment() {
        var member = memberRepository.findById(4L);
        assertNotNull(member);

        Payment payment = new Payment();
        payment.setMember(member);
        payment.setMonth(LocalDate.now().withDayOfMonth(1));
        payment.setTotalAmount(new BigDecimal("75.00"));
        payment.setPaymentStatus(PaymentStatus.PAID);

        paymentRepository.persist(payment);

        assertNotNull(payment.getId());
    }
}
