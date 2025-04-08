package gr.aueb.ticketMicroservice.infrastructure.rest.representation;

import gr.aueb.ticketMicroservice.domain.Ticket;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.LocalDateTime;

/**
 * Class testing the proper initialization of Representation objects
 */
public class TicketServiceRepresentationTests
{

    @Test
    void canCreateDiscussionMessageRepresentation() {
        DiscussionMessageRepresentation messageRepr = new DiscussionMessageRepresentation();
        // Set values
        messageRepr.id = 1;
        messageRepr.ticketId = 5;
        messageRepr.content = "Test content";
        messageRepr.sentTime = LocalDateTime.of(2025, 1, 1, 10, 0);
        messageRepr.userId = 3;

        // Assertions
        Assertions.assertNotNull(messageRepr);
        Assertions.assertEquals(1, messageRepr.id);
        Assertions.assertEquals(5, messageRepr.ticketId);
        Assertions.assertEquals("Test content", messageRepr.content);
        Assertions.assertEquals(LocalDateTime.of(2025, 1, 1, 10, 0), messageRepr.sentTime);
        Assertions.assertEquals(3, messageRepr.userId);
    }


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

    @Test
    void canCreateTicketRepresentation() {
        TicketRepresentation ticket = new TicketRepresentation();
        // Set values
        ticket.id = 5;
        ticket.description = "Test Ticket";
        ticket.createdTime = LocalDateTime.of(2025, 1, 1, 9, 0);
        ticket.closedTime = LocalDateTime.of(2025, 1, 2, 10, 0);
        ticket.isOpen = false;
        ticket.reviewScore = 5;
        ticket.softwareSystemId = 1;
        ticket.customerId = 2;
        ticket.engineerId = 3;

        // Assertions
        Assertions.assertNotNull(ticket);
        Assertions.assertEquals(5, ticket.id);
        Assertions.assertEquals("Test Ticket", ticket.description);
        Assertions.assertEquals(LocalDateTime.of(2025, 1, 1, 9, 0), ticket.createdTime);
        Assertions.assertEquals(LocalDateTime.of(2025, 1, 2, 10, 0), ticket.closedTime);
        Assertions.assertFalse(ticket.isOpen);
        Assertions.assertEquals(5, ticket.reviewScore);
        Assertions.assertNotNull(ticket.softwareSystemId);
        Assertions.assertEquals(2, ticket.customerId);
        Assertions.assertEquals(3, ticket.engineerId);
    }

}
