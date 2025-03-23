package gr.aueb.softwareSystemMicroservice.infrastructure.rest.representation;

import gr.aueb.softwareSystemMicroservice.infrastructure.client.DummyRepresentation;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;


/**
 * Class testing the proper initialization of Representation objects
 */
public class RepresentationTests
{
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
        // Set values
        dummy.setNumber(20);
        dummy.setWord("test");

        // Assertions
        Assertions.assertNotNull(dummy);
        Assertions.assertEquals(20, dummy.getNumber());
        Assertions.assertEquals("test", dummy.getWord());
    }

}
