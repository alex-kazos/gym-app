package gr.aueb.gym.domain;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Entity
@DiscriminatorValue("PAY_PER_ATTENDANCE")
public class PayPerAttendanceSubscription extends GroupClassSubscription {

    @Column(name = "attendance_fee", precision = 10, scale = 2)
    private BigDecimal attendanceFee;

    @Column(name = "no_show_fee", precision = 10, scale = 2)
    private BigDecimal noShowFee;

    public PayPerAttendanceSubscription() {
    }

    public PayPerAttendanceSubscription(BigDecimal attendanceFee, BigDecimal noShowFee) {
        this.attendanceFee = attendanceFee;
        this.noShowFee = noShowFee;
    }

    public PayPerAttendanceSubscription(Long id, Subscription subscription, GroupClass groupClass,
            BigDecimal attendanceFee, BigDecimal noShowFee) {
        super(id, subscription, groupClass);
        this.attendanceFee = attendanceFee;
        this.noShowFee = noShowFee;
    }

    public BigDecimal getAttendanceFee() {
        return attendanceFee;
    }

    public void setAttendanceFee(BigDecimal attendanceFee) {
        this.attendanceFee = attendanceFee;
    }

    public BigDecimal getNoShowFee() {
        return noShowFee;
    }

    public void setNoShowFee(BigDecimal noShowFee) {
        this.noShowFee = noShowFee;
    }

    @Override
    public BigDecimal calculateFee(List<Booking> bookings, LocalDate billingMonth) {
        if (bookings == null || billingMonth == null)
            return BigDecimal.ZERO;

        BigDecimal total = BigDecimal.ZERO;
        for (Booking booking : bookings) {
            if (booking.getGroupSession() != null) {
                ProgramType subType = getGroupClass().getProgramType();
                ProgramType sessionType = booking.getGroupSession().getGroupClass().getProgramType();
                boolean matches = false;
                if (subType != null && sessionType != null) {
                    matches = subType.equals(sessionType);
                } else {
                    matches = booking.getGroupSession().getGroupClass().equals(getGroupClass());
                }

                if (matches) {
                    LocalDate sessionDate = booking.getGroupSession().getDate();
                    if (sessionDate.getMonth() == billingMonth.getMonth()
                            && sessionDate.getYear() == billingMonth.getYear()) {
                        AttendanceRecord record = booking.getAttendanceRecord();
                        if (record != null) {
                            if (record.getAttendanceStatus() == AttendanceStatus.ATTENDED) {
                                total = total.add(attendanceFee != null ? attendanceFee : BigDecimal.ZERO);
                            } else if (record.getAttendanceStatus() == AttendanceStatus.NO_SHOW) {
                                total = total.add(noShowFee != null ? noShowFee : BigDecimal.ZERO);
                            }
                        }
                    }
                }
            }
        }
        return total;
    }
}
