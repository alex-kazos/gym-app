package gr.aueb.gym.persistence;

import gr.aueb.gym.domain.Member;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Query;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class MemberJPATest extends JPATest {

    @Test
    public void testMemberCRUD() {
        EntityTransaction tx = em.getTransaction();
        tx.begin();
        List<Member> members = em.createQuery("select m from Member m", Member.class).getResultList();
        assertEquals(1, members.size());
        Member member = members.get(0);

        // Update
        member.getPersonalInfo().setFirstName("UpdatedMemberName");
        em.merge(member);
        tx.commit();

        tx.begin();
        Member updatedMember = em.find(Member.class, member.getId());
        assertEquals("UpdatedMemberName", updatedMember.getPersonalInfo().getFirstName());
        tx.commit();
    }

    @Test
    public void testFetchMemberWithSubscriptionsAndBookings() {
        Query query = em.createQuery("select distinct m from Member m " +
                "left join fetch m.subscriptions " +
                "left join fetch m.bookings " +
                "where m.personalInfo.email = :email");
        query.setParameter("email", "alice@gym.com");

        List<Member> members = query.getResultList();
        assertEquals(1, members.size());
        Member member = members.get(0);

        assertEquals("Alice", member.getPersonalInfo().getFirstName());
        assertEquals(1, member.getSubscriptions().size());
        assertEquals(1, member.getBookings().size());
    }
}
