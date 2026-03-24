package gr.aueb.gym.representation;
import gr.aueb.gym.domain.Member;
import gr.aueb.gym.domain.PersonalInfo;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class MemberMapper {

    public Member toModel(MemberRepresentation representation) {
        if (representation == null) {
            return null;
        }

        Member member = new Member();
        member.setPersonalInfo(new PersonalInfo(
                representation.firstName,
                representation.lastName,
                representation.email
        ));

        return member;
    }

    public MemberRepresentation toRepresentation(Member member) {
        if (member == null) {
            return null;
        }

        MemberRepresentation representation = new MemberRepresentation();
        representation.id = member.getId();
        representation.firstName = member.getPersonalInfo().getFirstName();
        representation.lastName = member.getPersonalInfo().getLastName();
        representation.email = member.getPersonalInfo().getEmail();

        return representation;
    }
}