package gr.aueb.gym.domain;

import jakarta.persistence.*;

import java.util.List;
import java.util.Objects;

@Entity
@Table(name = "rooms")
public class Room {
    @Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Integer id;

    @Column(name = "roomName", nullable = false, length = 50)
    private String roomName;

    @Column(name = "capacity", nullable = false)
    private int capacity;

    @OneToMany(mappedBy = "room", cascade = CascadeType.ALL)
    private List<GroupSession> groupSessions;

    public Room() {
    }

    public Room(String roomName, int capacity) {
        this.roomName = roomName;
        this.capacity = capacity;
    }

    public Integer getId() {
        return id;
    }

    public String getRoomName() {
        return roomName;
    }

    public void setRoomName(String roomName) {
        this.roomName = roomName;
    }

    public int getCapacity() {
        return capacity;
    }

    public void setCapacity(int capacity) {
        if (capacity <= 0) {
            throw new RuntimeException("Room Capacity cannot be less than 0");
        }
        this.capacity = capacity;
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
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass())
            return false;
        Room room = (Room) o;
        return capacity == room.capacity && Objects.equals(id, room.id) && Objects.equals(roomName, room.roomName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, roomName, capacity);
    }

}
