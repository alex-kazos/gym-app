package gr.aueb.gym.persistence;

import gr.aueb.gym.domain.GroupSession;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

/**
 * Repository for {@link GroupSession} entities.
 * Supports session lookup and generation verification.
 */
@ApplicationScoped
public class GroupSessionRepository implements PanacheRepository<GroupSession> {
}
