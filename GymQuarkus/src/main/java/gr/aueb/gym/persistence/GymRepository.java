package gr.aueb.gym.persistence;

import gr.aueb.gym.domain.Gym;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class GymRepository implements PanacheRepository<Gym> {
}
