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

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "trainer_id")
    private Trainer trainer;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "gym_id")
    private Gym gym;

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "groupClass", cascade = CascadeType.ALL)
    private Set<GroupSession> sessions = new HashSet<>();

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

    public Trainer getTrainer() {
        return trainer;
    }

    public void setTrainer(Trainer trainer) {
        this.trainer = trainer;
    }

    public Gym getGym() {
        return gym;
    }

    public void setGym(Gym gym) {
        this.gym = gym;
    }

    public Set<GroupSession> getSessions() {
        return sessions;
    }

    public void setSessions(Set<GroupSession> sessions) {
        this.sessions = sessions;
    }

    public Set<GroupClassSubscription> getSubscriptions() {
        return subscriptions;
    }

    public void setSubscriptions(Set<GroupClassSubscription> subscriptions) {
        this.subscriptions = subscriptions;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass())
            return false;
        GroupClass that = (GroupClass) o;
        return capacity == that.capacity && Objects.equals(id, that.id) && Objects.equals(name, that.name)
                && weekDay == that.weekDay;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, weekDay, capacity);
    }
}
