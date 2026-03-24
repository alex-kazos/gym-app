package gr.aueb.gym.representation;

import gr.aueb.gym.domain.RegisterRequest;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;

@ApplicationScoped
public class RegisterRequestMapper {

    @Inject
    MemberMapper memberMapper;

    public RegisterRequestRepresentation toRepresentation(RegisterRequest request) {
        if (request == null) {
            return null;
        }

        RegisterRequestRepresentation representation = new RegisterRequestRepresentation();
        representation.id = request.getId();
        representation.dateTime = request.getDateTime();

        if (request.getDecision() != null) {
            representation.decision = request.getDecision().name();
        }

        representation.member = memberMapper.toRepresentation(request.getMember());

        return representation;
    }
}