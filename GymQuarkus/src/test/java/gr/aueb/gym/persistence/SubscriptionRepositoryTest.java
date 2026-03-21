package gr.aueb.gym.persistence;

import gr.aueb.gym.domain.Subscription;
import gr.aueb.gym.domain.SubscriptionStatus;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.junit.jupiter.api.Assertions.assertNotNull;

@QuarkusTest
public class SubscriptionRepositoryTest {

    @Inject
    SubscriptionRepository subscriptionRepository;

    @Inject
    MemberRepository memberRepository;

    @Test
    @Transactional
    void testPersistSubscription() {
        var member = memberRepository.findById(4L);
        assertNotNull(member);

        Subscription subscription = new Subscription();
        subscription.setMember(member);
        subscription.setStartDate(LocalDate.now());
        subscription.setEndDate(LocalDate.now().plusMonths(3));
        subscription.setMonthlyFee(new BigDecimal("50.00"));
        subscription.setStatus(SubscriptionStatus.ACTIVE);

        subscriptionRepository.persist(subscription);

        assertNotNull(subscription.getId());
    }
}
