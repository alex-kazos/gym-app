package gr.aueb.gym.domain;

import jakarta.persistence.*;

import java.util.Objects;

@Entity
@Table(name = "group_class_subscriptions")
@DiscriminatorValue("GROUP_CLASS")
public abstract class GroupClassSubscription extends Subscription {

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "group_class_id", referencedColumnName = "id", nullable = false)
    private GroupClass groupClass;

    public GroupClassSubscription() {
        super();
    }

    public GroupClassSubscription(Long id, java.time.LocalDate startDate, java.time.LocalDate endDate, SubscriptionStatus status, Member member, GroupClass groupClass) {
        super(id, startDate, endDate, status, member);
        this.groupClass = groupClass;
    }

    public GroupClass getGroupClass() {
        return groupClass;
    }

    public void setGroupClass(GroupClass groupClass) {
        this.groupClass = groupClass;
    }

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof GroupClassSubscription that)) return false;
        return super.equals(o) && Objects.equals(getGroupClass(), that.getGroupClass());
    }

    @Override
    public int hashCode() {
        return Objects.hash(super.hashCode(), getGroupClass());
    }
}
