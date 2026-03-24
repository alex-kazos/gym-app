package gr.aueb.gym.representation;

import io.quarkus.runtime.annotations.RegisterForReflection;
import java.time.LocalDateTime;

@RegisterForReflection
public class RegisterRequestRepresentation {
    public Long id;
    public LocalDateTime dateTime;
    public String decision;
    public MemberRepresentation member;
}