package gr.aueb.gym.domain;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

@Entity
@DiscriminatorValue("GROUP_MONTHLY")
public class GroupMonthlySubscription extends GroupClassSubscription {

    @Column(name = "monthly_fee", precision = 10, scale = 2)
    private BigDecimal monthlyFee;

    public GroupMonthlySubscription() {
    }

    public GroupMonthlySubscription(BigDecimal monthlyFee) {
        this.monthlyFee = monthlyFee;
    }

    public GroupMonthlySubscription(Long id, Subscription subscription, GroupClass groupClass, BigDecimal monthlyFee) {
        super(id, subscription, groupClass);
        this.monthlyFee = monthlyFee;
    }

    public BigDecimal getMonthlyFee() {
        return monthlyFee;
    }

    public void setMonthlyFee(BigDecimal monthlyFee) {
        if (monthlyFee == null) {
            throw new IllegalArgumentException("Monthly fee must not be null");
        }
        if (monthlyFee.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Monthly fee must be non-negative");
        }
        this.monthlyFee = monthlyFee;
    }

    @Override
    public BigDecimal calculateFee(List<Booking> bookings, LocalDate billingMonth) {
        if (billingMonth == null || subscription == null) {
            return BigDecimal.ZERO;
        }

        LocalDate startOfMonth = billingMonth.withDayOfMonth(1);
        LocalDate endOfMonth = billingMonth.withDayOfMonth(billingMonth.lengthOfMonth());

        if (subscription.getStartDate().isAfter(endOfMonth) || subscription.getEndDate().isBefore(startOfMonth)) {
            return BigDecimal.ZERO;
        }

        return monthlyFee != null ? monthlyFee : BigDecimal.ZERO;
    }
}
