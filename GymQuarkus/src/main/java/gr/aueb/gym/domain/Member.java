package gr.aueb.gym.domain;

import jakarta.annotation.Nonnull;
import jakarta.persistence.*;

@Entity
@Table(name = "members")
public class Member {

    @Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Integer id;

    @Embedded
    @Nonnull
    private PersonalInfo personalInfo;

    // Σχέσεις με RegisterRequest
    @OneToOne(mappedBy = "member", cascade = CascadeType.REMOVE, orphanRemoval = true)
    private RegisterRequest registerRequest;

    public Member() {
    }

    public Member(Integer id, @Nonnull PersonalInfo personalInfo, RegisterRequest registerRequest) {
        this.id = id;
        this.personalInfo = personalInfo;
        this.registerRequest = registerRequest;
    }

    // Getters και setters
    public Integer getId() {
        return id;
    }


    public RegisterRequest getRegisterRequest() {
        return registerRequest;
    }

    public void setRegisterRequest(RegisterRequest registerRequest) {
        this.registerRequest = registerRequest;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    @Nonnull
    public PersonalInfo getPersonalInfo() {
        return personalInfo;
    }

    public void setPersonalInfo(@Nonnull PersonalInfo personalInfo) {
        this.personalInfo = personalInfo;
    }

    public final boolean equals(Object object) {
        if (!(object instanceof Member member)) return false;
        if (!super.equals(object)) return false;

        return id.equals(member.id) && personalInfo.equals(member.personalInfo);
    }

    public int hashCode() {
        int result = super.hashCode();
        result = 31 * result + id.hashCode();
        result = 31 * result + personalInfo.hashCode();
        return result;
    }
}