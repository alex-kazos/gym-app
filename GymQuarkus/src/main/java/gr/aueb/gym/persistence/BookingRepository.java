package gr.aueb.gym.persistence;

import gr.aueb.gym.domain.Booking;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

/**
 * Repository for {@link Booking} entities.
 * Provides standard CRUD operations via Panache.
 */
@ApplicationScoped
public class BookingRepository implements PanacheRepository<Booking> {
}
