package gr.aueb.Ticketing_System_AUEB.domain;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class EngineerTest {
	
	private SoftwareSystem system1;
	private Engineer engineer;
	private Ticket ticket;
	private Task task1;
	private Task task2;
	
	
	
	@BeforeEach
    void setUp() {
		
		system1 = new SoftwareSystem("Ubuntu");
        engineer = new Engineer("giannis", "papadopoulos", "giannis@example.com", "john", "valid12345", system1, 5.4f, Duration.ofMinutes(45), 75);
		ticket = new Ticket(LocalDateTime.now(), null, "Fix critical bug", true, null);
		ticket.setTasks(new HashSet<>()); // Ensure tasks set is initialized
		task1 = new Task("Check Log Files", false);
		task2 = new Task("Improve Code", false);
		//Set ticket to tasks
		task1.setTicket(ticket);
		task2.setTicket(ticket);
		// Add tasks to the ticket
		ticket.getTasks().add(task1);
		ticket.getTasks().add(task2);
    }
	
	@Test
    void makeNamedEngineer() {
        
        assertEquals("giannis", engineer.getFirstName());
        assertEquals("papadopoulos", engineer.getLastName());
        assertEquals("giannis@example.com", engineer.getEmail());
        assertEquals("john", engineer.getUserName());
        assertEquals("valid12345", engineer.getPassword());
        assertEquals("Ubuntu", engineer.getSystem().getSystemName());
        assertEquals(5.4f, engineer.getPerformance().getRating());
        assertEquals(Duration.ofMinutes(45), engineer.getPerformance().getAverageTime());
        assertEquals(75, engineer.getPerformance().getSolvedTickets());
        
    }
	
	@Test
	void makeDefaultEngineer() {
		
		Engineer defaultEngineer = new Engineer();
		assertEquals("Default", defaultEngineer.getFirstName());
        assertEquals("Default", defaultEngineer.getLastName());
        assertEquals("default@example.com", defaultEngineer.getEmail());
        assertEquals("default", defaultEngineer.getUserName());
        assertEquals("defaultPassword", defaultEngineer.getPassword());
        assertEquals(null, defaultEngineer.getSystem());
        assertEquals(null, defaultEngineer.getPerformance());
	}
	
	@Test
	void editEngineerInfo() {
		
			//Create new system to update assigned  system for engineer
			SoftwareSystem system2 = new SoftwareSystem();
			system2.setSystemName("Windows Vista");
			
			//Create new performance to update engineer performance
			Performance p2 = new Performance();
			p2.setRating(7.1f);
			p2.setAverageTime(Duration.ofMinutes(50));
			p2.setSolvedTickets(90);
			
			engineer.setFirstName("newFirstName");
	        engineer.setLastName("newLastName");
	        engineer.setEmail("New@mail.com");
	        engineer.setUserName("NewEngineer");
	        engineer.setPassword("NewPassword");
	        engineer.setSystem(system2);
	        engineer.setPerformance(p2);
	        

	       
	        String firstName = engineer.getFirstName();
	        String lastName  = engineer.getLastName();
	        String email     = engineer.getEmail();
	        String userName  = engineer.getUserName();
	        String password  = engineer.getPassword();
	        SoftwareSystem system = engineer.getSystem();
	        Performance performance = engineer.getPerformance();

	        
	        assertEquals("newFirstName",firstName);
	        assertEquals("newLastName",lastName);
	        assertEquals("New@mail.com",email);
	        assertEquals("NewEngineer",userName);
	        assertEquals("NewPassword",password);
	        assertEquals("Windows Vista", system.getSystemName());
	        assertEquals(p2, performance);
	    }
	
	
	@ParameterizedTest
    @ValueSource(strings = { "","I","3g","bob.mail.com","bob@mail1.com","user@.com"
            ,"@mail.com","bob@mail..com","bob@domain.#com", "bob brown@domain.com"
            ,"bo$b@mail.com","bob@mai#l.#com", "bob@mai_l.com", "234", "12131@3232-com", "bob @ mail.com"
    })
    public void cannotAcceptInvalidEmailFormats(String mail){
        
        Engineer e1 = new Engineer();
		e1.setPassword("aValidPassword");

        assertThrows(IllegalArgumentException.class, () -> {
            e1.setEmail(mail);
        });
    }

	@Test
	void generateTasks_nullTicket_throwsIllegalArgumentException() {
		// Set tasks
		List<String> taskDescriptions = Arrays.asList("Analyze bug", "Fix code");

		// Try to generate task without the ticket
		assertThrows(IllegalArgumentException.class, () -> engineer.generateTasks(null, taskDescriptions),
				"Should throw IllegalArgumentException when ticket is null.");
	}

	@Test
	void generateTasks_nullTaskDescriptions_throwsIllegalArgumentException() {
		// try to generate tasks without description
		assertThrows(IllegalArgumentException.class, () -> engineer.generateTasks(ticket, null),
				"Should throw IllegalArgumentException when task descriptions are null.");
	}

	@Test
	void generateTasks_validInput_createsTasksSuccessfully() {
		// Set up Tasks
		List<String> taskDescriptions = Arrays.asList("Analyze bug", "Fix code", "Write tests");

		// Generate the tasks
		engineer.generateTasks(ticket, taskDescriptions);

		// Test that they are generated correctly
		Set<Task> tasks = ticket.getTasks();
		assertEquals(5, tasks.size(), "The ticket should have 5 tasks."); //3 now +2 from beforeEach

		// Verify each task
		for (Task task : tasks) {
			assertNotNull(task.getDescription(), "Task description should not be null.");
			assertFalse(task.getCompleted(), "Task should not be marked as completed initially.");
			assertEquals(ticket, task.getTicket(), "Task should be associated with the correct ticket.");
		}
	}

	@Test
	void generateTasks_emptyTaskDescriptions_throwsIllegalArgumentException() {
		// Try to generate tasks with empty descriptions
		assertThrows(IllegalArgumentException.class, () -> engineer.generateTasks(ticket, List.of()),
				"Should throw IllegalArgumentException when task descriptions are empty.");
	}

	@Test
	void generateTasks_blankTaskDescription_throwsIllegalArgumentException() {
		// Have a blank description
		List<String> taskDescriptions = Arrays.asList("Analyze bug", " ", "Write tests");

		// Try to generate task with blank description
		assertThrows(IllegalArgumentException.class, () -> engineer.generateTasks(ticket, taskDescriptions),
				"Should throw IllegalArgumentException when a task description is blank.");
	}

	@Test
	void generateTasks_nullTaskDescriptionInList_throwsIllegalArgumentException() {
		// Set up Tasks with a null description
		List<String> taskDescriptions = Arrays.asList("Analyze bug", null, "Write tests");

		// Try to generate task with a null description in the list
		assertThrows(IllegalArgumentException.class, () -> engineer.generateTasks(ticket, taskDescriptions),
				"Should throw IllegalArgumentException when a task description in the list is null.");
	}

	@Test
	void completeTask_nullTicket_throwsIllegalArgumentException() {
		assertThrows(IllegalArgumentException.class,
				() -> engineer.completeTask(null, task1),
				"Should throw IllegalArgumentException if ticket is null.");
	}

	@Test
	void completeTask_nullTask_throwsIllegalArgumentException() {
		assertThrows(IllegalArgumentException.class,
				() -> engineer.completeTask(ticket, null),
				"Should throw IllegalArgumentException if task is null.");
	}

	@Test
	void completeTask_taskNotInTicket_throwsIllegalArgumentException() {
		Task unrelatedTask = new Task(); //Create new task not assigned to a ticket
		unrelatedTask.setDescription("Write documentation");

		assertThrows(IllegalArgumentException.class,
				() -> engineer.completeTask(ticket, unrelatedTask),
				"Should throw IllegalArgumentException if task is not associated with the ticket.");
	}

	@Test
	void completeTask_validTask_marksTaskAsCompleted() {
		engineer.completeTask(ticket, task1); //Make task1 as complete

		assertTrue(task1.getCompleted(), "Task should be marked as completed.");
		assertFalse(task2.getCompleted(), "Other tasks should remain incomplete.");
	}

	@Test
	void equalEngineers() {
		SoftwareSystem system2 = new SoftwareSystem("Windows 98");
		Engineer e1 = new Engineer("giannis", "papadopoulos", "giannis@example.com", "john", "valid12345", system1, 5.4f, Duration.ofMinutes(45), 75);
		Engineer e2 = new Engineer("Kostas", "papadopoulos", "giannis@example.com", "john", "valid12345", system1, 5.4f, Duration.ofMinutes(45), 75);
		Engineer e3 = new Engineer("giannis", "Telakis", "giannis@example.com", "john", "valid12345", system1, 5.4f, Duration.ofMinutes(45), 75);
		Engineer e4 = new Engineer("giannis", "papadopoulos", "kostas@example.com", "john", "valid12345", system1, 5.4f, Duration.ofMinutes(45), 75);
		Engineer e5 = new Engineer("giannis", "papadopoulos", "giannis@example.com", "john", "valid12345", system2, 5.4f, Duration.ofMinutes(45), 75);
		Assertions.assertEquals(engineer, e1, "Objects with identical field values should be equal");
		// Test for objects with different field values
		Assertions.assertNotEquals(engineer, e2, "Objects with different field values should not be equal");
		Assertions.assertNotEquals(engineer, e3, "Objects with different field values should not be equal");
		Assertions.assertNotEquals(engineer, e4, "Objects with different field values should not be equal");
		Assertions.assertNotEquals(engineer, e5, "Objects with different field values should not be equal");
		// Test for comparison with null
		Assertions.assertNotEquals(null, engineer, "An object should not be equal to null");
		// Test for comparison with an object of a different class
		Ticket ticket  = new Ticket();
		Assertions.assertNotEquals(engineer, ticket, "An object should not be equal to an object of a different class");
	}
	
	@Test
	public void engineerCannotEqualWithNull() {

		//Arrange
		Engineer e1 = new Engineer("giannis", "papadopoulos", "giannis@example.com", "john", "valid12345", system1, 5.4f, Duration.ofMinutes(45), 75);

		//Act
		boolean result =  e1.equals(null);

		//Assert
		Assertions.assertEquals(false,result);

	}
	
	@Test
	public void testHashCode() {
		// Create two identical objects
		Engineer e1 = new Engineer("giannis", "papadopoulos", "giannis@example.com", "john", "valid12345", system1, 5.4f, Duration.ofMinutes(45), 75);
		

		Engineer e2 = new Engineer("giannis", "papadopoulos", "giannis@example.com", "john", "valid12345", system1, 5.4f, Duration.ofMinutes(45), 75);

		// Ensure the hash codes are the same for identical objects
		Assertions.assertEquals(e1.hashCode(), e2.hashCode(),
				"Hash codes should be the same for objects with identical field values.");

		// Modify engineer2 to have different values
		e2.setFirstName("Ioannis");

		// Ensure the hash codes are different for objects with different field values
		Assertions.assertNotEquals(e1.hashCode(), e2.hashCode(),
				"Hash codes should be different when the objects have different field values.");
	}

	@Test
	void canGetOpenTickets() {
		// Act: Retrieve the set of open tickets
		Set<Ticket> openTickets = engineer.getOpenTickets();

		// Assert: The set should be empty
		assertNotNull(openTickets, "Open tickets set should not be null");
		assertTrue(openTickets.isEmpty(), "Open tickets set should initially be empty");
	}

	@Test
	void canAddOpenTicket() {
		// Act: Add an open ticket to the manager
		engineer.addOpenTicket(ticket);

		// Assert: The openTickets set should contain the added ticket
		var openTickets = engineer.getOpenTickets();
		assertNotNull(openTickets);
		assertEquals(1, openTickets.size(), "Open tickets set should have size 1");
		assertTrue(openTickets.contains(ticket), "Open ticket should be added to the set");
	}

	@Test
	void addingNullTicketThrowsException() {
		// Act & Assert: Adding a null ticket should throw an exception
		IllegalArgumentException exception = assertThrows(
				IllegalArgumentException.class,
				() -> engineer.addOpenTicket(null),
				"Adding a null ticket should throw IllegalArgumentException"
		);
		assertEquals("Ticket cannot be null", exception.getMessage());
	}

	@Test
	void addingClosedTicketThrowsException() {
		// Arrange: TicketManager and a closed ticket
		Ticket closedTicket = new Ticket(LocalDateTime.now(), LocalDateTime.now().plusDays(1), "Fix critical bug", false, null);

		// Act & Assert: Adding a closed ticket should throw an exception
		IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> engineer.addOpenTicket(closedTicket),
				"Adding a closed ticket should throw IllegalArgumentException"
		);
		assertEquals("Cannot add a closed ticket to openTickets set", exception.getMessage());
	}

	@Test
	void canRemoveOpenTicket() {
		// Arrange: Add an open ticket to the manager
		engineer.addOpenTicket(ticket);
		assertTrue(engineer.getOpenTickets().contains(ticket), "Open ticket should initially be in the set");

		// Act: Remove the ticket
		engineer.removeOpenTicket(ticket);

		// Assert: The ticket should no longer be in the set
		assertFalse(engineer.getOpenTickets().contains(ticket), "Open ticket should be removed from the set");
		assertEquals(0, engineer.getOpenTickets().size(), "Open tickets set should be empty after removal");
	}

	@Test
	void removingNullTicketThrowsException() {

		// Act & Assert: Removing a null ticket should throw an exception
		IllegalArgumentException exception = assertThrows(IllegalArgumentException.class,
				() -> engineer.removeOpenTicket(null),
				"Removing a null ticket should throw IllegalArgumentException"
		);
		assertEquals("Ticket cannot be null", exception.getMessage());
	}
	
	@Test
	void cannotAddDuplicateTicket(){
		//Arrange
		engineer.addOpenTicket(ticket);
		Ticket t2 = new Ticket(LocalDateTime.now(), null, "Fix critical bug", true, null);
		//Act-Assert
		assertThrows(IllegalArgumentException.class, () -> {
			engineer.addOpenTicket(t2);
		});

	}
	
	@Test
	void canCloseHisOpenTicketWithCompletedTasks() {
		
		//Add a ticket to his Open ticket list
		engineer.addOpenTicket(ticket);
		//Complete the tasks
		engineer.completeTask(ticket, task1);
		engineer.completeTask(ticket, task2);
		//The ticket should be able to be closed now
		boolean result = engineer.canCloseTicket(ticket);
		Assertions.assertTrue(result, "The ticket should be closable when all tasks are completed.");
	}
	
	@Test
	void cannotCloseSomeoneElsesTicket() {
		
		
		//Complete the tasks
		engineer.completeTask(ticket, task1);
		engineer.completeTask(ticket, task2);
		//The ticket is not in the engineer's open tickets list so it should not be closeable
		boolean result = engineer.canCloseTicket(ticket);
		Assertions.assertFalse(result, "The ticket should not be closable if its not his.");
	}
	
	@Test
	void cannotCloseNullTicket() {
		
		//Cannot close null ticket
		boolean result = engineer.canCloseTicket(null);
		Assertions.assertFalse(result, "Cannot close null ticket");
	}
	
	@Test
	void cannotCloseTicketWithNullTasks() {
		
		Ticket newTicket = new Ticket(LocalDateTime.now(), null, "Fix critical bug", true, null);
		newTicket.setTasks(new HashSet<>()); 
	    newTicket.setTasks(null); // Set tasks to null
	    engineer.addOpenTicket(newTicket);
	    boolean result = engineer.canCloseTicket(newTicket);
	    Assertions.assertFalse(result, "The ticket should not be closable when tasks are null.");
	}
	
	@Test
	void cannoCloseTicketWithEmptyTasks() {
		
		Ticket newTicket1 = new Ticket(LocalDateTime.now(), null, "Fix critical bug", true, null);
		newTicket1.setTasks(new HashSet<>()); 
	    engineer.addOpenTicket(newTicket1);
	    boolean result = engineer.canCloseTicket(newTicket1);
	    Assertions.assertFalse(result, "The ticket should not be closable when tasks are empty.");
	}
	
	@Test
	void cannoCloseTicketWithANullTask() {
		
		//Add a ticket to his Open ticket list
		engineer.addOpenTicket(ticket);
		//Tasks 1 and 2 are completed
		engineer.completeTask(ticket, task1);
		engineer.completeTask(ticket, task2);
		
		//Add a null task
		ticket.getTasks().add(null);
		boolean result = engineer.canCloseTicket(ticket);
	    Assertions.assertFalse(result, "The ticket should not be closable when a task is null.");
		
	}
	
	@Test
	void cannoCloseTicketWithAnUncompletedTask() {
		
		//Add a ticket to his Open ticket list
		engineer.addOpenTicket(ticket);
		//Tasks 1 is completed but not task 2
		engineer.completeTask(ticket, task1);
		
		boolean result = engineer.canCloseTicket(ticket);
	    Assertions.assertFalse(result, "The ticket should not be closable when a task is not completed.");
		
	}
	
	@Test
	void canCloseTicket() {
		
		Assertions.assertEquals(true,ticket.getOpen(),"The ticket should be open.");
		//Add a ticket to his Open ticket list
		engineer.addOpenTicket(ticket);
		//Tasks 1 and 2 are completed 
		engineer.completeTask(ticket, task1);
		engineer.completeTask(ticket, task2);
		engineer.closeTicket(ticket);
		
	    Assertions.assertEquals(false,ticket.getOpen(),"The ticket should be closed.");
		
	}
	
	@Test
	void cannotCloseTicket() {
		
		Assertions.assertEquals(true,ticket.getOpen(),"The ticket should be open.");
		//Add a ticket to his Open ticket list
		engineer.addOpenTicket(ticket);
		//Task 1  is completed but not Task 2
		engineer.completeTask(ticket, task1);
		assertThrows(IllegalStateException.class, () -> {
			engineer.closeTicket(ticket);
		});
		
		
	    Assertions.assertEquals(true,ticket.getOpen(),"The ticket should be closed.");
		
	}

	@Test
	void sendMessage_validInputs_messageAddedToTicket() {
		// Arrange
		ticket.setDiscussionMessages(new HashSet<>()); //Start with nothing

		String messageContent = "I will address this issue shortly.";

		// Send the message
		engineer.sendMessage(ticket, messageContent);

		// Validate the message was sent correctly
		assertEquals(1, ticket.getDiscussionMessages().size(), "Ticket should have one discussion message.");
		DiscussionMessage message = ticket.getDiscussionMessages().iterator().next();
		assertEquals(messageContent, message.getContent(), "Message content should match.");
		assertEquals(ticket, message.getTicket(), "Message should be associated with the correct ticket.");
		assertEquals(engineer, message.getUser(), "Message should be sent by the correct engineer.");
		assertNotNull(message.getSentTime(), "Message should have a sent time.");
	}

	@Test
	void sendMessage_nullTicket_throwsIllegalArgumentException() {
		// Only have msg content
		String messageContent = "This is a test message.";

		// Try to send message without ticket
		IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> engineer.sendMessage(null, messageContent));
		assertEquals("Ticket cannot be null.", exception.getMessage());
	}

	@Test
	void sendMessage_nullContent_throwsIllegalArgumentException() {
		// null content in msg
		String messageContent = null;

		// Try to send message without content
		IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> engineer.sendMessage(ticket, messageContent));
		assertEquals("Message content cannot be null or blank.", exception.getMessage());
	}

	@Test
	void sendMessage_blankContent_throwsIllegalArgumentException() {
		// blank content in msg
		String messageContent = "   "; // Blank content

		// Try to send message with blank content
		IllegalArgumentException exception = assertThrows(IllegalArgumentException.class, () -> engineer.sendMessage(ticket, messageContent));
		assertEquals("Message content cannot be null or blank.", exception.getMessage());
	}


}
	
	
	
	
	
