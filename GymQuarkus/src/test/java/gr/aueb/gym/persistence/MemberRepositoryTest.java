package gr.aueb.gym.persistence;

import gr.aueb.gym.domain.Member;
import gr.aueb.gym.util.Fixture;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@QuarkusTest
public class MemberRepositoryTest {

    @Inject
    MemberRepository memberRepository;

    @Test
    @Transactional
    void testPersistMember() {
        Member member = Fixture.getMember();
        member.setId(null);
        
        memberRepository.persist(member);

        assertNotNull(member.getId());
    }
}
