package gr.aueb.gym.persistence;

import gr.aueb.gym.domain.Subscription;
import gr.aueb.gym.domain.SubscriptionStatus;
import jakarta.persistence.EntityTransaction;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

public class SubscriptionJPATest extends JPATest {

    @Test
    public void testSubscriptionCRUD() {
        EntityTransaction tx = em.getTransaction();
        tx.begin();
        List<Subscription> subscriptions = em.createQuery("select s from Subscription s", Subscription.class)
                .getResultList();
        assertEquals(1, subscriptions.size());
        Subscription subscription = subscriptions.get(0);

        // Update
        subscription.setStatus(SubscriptionStatus.CANCELLED);
        em.merge(subscription);
        tx.commit();

        tx.begin();
        Subscription updatedSubscription = em.find(Subscription.class, subscription.getId());
        assertEquals(SubscriptionStatus.CANCELLED, updatedSubscription.getStatus());
        tx.commit();
    }

    @Test
    public void testFetchSubscriptionWithMember() {
        List<Subscription> results = em
                .createQuery("select s from Subscription s join fetch s.member", Subscription.class).getResultList();
        assertEquals(1, results.size());
        Subscription subscription = results.get(0);

        assertNotNull(subscription.getMember());
        assertEquals("Alice", subscription.getMember().getPersonalInfo().getFirstName());
    }
}
