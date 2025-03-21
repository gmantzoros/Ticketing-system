package gr.aueb.Ticketing_System_AUEB.representation;

import gr.aueb.Ticketing_System_AUEB.domain.Ticket;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.LocalDateTime;

/**
 * Class testing the proper initialization of Representation objects
 */
public class RepresentationTests
{
    @Test
    void canCreateCustomerRepresentation() {
        // Create an instance of CustomerRepresentation
        CustomerRepresentation customer = new CustomerRepresentation();
        customer.id = 1;
        customer.firstName = "John";
        customer.lastName = "Doe";
        customer.email = "john.doe@example.com";
        customer.userName = "johndoe";
        customer.password = "securepassword";

        // Verify the values
        Assertions.assertNotNull(customer);
        Assertions.assertEquals(1, customer.id);
        Assertions.assertEquals("John", customer.firstName);
        Assertions.assertEquals("Doe", customer.lastName);
        Assertions.assertEquals("john.doe@example.com", customer.email);
        Assertions.assertEquals("johndoe", customer.userName);
        Assertions.assertEquals("securepassword", customer.password);
    }
    @Test
    void canCreateDiscussionMessageRepresentation() {
        DiscussionMessageRepresentation message = new DiscussionMessageRepresentation();
        // Set values
        message.id = 1;
        message.ticket = new Ticket();
        message.content = "Test content";
        message.sentTime = LocalDateTime.of(2025, 1, 1, 10, 0);
        message.userName = "testUser";

        // Assertions
        Assertions.assertNotNull(message);
        Assertions.assertEquals(1, message.id);
        Assertions.assertNotNull(message.ticket);
        Assertions.assertEquals("Test content", message.content);
        Assertions.assertEquals(LocalDateTime.of(2025, 1, 1, 10, 0), message.sentTime);
        Assertions.assertEquals("testUser", message.userName);
    }

    @Test
    void canCreateEngineerRepresentation() {
        EngineerRepresentation engineer = new EngineerRepresentation();
        // Set values
        engineer.id = 2;
        engineer.firstName = "John";
        engineer.lastName = "Doe";
        engineer.email = "john.doe@example.com";
        engineer.userName = "johndoe";
        engineer.password = "securePassword123";
        engineer.performanceRepresentation = new PerformanceRepresentation();
        engineer.softSystRepresentation = new SoftwareSystemRepresentation();

        // Assertions
        Assertions.assertNotNull(engineer);
        Assertions.assertEquals(2, engineer.id);
        Assertions.assertEquals("John", engineer.firstName);
        Assertions.assertEquals("Doe", engineer.lastName);
        Assertions.assertEquals("john.doe@example.com", engineer.email);
        Assertions.assertEquals("johndoe", engineer.userName);
        Assertions.assertEquals("securePassword123", engineer.password);
        Assertions.assertNotNull(engineer.performanceRepresentation);
        Assertions.assertNotNull(engineer.softSystRepresentation);
    }

    @Test
    void canCreatePerformanceRepresentation() {
        PerformanceRepresentation performance = new PerformanceRepresentation();
        // Set values
        performance.rating = 4.5f;
        performance.averageTime = Duration.ofHours(2);
        performance.solvedTickets = 42;

        // Assertions
        Assertions.assertNotNull(performance);
        Assertions.assertEquals(4.5f, performance.rating);
        Assertions.assertEquals(Duration.ofHours(2), performance.averageTime);
        Assertions.assertEquals(42, performance.solvedTickets);
    }

    @Test
    void canCreateSoftwareSystemRepresentation() {
        SoftwareSystemRepresentation system = new SoftwareSystemRepresentation();
        // Set values
        system.id = 3;
        system.systemName = "TestSystem";

        // Assertions
        Assertions.assertNotNull(system);
        Assertions.assertEquals(3, system.id);
        Assertions.assertEquals("TestSystem", system.systemName);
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
        ticket.softwareSystem = new SoftwareSystemRepresentation();
        ticket.customer = "Customer1";
        ticket.engineer = "Engineer1";

        // Assertions
        Assertions.assertNotNull(ticket);
        Assertions.assertEquals(5, ticket.id);
        Assertions.assertEquals("Test Ticket", ticket.description);
        Assertions.assertEquals(LocalDateTime.of(2025, 1, 1, 9, 0), ticket.createdTime);
        Assertions.assertEquals(LocalDateTime.of(2025, 1, 2, 10, 0), ticket.closedTime);
        Assertions.assertFalse(ticket.isOpen);
        Assertions.assertEquals(5, ticket.reviewScore);
        Assertions.assertNotNull(ticket.softwareSystem);
        Assertions.assertEquals("Customer1", ticket.customer);
        Assertions.assertEquals("Engineer1", ticket.engineer);
    }

}
