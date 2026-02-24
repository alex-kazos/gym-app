package gr.aueb.gym.domain;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Entity
@Table(name = "subscription")
public class Subscription {

    @Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    @Enumerated(EnumType.STRING)
    @Column(name = "status")
    private SubscriptionStatus status;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "member_id", referencedColumnName = "id", nullable = false)
    private Member member;

    @Column(name = "monthly_fee", precision = 10, scale = 2)
    private BigDecimal monthlyFee;

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "subscription", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<GroupClassSubscription> groupSubscriptions = new HashSet<>();

    public Subscription() {
    }

    public Subscription(Long id, LocalDate startDate, LocalDate endDate, SubscriptionStatus status,
            BigDecimal monthlyFee, Member member, Set<GroupClassSubscription> groupSubscriptions) {
        this.id = id;
        this.startDate = startDate;
        this.endDate = endDate;
        this.status = status;
        this.monthlyFee = monthlyFee;
        this.member = member;
        this.groupSubscriptions = groupSubscriptions;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        if (endDate != null && startDate != null && startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("Start date cannot be after end date");
        }
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        if (startDate != null && endDate != null && endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("End date cannot be before start date");
        }
        this.endDate = endDate;
    }

    public SubscriptionStatus getStatus() {
        return status;
    }

    public void setStatus(SubscriptionStatus status) {
        this.status = status;
    }

    public Member getMember() {
        return member;
    }

    public void setMember(Member member) {
        this.member = member;
    }

    public BigDecimal getMonthlyFee() {
        return monthlyFee;
    }

    public void setMonthlyFee(BigDecimal monthlyFee) {
        // Possibly change like the GroupMonthlySubscription setMonthlyFee method, to throw an exception if the fee is null or negative
        if (monthlyFee != null && monthlyFee.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Monthly fee cannot be negative");
        }
        this.monthlyFee = monthlyFee;
    }

    public Set<GroupClassSubscription> getGroupSubscriptions() {
        return groupSubscriptions;
    }

    public boolean isActive(LocalDate date) {
        if (status != SubscriptionStatus.ACTIVE || date == null) {
            return false;
        }
        return !date.isBefore(startDate) && !date.isAfter(endDate);
    }

    public boolean addGroupSubscriptions(GroupClassSubscription groupClassSubscription) {
        if (groupClassSubscription == null) {
            return false;
        }
        this.groupSubscriptions.add(groupClassSubscription);
        groupClassSubscription.setSubscription(this);
        return true;
    }

    @Override
    public final boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Subscription that)) {
            return false;
        }
        return id != null && id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
