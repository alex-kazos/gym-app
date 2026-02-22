package gr.aueb.gym.domain;

import jakarta.persistence.*;
import java.util.List;

@Entity
@Table(name = "members")
public class Member {

    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Integer id;

    @Column(nullable = false)
    private String firstName;

    @Column(nullable = false)
    private String lastName;

    @Column(nullable = false)
    private String email;

    // Σχέσεις με RegisterRequest
    @OneToOne(mappedBy = "member", cascade = CascadeType.ALL)
    private RegisterRequest registerRequest;

    public Member() {}

    public Member(String firstName, String lastName, String email) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.email = email;
    }

    // Getters και setters
    public Integer getId() { return id; }
    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }
    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public RegisterRequest getRegisterRequest() { return registerRequest; }
    public void setRegisterRequest(RegisterRequest registerRequest) { this.registerRequest = registerRequest; }
}