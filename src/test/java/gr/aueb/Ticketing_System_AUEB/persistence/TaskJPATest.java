package gr.aueb.Ticketing_System_AUEB.persistence;

import gr.aueb.Ticketing_System_AUEB.domain.Engineer;
import gr.aueb.Ticketing_System_AUEB.domain.Task;
import gr.aueb.Ticketing_System_AUEB.domain.Ticket;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Query;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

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
    public void canFindSpecificTask() {
        // Select a certain task by description
        Task task = em.createQuery("SELECT t FROM Task t WHERE t.description = :desc", Task.class)
                .setParameter("desc", "Diagnose system crash cause")
                .getSingleResult();

        // Test it exists
        Assertions.assertNotNull(task);
        Assertions.assertFalse(task.getCompleted());
        Assertions.assertEquals("Diagnose system crash cause", task.getDescription()); //Make sure it's the one we searched for
    }

    @Test
    public void canGetTasks (){
        Query query = em.createQuery("SELECT t FROM Task t", Engineer.class);
        List<Task> tasks = query.getResultList();
        assertEquals(6,tasks.size()); //There are 6 Tasks in db from Initializer class
    }

    @Test
    public void canUpdateTask(){ //can also mark task as completed (same functionality)
        //Select a certain task by description
        Task task = em.createQuery("SELECT t FROM Task t WHERE t.description = :desc", Task.class)
                .setParameter("desc", "Diagnose system crash cause")
                .getSingleResult();

        //Update the description and complete the task
        //Save changes to db
        EntityTransaction tx = em.getTransaction();
        tx.begin();
        task.setDescription("Diagnose system crash cause - Completed");
        task.setCompleted(true);
        tx.commit();

        // Clear persistence context to ensure cache isn't used and entity manager gets fresh data
        em.clear();

        //Test that changes went through
        Task updatedTask = em.find(Task.class, task.getId());
        Assertions.assertEquals("Diagnose system crash cause - Completed", updatedTask.getDescription()); //check that the description changed
        Assertions.assertTrue(updatedTask.getCompleted());
    }
    //Todo canDeleteTask
    //Todo RankTasks (previous)
}
