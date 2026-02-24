package gr.aueb.gym.domain;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "group_sessions")
public class GroupSession {

    @Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @Column(name = "date", nullable = false)
    private LocalDate date;

    @Column(name = "local_time", nullable = false)
    private LocalTime time;


    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "group_class_id", referencedColumnName = "id", nullable = false)
    private GroupClass groupClass;


    @ManyToOne(optional = false)
    @JoinColumn(name = "room_id", nullable = false, referencedColumnName = "id")
    private Room room;


    @OneToMany(fetch = FetchType.LAZY, mappedBy = "groupSession")
    private Set<Booking> bookings = new HashSet<>();


    // Default constructor για JPA
    public GroupSession() {
    }

    public GroupSession(Long id, LocalDate date, LocalTime time, GroupClass groupClass, Room room) {
        this.id = id;
        this.date = date;
        this.time = time;
        this.groupClass = groupClass;
        this.room = room;
    }

    // Getters και Setters
    public Long getId() {
        return id;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public LocalTime getTime() {
        return time;
    }

    public void setTime(LocalTime time) {
        this.time = time;
    }

    public Room getRoom() {
        return room;
    }

    public void setRoom(Room room) {
        if (room == null){
            throw new IllegalArgumentException("Cannot set null Room to Group session");
        }
        this.room = room;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public GroupClass getGroupClass() {
        return groupClass;
    }

    public void setGroupClass(GroupClass groupClass) {
        this.groupClass = groupClass;
    }

    public Set<Booking> getBookings() {
        return bookings;
    }



    public boolean isFull() {
        if (groupClass == null) {
            return false;
        }
        
        int effectiveCapacity = groupClass.getCapacity();
        if (room != null && room.getCapacity() > 0) {
            effectiveCapacity = Math.min(effectiveCapacity, room.getCapacity());
        }
        
        return bookings.size() >= effectiveCapacity;
    }


    public boolean canBook(Member member) {
        if (member == null || isFull()) {
            return false;
        }

        if (member.getRegisterRequest() == null || member.getRegisterRequest().getDecision() != DecisionType.ACCEPTED) {
            return false;
        }

        if (!member.hasActiveBaseSubscription(this.date)) {
            return false;
        }

        boolean hasClassSub = member.getSubscriptions().stream()
                .filter(s -> s.isActive(this.date))
                .flatMap(s -> s.getGroupSubscriptions().stream())
                .anyMatch(gs -> gs.getGroupClass().equals(this.groupClass));

        if (!hasClassSub) {
            return false;
        }

        return bookings.stream().noneMatch(b -> b.getMember().equals(member));
    }

    public boolean addBooking(Member member, Booking booking) {
        if (booking == null || member == null) {
            return false;
        }

        if (!canBook(member)) {
            return false;
        }

        bookings.add(booking);
        booking.setGroupSession(this);
        booking.setMember(member);

        return true;
        }

    public boolean removeBooking(Booking booking) {
        if (booking != null && this.bookings.contains(booking)) {
            this.bookings.remove(booking);
            booking.setGroupSession(null); // Ενημερώνει και την άλλη πλευρά (both sides)
            return true;
        }
        return false;
    }


    @Override
    public final boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof GroupSession that)) return false;
        return id != null && id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}