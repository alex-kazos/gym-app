package gr.aueb.gym.domain;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.util.Objects;

@Entity
@DiscriminatorValue("PAY_PER_ATTENDANCE")
public class PayPerAttendanceSubscription extends GroupClassSubscription {

    @Column(name = "attendance_fee")
    private Double attendanceFee;

    @Column(name = "no_show_fee")
    private Double noShowFee;

    public PayPerAttendanceSubscription() {
        super();
    }

    public PayPerAttendanceSubscription(Long id, java.time.LocalDate startDate, java.time.LocalDate endDate, SubscriptionStatus status, Member member, GroupClass groupClass, Double attendanceFee, Double noShowFee) {
        super(id, startDate, endDate, status, member, groupClass);
        this.attendanceFee = attendanceFee;
        this.noShowFee = noShowFee;
    }

    public Double getAttendanceFee() {
        return attendanceFee;
    }

    public void setAttendanceFee(Double attendanceFee) {
        this.attendanceFee = attendanceFee;
    }

    public Double getNoShowFee() {
        return noShowFee;
    }

    public void setNoShowFee(Double noShowFee) {
        this.noShowFee = noShowFee;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof PayPerAttendanceSubscription that)) return false;
        return super.equals(o) && Objects.equals(getAttendanceFee(), that.getAttendanceFee()) && Objects.equals(getNoShowFee(), that.getNoShowFee());
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), getAttendanceFee(), getNoShowFee());
    }
}
