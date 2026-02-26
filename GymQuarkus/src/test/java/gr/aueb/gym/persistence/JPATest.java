package gr.aueb.gym.persistence;

import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;

public abstract class JPATest {

    protected EntityManager em;
    protected Initializer initializer;

    @BeforeEach
    public void setup() {
        em = JPAUtil.getCurrentEntityManager();
        initializer = new Initializer();
        initializer.prepareData();
    }

    @AfterEach
    public void tearDown() {
        if (em != null && em.isOpen()) {
            em.close();
        }
    }
}
