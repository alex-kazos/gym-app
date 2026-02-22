package gr.aueb.gym.domain;

import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Entity
@Table(name = "gyms")
public class Gym {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @Column(name = "name")
    private String name;

    @Column(name = "location")
    private String location;

    @OneToMany(mappedBy = "gym")
    private Set<GroupClass> groupClasses = new HashSet<>();

    public Gym() {
    }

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

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public Set<GroupClass> getGroupClasses() {
        return groupClasses;
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass())
            return false;
        Gym gym = (Gym) o;
        return Objects.equals(id, gym.id) && Objects.equals(name, gym.name) && Objects.equals(location, gym.location);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, name, location);
    }
}
