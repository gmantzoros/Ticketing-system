package gr.aueb.Ticketing_System_AUEB.persistence;

import gr.aueb.Ticketing_System_AUEB.IntegrationBase;
import gr.aueb.Ticketing_System_AUEB.domain.DiscussionMessage;
import gr.aueb.Ticketing_System_AUEB.domain.SoftwareSystem;
import gr.aueb.Ticketing_System_AUEB.domain.Task;
import gr.aueb.Ticketing_System_AUEB.domain.Ticket;
import gr.aueb.Ticketing_System_AUEB.domain.User;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.wildfly.common.Assert;

import java.time.Duration;
import java.util.List;
import java.util.Optional;

@QuarkusTest
public class TicketRepositoryTests extends IntegrationBase {

    //SUT
    private final TicketRepository _ticketRepo =  new TicketRepository();
    private final UserRepository _userRepo = new UserRepository();
    private final SoftwareSystemRepository _softRepo = new SoftwareSystemRepository();

    @Test
    public void importIsOK(){
        var ticketCount = _ticketRepo.count();
        Assertions.assertEquals(5,ticketCount, "There should be 5 Imported Tickets in the database");
    }

    @Test
    public void testGetTickets() {
        var tickets = _ticketRepo.getTickets();
        Assertions.assertEquals(5, tickets.size(), "There should be 5 Tickets in the database");
    }

    @Test
    public void testGetTicketById() {
        var ticket = _ticketRepo.findTicketById(2001);
        Assertions.assertTrue(ticket.isPresent(), "Ticket with ID 2001 should exist in the database");
        Assertions.assertEquals("System crash on startup", ticket.get().getDescription(), "Ticket with ID 2001 should have the correct description");
    }

    @Test
    @Transactional
    public void testUpdateTicketDescription() {
        // Retrieve an existing ticket
        Optional<Ticket> existingTicket = _ticketRepo.findTicketById(2001);
        Assertions.assertTrue(existingTicket.isPresent(), "Ticket with ID 2001 should exist in the database");

        // Update the ticket's description
        _ticketRepo.updateTicketDescription(existingTicket.get().getId(), "Updated Description");

        // Retrieve the updated ticket
        Optional<Ticket> updatedTicket = _ticketRepo.findTicketById(existingTicket.get().getId());

        // Verify the ticket's description has been updated
        Assertions.assertTrue(updatedTicket.isPresent(), "Updated ticket should be retrievable");
        Assertions.assertEquals("Updated Description", updatedTicket.get().getDescription(), "Ticket description should be updated");
    }

    @Test
    @Transactional
    public void testGetOpenTicketsByCustomer() {
        // Retrieve open tickets for a customer with ID 10002
        List<Ticket> openTickets = _ticketRepo.getOpenTicketsByCustomer(10002);

        // Verify that the list of open tickets is not empty
        Assertions.assertFalse(openTickets.isEmpty(), "There should be open tickets for the customer with ID 10002");

        // Verify that all retrieved tickets belong to the customer and are open
        for (Ticket ticket : openTickets) {
            Assertions.assertEquals(10002, ticket.getCustomer().getId(), "Ticket should belong to the customer with ID 10002");
            Assertions.assertTrue(ticket.getOpen(), "Ticket should be open");
        }
    }

    @Test
    @Transactional
    public void testGetClosedTicketsByCustomer() {
        // Retrieve closed tickets for a customer with ID 10003
        List<Ticket> closedTickets = _ticketRepo.getClosedTicketsByCustomer(10003);

        // Verify that the list of closed tickets is not empty
        Assertions.assertFalse(closedTickets.isEmpty(), "There should be closed tickets for the customer with ID 10003");

        // Verify that all retrieved tickets belong to the customer and are closed
        for (Ticket ticket : closedTickets) {
            Assertions.assertEquals(10003, ticket.getCustomer().getId(), "Ticket should belong to the customer with ID 10003");
            Assertions.assertFalse(ticket.getOpen(), "Ticket should be closed");
        }
    }

    @Test
    @Transactional
    public void testGetOpenTicketsByEngineer() {
        // Retrieve open tickets for an engineer with ID 10004
        List<Ticket> openTickets = _ticketRepo.getOpenTicketsByEngineer(10004);

        // Verify that the list of open tickets is not empty
        Assertions.assertFalse(openTickets.isEmpty(), "There should be open tickets for the engineer with ID 10004");

        // Verify that all retrieved tickets belong to the engineer and are open
        for (Ticket ticket : openTickets) {
            Assertions.assertEquals(10004, ticket.getEngineer().getId(), "Ticket should belong to the engineer with ID 10004");
            Assertions.assertTrue(ticket.getOpen(), "Ticket should be open");
        }
    }

    @Test
    @Transactional
    public void testGetClosedTicketsByEngineer() {
        // Retrieve closed tickets for an engineer with ID 10005
        List<Ticket> closedTickets = _ticketRepo.getClosedTicketsByEngineer(10005);

        // Verify that the list of closed tickets is not empty
        Assertions.assertFalse(closedTickets.isEmpty(), "There should be closed tickets for the engineer with ID 10005");

        // Verify that all retrieved tickets belong to the engineer and are closed
        for (Ticket ticket : closedTickets) {
            Assertions.assertEquals(10005, ticket.getEngineer().getId(), "Ticket should belong to the engineer with ID 10005");
            Assertions.assertFalse(ticket.getOpen(), "Ticket should be closed");
        }
    }

    @Test
    @Transactional
    public void testMarkTaskAsCompleteAndCloseTicketAndSubmitReview() {
        // Retrieve an existing open ticket
        Optional<Ticket> existingTicket = _ticketRepo.findTicketById(2001);
        Assertions.assertTrue(existingTicket.isPresent(), "Ticket with ID 2001 should exist in the database");
        Assertions.assertTrue(existingTicket.get().getOpen(), "Ticket with ID 2001 should be open");

        //Mark Tasks as completed
        existingTicket.get().getTasks().forEach(task -> _ticketRepo.markTaskAsComplete(existingTicket.get().getId(), task.getId()));
        //Make sure all the tasks are completed
        Assertions.assertTrue(existingTicket.get().getTasks().stream().allMatch(Task::getCompleted), "All tasks should be marked as completed");

        // Close the ticket
        _ticketRepo.closeTicket(existingTicket.get().getId());

        // Retrieve the updated ticket and verify it is closed
        Optional<Ticket> closedTicket = _ticketRepo.findTicketById(existingTicket.get().getId());
        Assertions.assertTrue(closedTicket.isPresent(), "Closed ticket should be retrievable");
        Assertions.assertFalse(closedTicket.get().getOpen(), "Ticket should be closed");

        // Submit a review for the closed ticket
        _ticketRepo.submitReview(closedTicket.get().getId(), 9);

        // Retrieve the updated ticket and verify the review score
        Optional<Ticket> reviewedTicket = _ticketRepo.findTicketById(closedTicket.get().getId());
        Assertions.assertTrue(reviewedTicket.isPresent(), "Reviewed ticket should be retrievable");
        Assertions.assertEquals(9, reviewedTicket.get().getReviewScore(), "Ticket review score should be updated");
    }

    @Test
    @Transactional
    public void testGetTasksByTicket() {
        // Retrieve tasks for a ticket with ID 2001
        List<Task> tasks = _ticketRepo.getTasksByTicket(2001);

        // Make sure there are 3 imported tasks for the ticket
        Assertions.assertEquals(3, tasks.size(), "There should be 3 tasks for the ticket with ID 2001");

        // Verify that the list of tasks is not empty
        Assertions.assertFalse(tasks.isEmpty(), "There should be tasks for the ticket with ID 2001");

        // Verify that all retrieved tasks belong to the ticket
        for (Task task : tasks) {
            Assertions.assertEquals(2001, task.getTicket().getId(), "Task should belong to the ticket with ID 2001");
        }
    }

    @Test
    @Transactional
    public void testAddTaskToTicket() {
        // Retrieve an existing ticket
        Optional<Ticket> existingTicket = _ticketRepo.findTicketById(2001);
        Assertions.assertTrue(existingTicket.isPresent(), "Ticket with ID 2001 should exist in the database");

        // Create a new task
        Task newTask = new Task("New Task", false);

        // Add the new task to the ticket
        _ticketRepo.addTaskToTicket(existingTicket.get().getId(), newTask, null);

        // Retrieve the updated ticket
        Optional<Ticket> updatedTicket = _ticketRepo.findTicketById(existingTicket.get().getId());

        // Verify the new task has been added to the ticket
        Assertions.assertTrue(updatedTicket.isPresent(), "Updated ticket should be retrievable");
        Assertions.assertTrue(updatedTicket.get().getTasks().contains(newTask), "New task should be added to the ticket");
    }

    @Test
    @Transactional
    public void testAddPrerequisiteTask() {
        // Retrieve an existing ticket
        Optional<Ticket> existingTicket = _ticketRepo.findTicketById(2001);
        Assertions.assertTrue(existingTicket.isPresent(), "Ticket with ID 2001 should exist in the database");

        // Retrieve an existing task
        Optional<Task> existingTask = _ticketRepo.getTasksByTicket(2001).stream().findFirst();
        Assertions.assertTrue(existingTask.isPresent(), "Task for ticket with ID 2001 should exist in the database");

        // Create a new task
        Task newTask = new Task("New Task", false);

        // Add the new task as a prerequisite to the existing task
        existingTask.get().addPrerequisiteTask(newTask);

        // Retrieve the updated task
        Optional<Task> updatedTask = _ticketRepo.getTasksByTicket(2001).stream().filter(task -> task.getId().equals(existingTask.get().getId())).findFirst();

        // Verify the new task has been added as a prerequisite to the existing task
        Assertions.assertTrue(updatedTask.isPresent(), "Updated task should be retrievable");
        Assertions.assertTrue(updatedTask.get().getPreviousTasks().contains(newTask), "New task should be added as a prerequisite to the existing task");
    }

    @Test
    @Transactional
    public void testDeleteTicketById() {
        // Retrieve an existing ticket
        Optional<Ticket> existingTicket = _ticketRepo.findTicketById(2001);
        Assertions.assertTrue(existingTicket.isPresent(), "Ticket with ID 2001 should exist in the database");

        // Delete the ticket
        _ticketRepo.deleteTicketById(2001);

        // Verify the ticket has been deleted
        Optional<Ticket> deletedTicket = _ticketRepo.findTicketById(2001);
        Assertions.assertFalse(deletedTicket.isPresent(), "Ticket with ID 2001 should not be present in the database");

        // Verify that tasks related to the ticket have been deleted
        var tasks = _ticketRepo.getTasksByTicket(2001);
        Assertions.assertTrue(tasks.isEmpty(), "Tasks related to the ticket should be deleted");

        // Verify that discussion messages related to the ticket have been deleted
        var messages = _ticketRepo.getDiscussionMessagesByTicket(2001);
        Assertions.assertTrue(messages.isEmpty(), "Discussion messages related to the ticket should be deleted");

        //Make sure the Engineer/Customer and SoftSystem isn't deleted with the ticket
        var engineer = _userRepo.getEngineerById(10004);
        Assertions.assertNotNull(engineer);
        var customer = _userRepo.getCustomerById(10002);
        Assertions.assertNotNull(customer);
        var softSystem = _softRepo.findById(10001);
        Assertions.assertNotNull(softSystem);
    }

    @Test
    @Transactional
    public void testGetDiscussionMessagesByTicket() {
        // Retrieve discussion messages for a ticket with ID 2001
        List<DiscussionMessage> messages = _ticketRepo.getDiscussionMessagesByTicket(2001);

        // Verify that the list of discussion messages is not empty
        Assertions.assertFalse(messages.isEmpty(), "There should be discussion messages for the ticket with ID 2001");

        //Verify that there are 2 imported messages for the ticket 2001
        Assertions.assertEquals(2, messages.size(), "There should be 2 discussion messages for the ticket with ID 2001");

        // Verify that all retrieved messages belong to the ticket
        for (DiscussionMessage message : messages) {
            Assertions.assertEquals(2001, message.getTicket().getId(), "Message should belong to the ticket with ID 2001");
        }
    }

    @Test
    @Transactional
    public void testAddMessageToTicket() {
        // Retrieve an existing ticket
        Optional<Ticket> existingTicket = _ticketRepo.findTicketById(2001);
        Assertions.assertTrue(existingTicket.isPresent(), "Ticket with ID 2001 should exist in the database");

        // Retrieve an existing user
        Optional<User> existingUser = Optional.ofNullable(_userRepo.findById(10002));
        Assertions.assertTrue(existingUser.isPresent(), "User with ID 10002 should exist in the database");

        // Add a new message to the ticket
        String messageContent = "This is a new discussion message.";
        _ticketRepo.addMessageToTicket(existingTicket.get().getId(), existingUser.get(), messageContent);

        // Retrieve the updated list of discussion messages for the ticket
        List<DiscussionMessage> messages = _ticketRepo.getDiscussionMessagesByTicket(existingTicket.get().getId());

        // Verify that the new message has been added
        Assertions.assertTrue(messages.stream().anyMatch(message -> message.getContent().equals(messageContent)), "The new message should be added to the ticket");
    }

    @Test
    @Transactional
    public void canDeleteDm(){

        //Check the db before the deletion
        var dmNumInitial = _ticketRepo.getEntityManager()
                .createQuery("Select dm from DiscussionMessage dm", DiscussionMessage.class)
                .getResultList().size();

        //TRY TO DELETE A DM
        var query = _ticketRepo.getEntityManager()
                .createQuery("DELETE FROM DiscussionMessage WHERE id = :dmId").setParameter("dmId", 4001);

        query.executeUpdate();

        //Check the db after the deletion
        var dmNum = _ticketRepo.getEntityManager()
                .createQuery("Select dm from DiscussionMessage dm", DiscussionMessage.class)
                        .getResultList().size();

        //Ticket and user should be preserved upon DM deletion
        var customerWhoWroteDM = _userRepo.findById(10002);
        var ticketWithTheDm    = _ticketRepo.findTicketById(2001);

        //Assertions
        Assertions.assertEquals(3,dmNumInitial);
        Assertions.assertEquals(2,dmNum);
        Assertions.assertNotNull(customerWhoWroteDM);
        Assertions.assertNotNull(ticketWithTheDm);
    }

    @Test
    @Transactional
    public void canDeleteTaskWithNoPrerequisites(){

        //Check task number before deletion
        var taskNumBefore = _ticketRepo.getEntityManager()
                .createQuery("Select task from Task task", Task.class)
                .getResultList().size();

        //try to delete a task
        var query = _ticketRepo.getEntityManager()
                .createQuery("DELETE FROM Task WHERE id = :taskId").setParameter("taskId", 3006);
        query.executeUpdate();

        //Check task number after deletion
        var taskNumAfter = _ticketRepo.getEntityManager()
                .createQuery("Select task from Task task", Task.class)
                .getResultList().size();

        Assertions.assertEquals(6,taskNumBefore);
        Assertions.assertEquals(5,taskNumAfter);
    }

    @Test
    @Transactional
    public void canExtractPerformanceFromTickets(){

        //Act
        var performance = _ticketRepo.getPerformance(10005);

        //Assert
        var expectedAverageDuration = Duration.ofDays(6);

        Assertions.assertNotNull(performance);
        Assertions.assertEquals(2,performance.getSolvedTickets());
        Assertions.assertEquals(6,performance.getRating());
        Assertions.assertEquals(expectedAverageDuration,performance.getAverageTime());
    }

    @Test
    @Transactional
    public void cannotExtractPerformanceOnEngineersWithNoClosedTickets(){

        //Act
        var performance = _ticketRepo.getPerformance(10004); //Engineer 10004 has no closed tickets

        //Assert
        Assertions.assertNull(performance);
    }
    
    @Test
    @Transactional
    public void testUnassignSystemFromTickets() {
    	// Get the system with ID 10001
  	  	SoftwareSystem system = _softRepo.findSystemById(10001).get();
        

        // Act: Unassign the system from tickets
  	  	_ticketRepo.unassignSystemFromTickets(system.getId());

        // Assert: Verify that the ticket's software system is null after unassigning the system
        Ticket updatedTicket = _ticketRepo.findById(2001);
        Assertions.assertNull(updatedTicket.getSoftwareSystem()); // The ticket had the system with ID 10001 assigned from db
    }
    
    @Test
    @Transactional
    public void testDeleteMessagesByUserId() {
    	//Check the db before the deletion
        var dmNumInitial = _ticketRepo.getEntityManager()
                .createQuery("Select dm from DiscussionMessage dm", DiscussionMessage.class)
                .getResultList().size();

        //DELETE MESSAGES BY USER ID
        _ticketRepo.deleteMessagesByUserId(10002);

        //Check the db after the deletion
        var dmNum = _ticketRepo.getEntityManager()
                .createQuery("Select dm from DiscussionMessage dm", DiscussionMessage.class)
                        .getResultList().size();

      //Ticket and user should be preserved upon DM deletion
        var customerWhoWroteDM = _userRepo.findById(10002);
        var ticketWithTheDm    = _ticketRepo.findTicketById(2001);

        //Assertions
        Assertions.assertEquals(3,dmNumInitial);
        Assertions.assertEquals(2,dmNum);
        Assertions.assertNotNull(customerWhoWroteDM);
        Assertions.assertNotNull(ticketWithTheDm);
    }
    
    @Test
    @Transactional
    public void testUnassignCustomerFromTickets() {
        
    	//Unassign customer from tickets
    	_ticketRepo.unassignCustomerFromTickets(10002);

        //Verify that the ticket's customer is now null
        Ticket updatedTicket = _ticketRepo.findById(2001);
        Assertions.assertNull(updatedTicket.getCustomer()); // ticket 2001 had customer with ID 10002 assigned from db
    }
    
    @Test
    @Transactional
    public void testUnassignEngineerFromTickets() {
        
    	//Unassign engineer from tickets
    	_ticketRepo.unassignEngineerFromTickets(10004);

        //Verify that the ticket's engineer  is now null
        Ticket updatedTicket = _ticketRepo.findById(2001);
        Assertions.assertNull(updatedTicket.getEngineer()); // ticket 2001 had engineer with ID 10004 assigned from db
    }


    @Test
    @Transactional
    public void cannotDeleteNonExistentTicket() {

        //Deleting invalid ticket throws exception
        Assertions.assertThrows(IllegalArgumentException.class,()->{_ticketRepo.deleteTicketById(3954);});

        //Verify that the number of tickets is unchanged
        var ticketCount = _ticketRepo.count();
        Assertions.assertEquals(5,ticketCount);
    }

}
