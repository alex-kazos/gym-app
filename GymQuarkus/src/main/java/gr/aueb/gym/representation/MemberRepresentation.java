package gr.aueb.gym.representation;

import io.quarkus.runtime.annotations.RegisterForReflection;

@RegisterForReflection
public class MemberRepresentation {
    public Long id;
    public String firstName;
    public String lastName;
    public String email;
}
