package gr.aueb.gym.domain;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalTime;
import gr.aueb.gym.domain.Rooms;
@Entity
@Table(name = "group_sessions")
public class GroupSession {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @Column(nullable = false)
    private LocalDate date;

    @Column(nullable = false)
    private LocalTime time;

    @ManyToOne
    @JoinColumn(name = "room_id", nullable = false)
    private Rooms room;

    // Default constructor για JPA
    public GroupSession() {}

    public GroupSession(LocalDate date, LocalTime time, Rooms room) {
        this.date = date;
        this.time = time;
        this.room = room;
    }

    // Getters και Setters
    public Long getId() { return id; }
    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }
    public LocalTime getTime() { return time; }
    public void setTime(LocalTime time) { this.time = time; }
    public Rooms getRoom() { return room; }
    public void setRoom(Rooms room) { this.room = room; }
}