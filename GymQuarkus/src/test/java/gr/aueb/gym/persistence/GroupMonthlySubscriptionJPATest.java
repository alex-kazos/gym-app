package gr.aueb.gym.persistence;

import gr.aueb.gym.domain.GroupMonthlySubscription;
import jakarta.persistence.EntityTransaction;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class GroupMonthlySubscriptionJPATest extends JPATest {

    @Test
    public void testGroupMonthlySubscriptionCRUD() {
        EntityTransaction tx = em.getTransaction();
        tx.begin();
        List<GroupMonthlySubscription> groupMonthlySubscriptions = em
                .createQuery("select g from GroupMonthlySubscription g", GroupMonthlySubscription.class)
                .getResultList();
        assertEquals(1, groupMonthlySubscriptions.size());
        GroupMonthlySubscription groupMonthlySubscription = groupMonthlySubscriptions.get(0);

        // Update
        BigDecimal newFee = new BigDecimal("25.00");
        groupMonthlySubscription.setMonthlyFee(newFee);
        em.merge(groupMonthlySubscription);
        tx.commit();

        tx.begin();
        GroupMonthlySubscription updatedGroupMonthlySubscription = em.find(GroupMonthlySubscription.class,
                groupMonthlySubscription.getId());
        assertEquals(newFee, updatedGroupMonthlySubscription.getMonthlyFee());
        tx.commit();
    }

    @Test
    public void testFetchGroupMonthlySubscriptionWithGroupClassAndSubscription() {
        List<GroupMonthlySubscription> results = em.createQuery(
                "select g from GroupMonthlySubscription g join fetch g.groupClass join fetch g.subscription",
                GroupMonthlySubscription.class).getResultList();
        assertEquals(1, results.size());
        GroupMonthlySubscription sub = results.get(0);

        assertNotNull(sub.getGroupClass());
        assertEquals(15, sub.getGroupClass().getCapacity());

        assertNotNull(sub.getSubscription());
        assertNotNull(sub.getSubscription().getStartDate());
    }
}
