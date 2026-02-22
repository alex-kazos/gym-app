package gr.aueb.gym.domain;

import jakarta.persistence.*;

import java.time.LocalDate;
import java.time.LocalTime;

@Entity
@Table(name = "group_sessions")
public class GroupSession {

    @Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @Column(nullable = false)
    private LocalDate date;

    @Column(nullable = false)
    private LocalTime time;

    @ManyToOne(optional = false)
    @JoinColumn(name = "room_id", nullable = false, referencedColumnName = "id")
    private Room room;

    // Default constructor για JPA
    public GroupSession() {
    }

    public GroupSession(LocalDate date, LocalTime time, Room room) {
        this.date = date;
        this.time = time;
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
        this.room = room;
    }

    public final boolean equals(Object object) {
        if (!(object instanceof GroupSession)) return false;
        if (!super.equals(object)) return false;

        GroupSession that = (GroupSession) object;
        return id.equals(that.id) && date.equals(that.date) && time.equals(that.time);
    }

    public int hashCode() {
        int result = super.hashCode();
        result = 31 * result + id.hashCode();
        result = 31 * result + date.hashCode();
        result = 31 * result + time.hashCode();
        return result;
    }
}