package gr.aueb.softwareSystemMicroservice.infrastructure.rest.representation;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;


/**
 * Class testing the proper initialization of Representation objects
 */
public class SoftwareSystemRepresentationTests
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

}
