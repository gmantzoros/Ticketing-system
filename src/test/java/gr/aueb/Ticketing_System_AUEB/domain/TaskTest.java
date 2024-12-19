package gr.aueb.Ticketing_System_AUEB.domain;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class TaskTest {

    private Task task;

    private Task subtaskA;
    private Task subtaskB;
    private Task mainTask;

    @BeforeEach
    void createTask(){
        task = new Task("Sample Description", false);

        //Initialize  main and secondary tasks
        subtaskA = new Task("First prerequisite", false);
        subtaskB = new Task("Second prerequisite", false);
        mainTask = new Task("The main task", false);

        //populate mainTask with 2 prerequisites
        Set<Task> subtasks = new HashSet<>();
        subtasks.add(subtaskA);
        subtasks.add(subtaskB);
        mainTask.setPreviousTasks(subtasks);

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
        //Arrange
        Task task = new Task();

        //Act
        boolean res = task.equals(null);

        //Assert
        Assertions.assertFalse(res,"Task should not be equal to null");
    }

    @Test
    public void testEqualsWithAnotherObject(){
        Task task = new Task();
        Ticket ticket = new Ticket();

        Assertions.assertNotEquals(task, ticket, "Task should not equal Ticket");
    }

    @Test
    public void cannonBeEqualWithDifferentFields()
    {
        //Arrange

        //creating 2 random tickets
        Ticket t1 = new Ticket(LocalDateTime.now(), null, "System crash on startup", true, null);
        Ticket t2 = new Ticket(LocalDateTime.now(), LocalDateTime.now().plusDays(1), "No network", false, null);

        //creating tasks that differ in a single field
        task.setTicket(t1);

        Task task2 = new Task();
        task2.setTicket(t1);
        task2.setDescription("another description");

        Task task3 = new Task();
        task3.setTicket(t2);
        task3.setDescription("Sample Description");

        //Act
        boolean res1 = task.equals(task2);
        boolean res2 = task.equals(task3);

        //Assert
        assertFalse(res1);
        assertFalse(res2);
    }

    @Test
    void canAddPrerequisiteTask() {
        // Act
        task.addPrerequisiteTask(subtaskA);
        //Assert
        assertTrue(task.getPreviousTasks().contains(subtaskA));
    }

    @Test
    void cannotAddDuplicateTask() {
        // Act
        task.addPrerequisiteTask(subtaskA);
        //Assert
        assertTrue(task.getPreviousTasks().contains(subtaskA));
        assertEquals(1,task.getPreviousTasks().size() );
    }

    @Test
    void cannotAddNullPrerequisiteTask() {
        // Act-Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
                task.addPrerequisiteTask(null));
        assertEquals("Task cannot be null", exception.getMessage());
    }

    @Test
    void testRemovePrerequisiteTask() {
        // Arrange
        task.addPrerequisiteTask(subtaskA);
        task.addPrerequisiteTask(subtaskB);

        //Act
        task.removePrerequisiteTask(subtaskA); // Remove an existing task

        //Assert
        assertFalse(task.getPreviousTasks().contains(subtaskA));
        assertEquals(1, task.getPreviousTasks().size());
        task.removePrerequisiteTask(subtaskA); // Remove a non-existing task (should do nothing)
        assertEquals(1, task.getPreviousTasks().size());
    }

    @Test
    void removeWithNoPrerequisiteTasksPresentDoesNothing() {
        // Act
        task.removePrerequisiteTask(subtaskB);
        // Assert
        assertTrue(task.getPreviousTasks().isEmpty());
    }

    @Test
    void cannotRemoveNullPrerequisiteTask() {
        // Act-Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
                task.removePrerequisiteTask(null));
        assertEquals("Task cannot be null", exception.getMessage());
    }

    @Test
    public void cannotCompleteWithoutPrerequisites(){
        assertFalse(mainTask.canCompleteTask());
    }

    @Test
    public void canCompleteWithCompletedPrerequisites(){

        // 1/2 preqs completed
        subtaskA.setCompleted(true);
        assertFalse(mainTask.canCompleteTask());

        // 2/2 preqs completed
        subtaskB.setCompleted(true);
        assertTrue(mainTask.canCompleteTask());
    }
}
