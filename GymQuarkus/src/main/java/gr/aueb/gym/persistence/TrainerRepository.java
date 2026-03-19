package gr.aueb.gym.persistence;

import gr.aueb.gym.domain.Trainer;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class TrainerRepository implements PanacheRepository<Trainer> {
}
