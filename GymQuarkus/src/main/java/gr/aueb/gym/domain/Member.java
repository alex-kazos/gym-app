package gr.aueb.gym.domain;

import jakarta.persistence.*;

import java.util.Objects;

@Entity
@Table(name = "members")
public class Member {

    @Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Long id;

    @Embedded
    private PersonalInfo personalInfo;

    public Member() {
    }

    public Member(Long id, PersonalInfo personalInfo) {
        this.id = id;
        this.personalInfo = personalInfo;
    }

    public Member(PersonalInfo personalInfo) {
        this.personalInfo = personalInfo;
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

    @Override
    public boolean equals(Object o) {
        if (!(o instanceof Member member)) return false;
        return Objects.equals(getId(), member.getId()) && Objects.equals(getPersonalInfo(), member.getPersonalInfo());
    }

    @Override
    public int hashCode() {
        return Objects.hash(getId(), getPersonalInfo());
    }
}
