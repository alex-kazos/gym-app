package gr.aueb.gym.persistence;

import gr.aueb.gym.domain.GroupClass;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import jakarta.enterprise.context.ApplicationScoped;

@ApplicationScoped
public class GroupClassRepository implements PanacheRepository<GroupClass> {
}
