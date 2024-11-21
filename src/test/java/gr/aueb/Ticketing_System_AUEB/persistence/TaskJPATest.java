package gr.aueb.Ticketing_System_AUEB.persistence;

import gr.aueb.Ticketing_System_AUEB.domain.Task;
import gr.aueb.Ticketing_System_AUEB.domain.Ticket;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class TaskJPATest {
    EntityManager em;

    @BeforeEach
    public void setup()
    {
        //Initializer seeds the dB
        Initializer initializer = new Initializer();
        initializer.prepareData();

        //set the entity manager to be available in the tests below
        em = JpaUtil.getCurrentEntityManager();
    }

    //Close entity manager after every test
    @AfterEach
    public void cleanup() {
        em.close();
    }

    //Todo create a canCreateTask Test

    @Test
    void canFindSpecificTask() {
        // Select a certain task by description
        Task task = em.createQuery("SELECT t FROM Task t WHERE t.description = :desc", Task.class)
                .setParameter("desc", "Diagnose system crash cause")
                .getSingleResult();

        // Test it exists
        Assertions.assertNotNull(task);
        Assertions.assertFalse(task.getCompleted());
        Assertions.assertEquals("Diagnose system crash cause", task.getDescription()); //Make sure it's the one we searched for
    }

    //Todo (more tests)
}
