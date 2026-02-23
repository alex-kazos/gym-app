package gr.aueb.gym.domain;

import jakarta.persistence.*;

import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "rooms",
       uniqueConstraints = @UniqueConstraint(name = "unique_room_name", columnNames = {"roomName"}))
public class Room {
    @Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @Column(name = "roomName", nullable = false, length = 50)
    private String roomName;

    @Column(name = "capacity")
    private int capacity;

    @OneToMany(mappedBy = "room", cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    private List<GroupSession> groupSessions;

    public Room() {
    }

    public Room(Long id, String roomName, int capacity, List<GroupSession> groupSessions) {
        this.id = id;
        this.roomName = roomName;
        this.capacity = capacity;
        this.groupSessions = groupSessions;
    }


    public void setId(Long id) {
        this.id = id;
    }

    public Long getId() {
        return id;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        this.capacity = capacity;
    }

    public String getRoomName() {
        return roomName;
    }

    public void setRoomName(String roomName) {
        this.roomName = roomName;
    }


    public List<GroupSession> getGroupSessions() {
        return groupSessions;
    }

    public boolean addGroupSession(GroupSession groupSession) {
        if (groupSession == null) {
            return false;
        }

        this.groupSessions.add(groupSession);
        groupSession.setRoom(this);
        return true;
    }

    @Override
    public final boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Room that)) return false;
        return id != null && id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
