package gr.aueb.Ticketing_System_AUEB.domain;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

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
}
