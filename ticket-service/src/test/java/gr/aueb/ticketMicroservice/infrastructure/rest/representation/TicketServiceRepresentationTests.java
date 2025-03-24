package gr.aueb.ticketMicroservice.infrastructure.rest.representation;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.LocalDateTime;

/**
 * Class testing the proper initialization of Representation objects
 */
public class TicketServiceRepresentationTests
{

//    @Test
//    void canCreateDiscussionMessageRepresentation() {
//        DiscussionMessageRepresentation message = new DiscussionMessageRepresentation();
//        // Set values
//        message.id = 1;
//        message.ticket = new Ticket();
//        message.content = "Test content";
//        message.sentTime = LocalDateTime.of(2025, 1, 1, 10, 0);
//        message.userName = "testUser";
//
//        // Assertions
//        Assertions.assertNotNull(message);
//        Assertions.assertEquals(1, message.id);
//        Assertions.assertNotNull(message.ticket);
//        Assertions.assertEquals("Test content", message.content);
//        Assertions.assertEquals(LocalDateTime.of(2025, 1, 1, 10, 0), message.sentTime);
//        Assertions.assertEquals("testUser", message.userName);
//    }


    @Test
    void canCreateTaskRepresentation() {
        TaskRepresentation task = new TaskRepresentation();
        // Set values
        task.id = 4;
        task.description = "Test Task";
        task.isCompleted = true;

        // Assertions
        Assertions.assertNotNull(task);
        Assertions.assertEquals(4, task.id);
        Assertions.assertEquals("Test Task", task.description);
        Assertions.assertTrue(task.isCompleted);
    }

//    @Test
//    void canCreateTicketRepresentation() {
//        TicketRepresentation ticket = new TicketRepresentation();
//        // Set values
//        ticket.id = 5;
//        ticket.description = "Test Ticket";
//        ticket.createdTime = LocalDateTime.of(2025, 1, 1, 9, 0);
//        ticket.closedTime = LocalDateTime.of(2025, 1, 2, 10, 0);
//        ticket.isOpen = false;
//        ticket.reviewScore = 5;
//        ticket.softwareSystem = new SoftwareSystemRepresentation();
//        ticket.customer = "Customer1";
//        ticket.engineer = "Engineer1";
//
//        // Assertions
//        Assertions.assertNotNull(ticket);
//        Assertions.assertEquals(5, ticket.id);
//        Assertions.assertEquals("Test Ticket", ticket.description);
//        Assertions.assertEquals(LocalDateTime.of(2025, 1, 1, 9, 0), ticket.createdTime);
//        Assertions.assertEquals(LocalDateTime.of(2025, 1, 2, 10, 0), ticket.closedTime);
//        Assertions.assertFalse(ticket.isOpen);
//        Assertions.assertEquals(5, ticket.reviewScore);
//        Assertions.assertNotNull(ticket.softwareSystem);
//        Assertions.assertEquals("Customer1", ticket.customer);
//        Assertions.assertEquals("Engineer1", ticket.engineer);
//    }

}
