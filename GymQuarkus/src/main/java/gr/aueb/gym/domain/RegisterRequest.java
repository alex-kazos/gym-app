package gr.aueb.gym.domain;
import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name= "RegisterRequest")
public class RegisterRequest {
    @Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Integer id;

    @Column(name = "dateTime", nullable = false)
    private LocalDateTime dateTime;

    @Column(name = "Decision", nullable = false)
    private String decision;

    @OneToOne
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    public RegisterRequest() {
    }


    public RegisterRequest(LocalDateTime dateTime, String decision, Member member) {
        this.dateTime = dateTime;
        this.decision = decision;
        this.member = member;
    }
    public int getId() {
        return id;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }

    public void setDateTime(LocalDateTime dateTime) {
        this.dateTime = dateTime;
    }

    public String getDecision() {
        return decision;
    }

    public void setDecision(String decision) {
        this.decision = decision;
    }

    public Member getMember() {
        return member;
    }

    public void setMember(Member member) {
        this.member = member;
    }
}
