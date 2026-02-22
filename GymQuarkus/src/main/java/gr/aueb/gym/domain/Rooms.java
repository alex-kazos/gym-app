package gr.aueb.gym.domain;
import jakarta.persistence.*;

import java.util.List;

@Entity
@Table(name= "RoomsCapacity")
public class Rooms {
    @Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Integer id;

    @Column(name = "RoomName", nullable = false)
    private String RoomName;

    @Column(name = "Capacity", nullable = false)
    private int Capacity;

    @OneToMany(mappedBy = "room", cascade = CascadeType.ALL)
    private List<GroupSession> groupSessions;
    public Rooms() {
    }

    public Rooms(String roomName, int capacity) {
        this.RoomName = roomName;
        this.Capacity = capacity;
    }


    public Integer getId() { return id; }
    public String getRoomName() { return RoomName; }
    public void setRoomName(String roomName) { this.RoomName = roomName; }
    public int getCapacity() { return Capacity; }
    public void setCapacity(int capacity) { this.Capacity = capacity; }
}
