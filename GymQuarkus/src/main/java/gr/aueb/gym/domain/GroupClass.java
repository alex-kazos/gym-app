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

    @Enumerated(EnumType.STRING)
    @Column(name = "name")
    private ProgramType programType;

    @Enumerated(EnumType.STRING)
    @Column(name = "week_day")
    private DayOfWeek weekDay;

    @Column(name = "start_time")
    private java.time.LocalTime startTime;

    @Column(name = "capacity")
    private int capacity;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "trainer_id", referencedColumnName = "id", nullable = false)
    private Trainer trainer;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "room_id", nullable = false)
    private Room room;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "gym_id", nullable = false)
    private Gym gym;

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "groupClass", cascade = CascadeType.ALL)
    private Set<GroupSession> groupSessions = new HashSet<>();

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "groupClass", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<GroupClassSubscription> subscriptions = new HashSet<>();

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public ProgramType getProgramType() {
        return programType;
    }

    public void setProgramType(ProgramType programType) {
        this.programType = programType;
    }

    public DayOfWeek getWeekDay() {
        return weekDay;
    }

    public void setWeekDay(DayOfWeek weekDay) {
        this.weekDay = weekDay;
    }

    public java.time.LocalTime getStartTime() {
        return startTime;
    }

    public void setStartTime(java.time.LocalTime startTime) {
        this.startTime = startTime;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        if (capacity <= 0) {
            throw new RuntimeException("Group Class Capacity cannot be less than 0");
        }
        this.capacity = capacity;
    }

    public Trainer getTrainer() {
        return trainer;
    }

    public void setTrainer(Trainer trainer) {
        this.trainer = trainer;
    }

    public Room getRoom() {
        return room;
    }

    public void setRoom(Room room) {
        this.room = room;
    }

    public Gym getGym() {
        return gym;
    }

    public void setGym(Gym gym) {
        this.gym = gym;
    }

    public Set<GroupSession> getGroupSessions() {
        return groupSessions;
    }

    public void setGroupSessions(Set<GroupSession> groupSessions) {
        this.groupSessions = groupSessions;
    }

    public Set<GroupClassSubscription> getSubscriptions() {
        return subscriptions;
    }

    public void setSubscriptions(Set<GroupClassSubscription> subscriptions) {
        this.subscriptions = subscriptions;
    }

    public boolean addGroupSession(GroupSession groupSession) {
        if (groupSession == null) {
            return false;
        }
        this.groupSessions.add(groupSession);
        groupSession.setGroupClass(this);
        return true;
    }

    public boolean addSubscription(GroupClassSubscription groupClassSubscription) {
        if (groupClassSubscription == null) {
            return false;
        }
        groupClassSubscription.setGroupClass(this);
        this.subscriptions.add(groupClassSubscription);
        return true;
    }

    @Override
    public final boolean equals(Object o) {
        if (this == o)
            return true;
        if (!(o instanceof GroupClass that))
            return false;
        return id != null && id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
