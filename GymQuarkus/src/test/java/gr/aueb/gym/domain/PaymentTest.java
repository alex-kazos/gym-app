package gr.aueb.gym.domain;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

public class PaymentTest {

    private Payment payment;
    private Member member;

    @BeforeEach
    public void setUp() {
        payment = new Payment();
        member = new Member();
        member.setId(1L);
    }

    @Test
    public void testSetAndGetId() {
        payment.setId(100L);
        assertEquals(100L, payment.getId());
    }

    @Test
    public void testSetAndGetMonth() {
        LocalDate month = LocalDate.of(2024, 5, 1);
        payment.setMonth(month);
        assertEquals(month, payment.getMonth());
    }

    @Test
    public void testSetAndGetTotalAmount() {
        BigDecimal amount = new BigDecimal("50.00");
        payment.setTotalAmount(amount);
        assertEquals(amount, payment.getTotalAmount());
    }

    @Test
    public void testSetAndGetPaymentStatus() {
        payment.setPaymentStatus(PaymentStatus.PAID);
        assertEquals(PaymentStatus.PAID, payment.getPaymentStatus());
        
        payment.setPaymentStatus(PaymentStatus.PENDING);
        assertEquals(PaymentStatus.PENDING, payment.getPaymentStatus());
    }

    @Test
    public void testSetAndGetMember() {
        payment.setMember(member);
        assertEquals(member, payment.getMember());
    }

    @Test
    public void testEqualsAndHashCode() {
        Payment payment1 = new Payment();
        payment1.setId(1L);
        
        Payment payment2 = new Payment();
        payment2.setId(1L);
        
        Payment payment3 = new Payment();
        payment3.setId(2L);
        
        assertEquals(payment1, payment2);
        assertNotEquals(payment1, payment3);
        assertEquals(payment1.hashCode(), payment2.hashCode());
        
        Payment payment4 = new Payment();
        Payment payment5 = new Payment();
        assertNotEquals(payment4, payment5);
        assertNotEquals(payment1, "not a payment");
    }
}
