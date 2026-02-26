package gr.aueb.gym.domain;

import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Entity
@Table(name = "gyms",
       uniqueConstraints = @UniqueConstraint(name = "unique_gym_name", columnNames = {"name"}))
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

    /// fetch = FetchType.LAZY to the non-owning side of the @OneToOne association will not affect the loading.
    @OneToOne(mappedBy = "gym",cascade = CascadeType.REMOVE, orphanRemoval = true)
    private Owner owner;


    @OneToMany(fetch = FetchType.LAZY, mappedBy = "gym", orphanRemoval = true)
    private Set<Trainer> trainers = new HashSet<>();

    public Gym() {
    }

    public Gym(Long id, String name, String location, Owner owner, Set<Trainer> trainers) {
        this.id = id;
        this.name = name;
        this.location = location;
        this.owner = owner;
        this.trainers = trainers;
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

    public void setGroupClasses(Set<GroupClass> groupClasses) {
        this.groupClasses = groupClasses;
    }

    public Owner getOwner() {
        return owner;
    }

    public void setOwner(Owner owner) {
        if (owner.getGym() != null && owner.getGym() != this) {
            throw new IllegalStateException("Owner can have only one gym");
        }

        this.owner = owner;
        owner.setGym(this);
    }

    public Set<Trainer> getTrainers() {
        return trainers;
    }

    public void setTrainers(Set<Trainer> trainers) {
        this.trainers = trainers;
    }


    public boolean addTrainer(Trainer trainer) {
        if (trainer == null ) {
            throw new IllegalArgumentException("Cannot add Null trainer to Gym");
        }

        if (this.trainers.contains(trainer)){
            throw new IllegalArgumentException("Cannot add same trainer twice");
        }
        this.trainers.add(trainer);
        trainer.setGym(this);
        return true;
    }


    @Override
    public final boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Gym that)) return false;
        return id != null && id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
