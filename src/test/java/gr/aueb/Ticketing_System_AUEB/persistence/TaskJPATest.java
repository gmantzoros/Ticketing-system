package gr.aueb.Ticketing_System_AUEB.persistence;

import gr.aueb.Ticketing_System_AUEB.domain.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Query;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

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

    @Test
    public void canCreateTask() {
        // Create and persist necessary related entities (Ticket)
        Customer customer = new Customer("Alice", "Smith", "alice@mail.com", "AliceUser", "SecurePassword123");
        SoftwareSystem system = new SoftwareSystem("Ubuntu 22.04");

        // Create a Ticket to associate with the Task
        Ticket ticket = new Ticket(LocalDateTime.now(), null, "System update fails", true, null);
        ticket.setCustomer(customer);
        ticket.setSoftwareSystem(system);

        // Persist the related entities
        EntityTransaction tx = em.getTransaction();
        tx.begin();
        em.persist(customer);
        em.persist(system);
        em.persist(ticket);
        tx.commit();

        // Create and persist the Task
        Task task = new Task("Investigate update logs", false); // Create a new Task
        task.setTicket(ticket); // Associate the Task with the Ticket

        tx.begin();
        em.persist(task);
        tx.commit();

        // Verify the Task was correctly saved to the database
        Task task_db = em.createQuery("SELECT t FROM Task t WHERE t.description = :desc", Task.class)
                .setParameter("desc", "Investigate update logs")
                .getSingleResult();

        // Assertions to validate the Task
        Assertions.assertNotNull(task_db); // Task exists
        Assertions.assertEquals("Investigate update logs", task_db.getDescription()); // Correct description
        Assertions.assertFalse(task_db.getCompleted()); // Correct completion status
        Assertions.assertNotNull(task_db.getTicket()); // Task is associated with a Ticket
        Assertions.assertEquals("System update fails", task_db.getTicket().getDescription()); // Verify associated Ticket
    }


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

    @Test
    public void canDeleteTask() {
        // Create a Task and persist it
        Task task = new Task("Task to be deleted", false); // Task with description
        em.getTransaction().begin();
        em.persist(task); // Persist the task
        em.getTransaction().commit();

        // Verify the task exists in the database
        Task task_db = em.createQuery("SELECT t FROM Task t WHERE t.description = :desc", Task.class)
                .setParameter("desc", "Task to be deleted")
                .getSingleResult();
        Assertions.assertNotNull(task_db); // Ensure the task was persisted
        Assertions.assertEquals("Task to be deleted", task_db.getDescription()); // Verify the description matches

        // Delete the Task
        em.getTransaction().begin();
        em.remove(task_db); // Remove the task from the database
        em.getTransaction().commit();

        // Verify the task was deleted
        List<Task> remainingTasks = em.createQuery("SELECT t FROM Task t WHERE t.description = :desc", Task.class)
                .setParameter("desc", "Task to be deleted")
                .getResultList();
        Assertions.assertTrue(remainingTasks.isEmpty()); // Confirm the task no longer exists
    }

    @Test
    public void canAddPreviousTasksToMainTask() {
        // Create and persist individual tasks that will serve as previous tasks
        Task previousTask1 = new Task("First Previous Task", true);
        Task previousTask2 = new Task("Second Previous Task", false);

        em.getTransaction().begin();
        em.persist(previousTask1);
        em.persist(previousTask2);
        em.getTransaction().commit();

        // Create a main task and associate it with the previous tasks
        Task mainTask = new Task("Main Task", false);
        mainTask.getPreviousTasks().add(previousTask1);
        mainTask.getPreviousTasks().add(previousTask2);

        em.getTransaction().begin();
        em.persist(mainTask);
        em.getTransaction().commit();

        // Fetch the main task and verify its relationships
        Task fetchedMainTask = em.createQuery(
                        "SELECT t FROM Task t JOIN FETCH t.previousTasks WHERE t.description = :desc", Task.class)
                .setParameter("desc", "Main Task")
                .getSingleResult();

        Assertions.assertEquals("Main Task", fetchedMainTask.getDescription()); //Description should be the same
        Assertions.assertEquals(2, fetchedMainTask.getPreviousTasks().size()); //Previous tasks should be 2

        // Check that the previous tasks are correctly associated
        Set<String> previousTaskDescriptions = fetchedMainTask.getPreviousTasks()
                .stream()
                .map(Task::getDescription)
                .collect(Collectors.toSet());
        Assertions.assertTrue(previousTaskDescriptions.contains("First Previous Task"));
        Assertions.assertTrue(previousTaskDescriptions.contains("Second Previous Task"));
    }

}
