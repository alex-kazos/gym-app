package gr.aueb.gym.persistence;

import gr.aueb.gym.domain.RegisterRequest;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class RegisterRequestRepository implements PanacheRepository<RegisterRequest> {
}
