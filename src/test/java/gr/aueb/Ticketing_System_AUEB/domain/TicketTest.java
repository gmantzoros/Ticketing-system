package gr.aueb.Ticketing_System_AUEB.domain;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class TicketTest {

    private Ticket ticket;

    @BeforeEach
    void createTicket() {
        ticket = new Ticket(LocalDateTime.now(), null, "Sample ticket description", true, null);
    }

    @Test
    public void canSetAndGetFields() {
        // Test Get, Set Created Time
        LocalDateTime createdTime = LocalDateTime.now().minusDays(1);
        ticket.setCreatedTime(createdTime);
        Assertions.assertEquals(createdTime, ticket.getCreatedTime());

        // Test Get, Set Closed Time
        LocalDateTime closedTime = createdTime.plusDays(1);
        ticket.setClosedTime(closedTime);
        Assertions.assertEquals(closedTime, ticket.getClosedTime());

        // Test Get, Set Description
        ticket.setDescription("Updated Description");
        Assertions.assertEquals("Updated Description", ticket.getDescription());

        // Test Get, Set isOpen
        ticket.setOpen(false);
        Assertions.assertFalse(ticket.getOpen());

        // Test Get, Set Review Score
        ticket.setReviewScore(8);
        Assertions.assertEquals(8, ticket.getReviewScore());
    }

    @Test
    public void cannotSetInvalidReviewScore() {
        Assertions.assertThrows(IllegalArgumentException.class, () -> {
            ticket.setReviewScore(-1);
        });

        Assertions.assertThrows(IllegalArgumentException.class, () -> {
            ticket.setReviewScore(11); // Max score is 10
        });

        Assertions.assertDoesNotThrow(() -> {
            ticket.setReviewScore(5);
        });
    }

    @Test
    public void cannotSetNullDescription() {
        Assertions.assertThrows(IllegalArgumentException.class, () -> {
            ticket.setDescription(null);
        });
    }

    @Test
    public void cannotHaveNullCreatedTime() {
        Assertions.assertThrows(IllegalArgumentException.class, () -> {
            new Ticket(null, null, "Test Description", true, 5);
        });

        Assertions.assertThrows(IllegalArgumentException.class, () -> {
            ticket.setCreatedTime(null);
        });
    }

    @Test
    public void cannotSetClosedTimeBeforeCreatedTime() {
        LocalDateTime createdTime = LocalDateTime.now();
        LocalDateTime invalidClosedTime = createdTime.minusHours(1);

        ticket.setCreatedTime(createdTime); // Ensure createdTime is set first

        Assertions.assertThrows(IllegalArgumentException.class, () -> {
            ticket.setClosedTime(invalidClosedTime);
        });
    }
    @Test
    public void cannotSetClosedTimeIfCreatedTimeNull() {
    	
    	//Created time is null 
    	Ticket ticket1 = new Ticket();
    	
        LocalDateTime invalidClosedTime = LocalDateTime.now();

        Assertions.assertThrows(IllegalArgumentException.class, () -> {
            ticket1.setClosedTime(invalidClosedTime);
        });
    }
    
    @Test
    public void cannotSetClosedTimeIfAldreadySet() {
    	
    	LocalDateTime createdTime = LocalDateTime.now();
    	LocalDateTime validClosedTime = createdTime.plusDays(1);
    	LocalDateTime newInvalidClosedTime = validClosedTime.plusDays(1);
    	// Ensure createdTime is set
        ticket.setCreatedTime(createdTime);
        
        //Set Closed Time
        ticket.setClosedTime(validClosedTime);
        
        //Cannot set Closed time again
        Assertions.assertThrows(IllegalArgumentException.class, () -> {
            ticket.setClosedTime(newInvalidClosedTime);
        });
    }

    @Test
    public void canSetClosedTimeAfterCreatedTime(){
        LocalDateTime createdTime = LocalDateTime.now();
        LocalDateTime validClosedTime = createdTime.plusDays(1);

        ticket.setCreatedTime(createdTime); // Ensure createdTime is set first

        Assertions.assertDoesNotThrow(() -> ticket.setClosedTime(validClosedTime)); // Should not throw
    }

    @Test
    public void canAllowNullClosedTime() {
        Assertions.assertDoesNotThrow(() -> ticket.setClosedTime(null)); // Should not throw
        Assertions.assertNull(ticket.getClosedTime());
    }

    @Test
    public void canSetIsOpenFalseWithValidClosedTime() {
        LocalDateTime createdTime = LocalDateTime.now();
        LocalDateTime closedTime = createdTime.plusDays(1);

        ticket.setCreatedTime(createdTime);
        ticket.setClosedTime(closedTime); // Set valid closedTime
        Assertions.assertDoesNotThrow(() -> ticket.setOpen(false)); // Should not throw
        Assertions.assertFalse(ticket.getOpen());
    }

    @Test
    public void canSetIsOpenTrueWithNullClosedTime() {
        ticket.setClosedTime(null); // Ensure closedTime is null
        Assertions.assertDoesNotThrow(() -> ticket.setOpen(true)); // Should not throw
        Assertions.assertTrue(ticket.getOpen());
    }

    @Test
    public void canSetClosedTimeEqualToCreatedTime() {
        LocalDateTime createdTime = LocalDateTime.now();

        // Ensure createdTime is set
        ticket.setCreatedTime(createdTime);

        // Case : Closed time is equal to created time
        Assertions.assertDoesNotThrow(() -> ticket.setClosedTime(createdTime),
                "Closed time equal to created time should be allowed");
    }

    @Test
    public void cannotCloseTicketWithoutClosedTime(){
        Assertions.assertThrows(IllegalArgumentException.class, () -> ticket.setOpen(false)); //If ticket has null ClosedTime the ticket cant be closed
    }

    @Test
    public void testGetId() {
        Ticket ticket = new Ticket();
        Assertions.assertNull(ticket.getId(), "The ID should be null for a newly created Ticket");
    }

    @Test
    public void testSetAndGetCustomer() {
        Ticket ticket = new Ticket();
        Customer customer = new Customer(); // Create a Customer
        ticket.setCustomer(customer);
        assertEquals(customer, ticket.getCustomer(), "The Customer should be correctly set and retrieved");
    }

    @Test
    public void testSetAndGetEngineer() {
        Ticket ticket = new Ticket();
        Engineer engineer = new Engineer(); // Create an Engineer
        ticket.setEngineer(engineer);
        assertEquals(engineer, ticket.getEngineer(), "The Engineer should be correctly set and retrieved");
    }

    @Test
    public void testSetAndGetSoftwareSystem() {
        Ticket ticket = new Ticket();
        SoftwareSystem softwareSystem = new SoftwareSystem(); // Creating a Software System
        ticket.setSoftwareSystem(softwareSystem);
        assertEquals(softwareSystem, ticket.getSoftwareSystem(), "The SoftwareSystem should be correctly set and retrieved");
    }

    @Test
    public void testSetAndGetTasks() {
        Ticket ticket = new Ticket();
        Set<Task> tasks = new HashSet<>();
        Task task1 = new Task();
        Task task2 = new Task();
        tasks.add(task1);
        tasks.add(task2);

        ticket.setTasks(tasks);
        assertEquals(tasks, ticket.getTasks(), "The set of Tasks should be correctly set and retrieved");
    }
}
