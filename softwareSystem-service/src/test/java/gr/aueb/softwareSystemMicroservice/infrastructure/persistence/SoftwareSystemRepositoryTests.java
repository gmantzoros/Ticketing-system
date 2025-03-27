package gr.aueb.softwareSystemMicroservice.infrastructure.persistence;

import gr.aueb.softwareSystemMicroservice.IntegrationBase;
import gr.aueb.softwareSystemMicroservice.domain.SoftwareSystem;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.Optional;

@QuarkusTest
public class SoftwareSystemRepositoryTests extends IntegrationBase{

	//SUT
    private final SoftwareSystemRepository _softwareSysRepo =  new SoftwareSystemRepository();
    
    @Test
    public void importIsOK(){
        var systemCount = _softwareSysRepo.count();
        Assertions.assertEquals(3,systemCount);
    }
    
    @Test
    public void canGetSystems() {
        var systems = _softwareSysRepo.getSystems();
        Assertions.assertEquals(3, systems.size(), "There should be 2 systems in the database");
    }
    
    @Test
    public void canGetSystemById() {
        var system = _softwareSysRepo.findSystemById(10001);
        Assertions.assertTrue(system.isPresent(), "System with ID 10001 should exist");

        Assertions.assertEquals("Ubuntu", system.get().getSystemName(), "System name should be Ubuntu");
    }
    
    @Test
    @Transactional
    public void canUpdateSystemName() {
        //  Make sure the system exists
        Optional<SoftwareSystem> existingSystem = _softwareSysRepo.findSystemById(10002);
        Assertions.assertTrue(existingSystem.isPresent());

        // Update the system's name
        _softwareSysRepo.updateSystemName(existingSystem.get().getId(), "Windows 11");

        // Retrieve the updated system
        Optional<SoftwareSystem> updatedSystem = _softwareSysRepo.findSystemById(existingSystem.get().getId());

        // Verify the system's name has been updated
        Assertions.assertTrue(updatedSystem.isPresent());
        Assertions.assertEquals("Windows 11", updatedSystem.get().getSystemName(), "System name should be updated");
    }

}
