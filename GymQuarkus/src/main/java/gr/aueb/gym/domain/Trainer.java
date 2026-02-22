package gr.aueb.gym.domain;

import jakarta.persistence.*;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

@Entity
@Table(name = "trainers")
public class Trainer {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @Embedded
    private PersonalInfo personalInfo;

    @Enumerated(EnumType.STRING)
    @Column(name = "trainer_type")
    private TrainerType trainerType;

    @OneToMany(mappedBy = "trainer")
    private Set<GroupClass> groupClasses = new HashSet<>();

    public Trainer() {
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

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass())
            return false;
        Trainer trainer = (Trainer) o;
        return Objects.equals(id, trainer.id) && Objects.equals(personalInfo, trainer.personalInfo)
                && trainerType == trainer.trainerType;
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, personalInfo, trainerType);
    }
}
