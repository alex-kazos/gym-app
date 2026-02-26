package gr.aueb.gym.domain;

import jakarta.annotation.Nonnull;
import jakarta.persistence.*;

@Entity
@Table(name = "owners",
       uniqueConstraints = @UniqueConstraint(name = "unique_owner_email", columnNames = {"email"}))
public class Owner {

    @Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @Embedded
    private PersonalInfo personalInfo;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "gym_id", nullable = false, unique = true)
    private Gym gym;

    public Owner() {
    }

    public Owner(Long id, PersonalInfo personalInfo, Gym gym) {
        if (gym == null) {
            throw new IllegalArgumentException("Gym cannot be null");
        }
        this.id = id;
        this.personalInfo = personalInfo;
        this.gym = gym;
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

    public Gym getGym() {
        return gym;
    }

    public void setGym(Gym gym) {
        if (gym == null) {
            throw new IllegalArgumentException("Owner should have a gym");
        }
        this.gym = gym;
    }

    @Override
    public final boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Owner that)) return false;
        return id != null && id.equals(that.id);
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
