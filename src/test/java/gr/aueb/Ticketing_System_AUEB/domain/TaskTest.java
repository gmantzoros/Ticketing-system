package gr.aueb.Ticketing_System_AUEB.domain;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.fail;

public class TaskTest {

    private Task task;

    @BeforeEach
    void createTask(){
        task = new Task("Sample Description", false);
    }

    @Test
    public void canSetAndGetFields() {
        // Test Get, Set Description
        task.setDescription("Updated Description");
        Assertions.assertEquals("Updated Description", task.getDescription());

        // Test Get, Set isCompleted
        task.setCompleted(true);
        Assertions.assertTrue(task.getCompleted());

        task.setCompleted(false);
        Assertions.assertFalse(task.getCompleted());
    }

    @Test
    public void cannotSetNullDescription() {
        Assertions.assertThrows(IllegalArgumentException.class, () -> {
            task.setDescription(null);
        });
    }

    @Test
    public void testGetId() {
        Task task = new Task();
        // Assuming the ID is auto-generated and not directly set, this test can verify its default behavior
        Assertions.assertNull(task.getId());
    }

    @Test
    public void testSetAndGetTicket() {
        Task task = new Task();
        Ticket ticket = new Ticket();
        task.setTicket(ticket); //Assing the ticket that the task is associated to
        Assertions.assertEquals(ticket, task.getTicket(), "The Ticket should be correctly set and retrieved");
    }

    @Test
    public void testSetAndGetPreviousTasks() {
        Task task = new Task();
        Set<Task> previousTasks = new HashSet<>();
        Task prevTask1 = new Task();
        Task prevTask2 = new Task();
        previousTasks.add(prevTask1); //Assign previous tasks
        previousTasks.add(prevTask2);

        task.setPreviousTasks(previousTasks);
        Assertions.assertEquals(previousTasks, task.getPreviousTasks(), "The previous tasks should be correctly set and retrieved");
    }

    @Test
    public void testEqualsAndHashCode() {
        Task task1 = new Task();
        Task task2 = new Task();

        // Use reflection to set the IDs for testing
        try {
            Field idField = Task.class.getDeclaredField("id");
            idField.setAccessible(true);

            //Create fake ids for the sake of the test
            Integer id = 123;
            idField.set(task1, id);
            idField.set(task2, id);

            // Testing equals
            Assertions.assertEquals(task1, task2, "Tasks with the same ID should be equal");
            Assertions.assertEquals(task2, task1, "Equals should be symmetric");

            // Testing hashCode
            Assertions.assertEquals(task1.hashCode(), task2.hashCode(), "Tasks with the same ID should have the same hashCode");

            //Testing not equals
            id = 456;
            idField.set(task2, id);

            Assertions.assertNotEquals(task1, task2, "Tasks with different IDs should not be equals");

        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Failed to set ID using reflection: " + e.getMessage());
        }
    }

    @Test
    public void testEqualsWithNull() {
        Task task = new Task();
        Assertions.assertNotEquals(null, task, "Task should not be equal to null");
    }

    @Test
    public void testEqualsWithAnotherObject(){
        Task task = new Task();
        Ticket ticket = new Ticket();

        Assertions.assertNotEquals(task, ticket, "Task should not equal Ticket");
    }
}
