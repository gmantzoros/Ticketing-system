package gr.aueb.userMicroservice.infrastructure.rest.representation;

import gr.aueb.userMicroservice.infrastructure.client.DummyRepresentation;
import gr.aueb.userMicroservice.infrastructure.client.SoftwareSystemRepresentation;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.time.Duration;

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
    void canCreateEngineerRepresentation() {
        EngineerRepresentation engineerRepresentation = new EngineerRepresentation();
        // Set values
        engineerRepresentation.id = 2;
        engineerRepresentation.firstName = "John";
        engineerRepresentation.lastName = "Doe";
        engineerRepresentation.email = "john.doe@example.com";
        engineerRepresentation.userName = "johndoe";
        engineerRepresentation.password = "securePassword123";
        engineerRepresentation.softwareSystemId = 101;
        engineerRepresentation.performanceRepresentation = new PerformanceRepresentation();

        // Assertions
        Assertions.assertNotNull(engineerRepresentation);
        Assertions.assertEquals(2, engineerRepresentation.id);
        Assertions.assertEquals("John", engineerRepresentation.firstName);
        Assertions.assertEquals("Doe", engineerRepresentation.lastName);
        Assertions.assertEquals("john.doe@example.com", engineerRepresentation.email);
        Assertions.assertEquals("johndoe", engineerRepresentation.userName);
        Assertions.assertEquals("securePassword123", engineerRepresentation.password);
        Assertions.assertEquals(101, engineerRepresentation.softwareSystemId);
        Assertions.assertNotNull(engineerRepresentation.performanceRepresentation);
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
    void canCreateDummyRepresentation() {
        var dummy = new DummyRepresentation();
        var dummy2 = new DummyRepresentation(21,"test2");
        // Set values
        dummy.setNumber(20);
        dummy.setWord("test");

        // Assertions
        Assertions.assertNotNull(dummy);
        Assertions.assertEquals(20, dummy.getNumber());
        Assertions.assertEquals("test", dummy.getWord());

        Assertions.assertNotNull(dummy2);
        Assertions.assertEquals(21, dummy2.getNumber());
        Assertions.assertEquals("test2", dummy2.getWord());
    }

}
