package gr.aueb.Ticketing_System_AUEB.domain;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class TicketTest {

    private static final LocalDateTime DATETIME_1 = LocalDateTime.of(2024, 2, 2,12,45);

    //Dependencies
    private DiscussionMessage messageA;
    private DiscussionMessage messageB;
    private Task taskA;
    private Task taskB;

    //SUT
    private Ticket ticket;

    @BeforeEach
    void createTicket() {
        ticket = new Ticket(LocalDateTime.now(), null, "Sample ticket description", true, null);

        messageA = new DiscussionMessage("Message A",DATETIME_1);
        messageB = new DiscussionMessage("Message B",DATETIME_1);
        taskA = new Task("First task", false);
        taskB = new Task("Second task", false);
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
        assertTrue(ticket.getOpen());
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
        Assertions.assertEquals(tasks, ticket.getTasks(), "The set of Tasks should be correctly set and retrieved");
    }

    @Test
    public void testSetAndGetDiscussionMessages() {
        // Create DiscussionMessage instances
        DiscussionMessage message1 = new DiscussionMessage("Message 1 content", LocalDateTime.now());
        message1.setTicket(ticket); // Set the ticket for message1
        DiscussionMessage message2 = new DiscussionMessage("Message 2 content", LocalDateTime.now().minusDays(1));
        message2.setTicket(ticket); // Set the ticket for message1
        DiscussionMessage message3 = new DiscussionMessage("Message 3 content", LocalDateTime.now().minusDays(2));
        message3.setTicket(ticket); // Set the ticket for message1

        // Prepare a set of discussion messages
        Set<DiscussionMessage> messages = new HashSet<>();
        messages.add(message1);
        messages.add(message2);
        messages.add(message3);

        //Set the discussion messages
        ticket.setDiscussionMessages(messages);

        // Retrieve the discussion messages
        Set<DiscussionMessage> retrievedMessages = ticket.getDiscussionMessages();

        // Assertions
        Assertions.assertNotNull(retrievedMessages, "The discussion messages should not be null.");
        Assertions.assertEquals(3, retrievedMessages.size(), "The size of the discussion messages set should be 3.");
        assertTrue(retrievedMessages.contains(message1), "The set should contain message1.");
        assertTrue(retrievedMessages.contains(message2), "The set should contain message2.");
        assertTrue(retrievedMessages.contains(message3), "The set should contain message3.");
    }

    @Test
    public void testEqualsAndHashCode() {
        Ticket ticket1 = new Ticket();
        Ticket ticket2 = new Ticket();

        // Use reflection to set the IDs for testing
        try {
            Field idField = Ticket.class.getDeclaredField("id");
            idField.setAccessible(true);

            // Create fake IDs for the sake of the test
            Integer id = 123;
            idField.set(ticket1, id);
            idField.set(ticket2, id);

            // Testing equals
            assertEquals(ticket1, ticket2, "Tickets with the same ID should be equal");
            assertEquals(ticket2, ticket1, "Equals should be symmetric");

            // Testing hashCode
            assertEquals(ticket1.hashCode(), ticket2.hashCode(), "Tickets with the same ID should have the same hashCode");

            // Testing not equals
            id = 456;  // Changing ID of ticket2
            idField.set(ticket2, id);

            Assertions.assertNotEquals(ticket1, ticket2, "Tickets with different IDs should not be equal");

        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Failed to set ID using reflection: " + e.getMessage());
        }
    }

    @Test
    public void testEqualsWithNull() {
        //Arrange
        Ticket ticket = new Ticket();

        //Act
        boolean result = ticket.equals(null);

        //Assert
        Assertions.assertFalse(result);
    }

    @Test
    public void testEqualsWithAnotherObject() {
        Ticket ticket = new Ticket();
        String otherObject = "Some string object";
        Assertions.assertNotEquals(ticket, otherObject, "Ticket should not be equal to an object of a different class");
    }

    @Test
    public void testEqualsSameObject() {
        Ticket ticket = new Ticket();
        Assertions.assertEquals(ticket, ticket, "A Ticket should be equal to itself (reflexive property)");
    }

    @Test
    public void testEqualsDifferentClass() {
        Ticket ticket = new Ticket();
        DiscussionMessage dm = new DiscussionMessage();
        Assertions.assertNotEquals(ticket, dm, "A Ticket should not be equal to an object of a different class");
    }

    @Test
    public void ticketsWithDifferentFieldsCannotBeEqual()
    {
        //Arrange
        Customer c1 = new Customer("Bob","Brown","Bob@mail.com","BobTheUser","BobSecurePw");
        Customer c2 = new Customer("George","Ross","George@mail.com","GeorgeR","BetterPw");

        SoftwareSystem s1 = new SoftwareSystem("Ubuntu");
        SoftwareSystem s2 = new SoftwareSystem("Windows 7");

        Ticket t1 = new Ticket(LocalDateTime.now(), null, "Sample ticket description", true, null);
        t1.setCustomer(c1);
        t1.setSoftwareSystem(s1);
        Ticket t2 = new Ticket(LocalDateTime.now(), null, "Diff ticket description", true, null);
        Ticket t3 = new Ticket(LocalDateTime.now(), null, "Sample ticket description", true, null);
        t3.setCustomer(c2);
        t3.setSoftwareSystem(s1);
        Ticket t4 = new Ticket(LocalDateTime.now(), null, "Sample ticket description", true, null);
        t4.setCustomer(c1);
        t3.setSoftwareSystem(s2);

        //Act
        boolean res1 = t1.equals(t2);
        boolean res2 = t1.equals(t3);
        boolean res3 = t1.equals(t4);

        //Assert
        Assertions.assertFalse(res1);
        Assertions.assertFalse(res2);
        Assertions.assertFalse(res3);

    }

    @Test
    void canAddDiscussionMessage() {
        // Act
        ticket.addDiscussionMessage(messageA);
        // Assert
        assertTrue(ticket.getDiscussionMessages().contains(messageA));
        assertEquals(1, ticket.getDiscussionMessages().size());
    }

    @Test
    void cannotAddDuplicateDiscussionMessage() {
        // Act
        ticket.addDiscussionMessage(messageA);
        ticket.addDiscussionMessage(messageA); //Try to add the same message again
        // Assert
        assertEquals(1, ticket.getDiscussionMessages().size());
    }

    @Test
    void cannotAddNullDiscussionMessage() {
        // Act-Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
                ticket.addDiscussionMessage(null));
        assertEquals("Discussion message cannot be null", exception.getMessage());
    }

    @Test
    void canRemoveDiscussionMessage() {
        // Arrange
        ticket.addDiscussionMessage(messageA);
        ticket.addDiscussionMessage(messageB);

        // Act
        ticket.removeDiscussionMessage(messageA); // Remove an existing message

        // Assert
        assertFalse(ticket.getDiscussionMessages().contains(messageA));
        assertEquals(1, ticket.getDiscussionMessages().size());
    }

    @Test
    void removeWithNoDiscussionMessagesPresentDoesNothing() {
        // Act
        ticket.removeDiscussionMessage(messageB);
        // Assert
        assertTrue(ticket.getDiscussionMessages().isEmpty());
    }

    @Test
    void cannotRemoveNullDiscussionMessage() {
        // Act-Assert
        IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () ->
                ticket.removeDiscussionMessage(null));
        assertEquals("Discussion message cannot be null", exception.getMessage());
    }

    @Test
    void cannotCloseTicketWithZeroTasks() {
        // Act
        boolean result = ticket.canCloseTicket();
        // Assert
        assertFalse(result);
    }

    @Test
    void cannotCloseTicketWithIncompleteTasks() {
        // Arrange
        var ticketTasks = ticket.getTasks();
        ticketTasks.add(taskA);

        // Act
        boolean result = ticket.canCloseTicket();

        // Assert
        assertFalse(taskA.getCompleted()); //task not completed
        assertFalse(result); //thus ticket cannot close
    }

    @Test
    void cannotCloseTicketWithNullTask() {
        // Arrange
        var ticketTasks = ticket.getTasks();
        ticketTasks.add(null); //adding a null ticket on purpose

        // Act
        boolean result = ticket.canCloseTicket();

        // Assert
        assertFalse(result);
    }

    @Test
    void canCloseTicketWhenAllTasksAreCompleted() {
        // Arrange
        var ticketTasks = ticket.getTasks();
        ticketTasks.add(taskA);
        ticketTasks.add(taskB);
        taskA.setCompleted(true);
        taskB.setCompleted(true);

        // Act
        boolean result = ticket.canCloseTicket();

        // Assert
        assertTrue(result);
    }



}
