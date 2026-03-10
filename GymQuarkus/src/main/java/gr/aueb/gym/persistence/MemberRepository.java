package gr.aueb.gym.persistence;

import gr.aueb.gym.domain.Member;
import io.quarkus.hibernate.orm.panache.PanacheQuery;
import io.quarkus.hibernate.orm.panache.PanacheRepository;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import io.quarkus.panache.common.Parameters;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.enterprise.context.RequestScoped;
import jakarta.persistence.EntityManager;
import jakarta.persistence.NoResultException;

import java.util.List;

import static io.quarkus.hibernate.orm.panache.Panache.getEntityManager;
import static io.quarkus.hibernate.orm.panache.PanacheEntityBase.find;
import static io.quarkus.hibernate.orm.panache.PanacheEntityBase.listAll;

@RequestScoped
public class MemberRepository implements PanacheRepositoryBase<Member, Long> {

    public List<Member> findWithDetails(Long id) {
        return find("select book from Member member where  member.id  = " ,
                Parameters.with("id", id + "%").map())
                .list();
    }

    public Member findById(Long id) {
        return getEntityManager().find(Member.class, id);
    }
}
