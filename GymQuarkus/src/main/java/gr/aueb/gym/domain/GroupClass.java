package gr.aueb.gym.domain;

import jakarta.persistence.*;

import java.time.DayOfWeek;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Entity
@Table(name = "group_class")
public class GroupClass {

    @Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @Column(name = "name")
    private String name;

    @Column(name = "week_day")
    private DayOfWeek weekDay;

    @Column(name = "capacity")
    private int capacity;

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "groupClass")
    private Set<GroupClassSubscription> subscriptions = new HashSet<>();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public DayOfWeek getWeekDay() {
        return weekDay;
    }

    public void setWeekDay(DayOfWeek weekDay) {
        this.weekDay = weekDay;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public Set<GroupClassSubscription> getSubscriptions() {
        return subscriptions;
    }


}
