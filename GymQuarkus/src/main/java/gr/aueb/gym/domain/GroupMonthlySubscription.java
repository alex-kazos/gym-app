package gr.aueb.gym.domain;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.util.Objects;

@Entity
@DiscriminatorValue("GROUP_MONTHLY")
public class GroupMonthlySubscription extends GroupClassSubscription {

    @Column(name = "monthly_fee")
    private Double monthlyFee;

    public GroupMonthlySubscription() {
        super();
    }

    public GroupMonthlySubscription(Long id, java.time.LocalDate startDate, java.time.LocalDate endDate, SubscriptionStatus status, Member member, GroupClass groupClass, Double monthlyFee) {
        super(id, startDate, endDate, status, member, groupClass);
        this.monthlyFee = monthlyFee;
    }

    public Double getMonthlyFee() {
        return monthlyFee;
    }

    public void setMonthlyFee(Double monthlyFee) {
        this.monthlyFee = monthlyFee;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof GroupMonthlySubscription that)) return false;
        return super.equals(o) && Objects.equals(getMonthlyFee(), that.getMonthlyFee());
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), getMonthlyFee());
    }
}
