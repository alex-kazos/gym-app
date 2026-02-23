package gr.aueb.gym.domain;

import jakarta.persistence.*;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@Entity
@Table(name = "trainers",
       uniqueConstraints = @UniqueConstraint(name = "unique_trainer_email", columnNames = {"email"}))
public class Trainer {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @Embedded
    private PersonalInfo personalInfo;

    @Enumerated(EnumType.STRING)
    @Column(name = "trainer_type")
    private TrainerType trainerType;

    @OneToMany(fetch = FetchType.LAZY, mappedBy = "trainer")
    private Set<GroupClass> groupClasses = new HashSet<>();

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "gym_id", referencedColumnName = "id", nullable = false)
    private Gym gym;


    public Trainer() {
    }


    public Trainer(Long id, PersonalInfo personalInfo, Gym gym, Set<GroupClass> groupClasses) {
        this.id = id;
        this.personalInfo = personalInfo;
        this.gym = gym;
        this.groupClasses = groupClasses;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public PersonalInfo getPersonalInfo() {
        return personalInfo;
    }

    public void setPersonalInfo(PersonalInfo personalInfo) {
        this.personalInfo = personalInfo;
    }

    public TrainerType getTrainerType() {
        return trainerType;
    }

    public void setTrainerType(TrainerType trainerType) {
        this.trainerType = trainerType;
    }

    public Set<GroupClass> getGroupClasses() {
        return groupClasses;
    }

    public void setGroupClasses(Set<GroupClass> groupClasses) {
        this.groupClasses = groupClasses;
    }

    public Gym getGym() {
        return gym;
    }

    public void setGym(Gym gym) {
        this.gym = gym;
    }

    public boolean addGroupClass(GroupClass groupClass) {
        if (groupClass == null) {
            return false;
        }
        this.groupClasses.add(groupClass);
        groupClass.setTrainer(this);
        return true;
    }


    @Override
    public final boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Trainer that)) return false;
        return id != null && id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
