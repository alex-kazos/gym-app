package gr.aueb.gym.representation;

import gr.aueb.gym.domain.Member;
import gr.aueb.gym.util.Fixture;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

@QuarkusTest
public class MemberMapperTest {

    @Inject
    MemberMapper memberMapper;

    @Test
    void testToModel() {
        MemberRepresentation representation = Fixture.getMemberRepresentation();

        Member entity = memberMapper.toModel(representation);

        assertEquals(representation.firstName, entity.getPersonalInfo().getFirstName());
        assertEquals(representation.lastName, entity.getPersonalInfo().getLastName());
        assertEquals(representation.email, entity.getPersonalInfo().getEmail());
    }

    @Test
    void testToRepresentation() {
        Member entity = Fixture.getMember();

        MemberRepresentation representation = memberMapper.toRepresentation(entity);

        assertEquals(entity.getPersonalInfo().getFirstName(), representation.firstName);
        assertEquals(entity.getPersonalInfo().getLastName(), representation.lastName);
        assertEquals(entity.getPersonalInfo().getEmail(), representation.email);
    }
}
