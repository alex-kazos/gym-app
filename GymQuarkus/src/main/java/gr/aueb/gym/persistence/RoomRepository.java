package gr.aueb.gym.persistence;

import gr.aueb.gym.domain.Room;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

/**
 * Repository for {@link Room} entities.
 * Used for session room assignment and capacity verification.
 */
@ApplicationScoped
public class RoomRepository implements PanacheRepository<Room> {
}
