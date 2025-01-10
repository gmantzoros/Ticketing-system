package gr.aueb.Ticketing_System_AUEB.persistence;

import io.quarkus.test.junit.QuarkusTest;
import jakarta.transaction.Transactional;
import gr.aueb.Ticketing_System_AUEB.domain.SoftwareSystem; 
import org.junit.jupiter.api.Assertions;
import gr.aueb.Ticketing_System_AUEB.IntegrationBase;
import org.junit.jupiter.api.Test;
import java.util.Optional;

@QuarkusTest
public class SoftwareSystemRepositoryTests extends IntegrationBase{

	//SUT
    private SoftwareSystemRepository _softwareSysRepo =  new SoftwareSystemRepository();
    private UserRepository _userRepo =  new UserRepository();
    private TicketRepository _ticketRepo =  new TicketRepository();
    
    @Test
    public void importIsOK(){
        var systemCount = _softwareSysRepo.count();
        Assertions.assertEquals(2,systemCount);
    }
    
    @Test
    public void testGetSystems() {
        var systems = _softwareSysRepo.getSystems();
        Assertions.assertEquals(2, systems.size(), "There should be 2 systems in the database");
    }
    
    @Test
    public void testGetSystemById() {
        var system = _softwareSysRepo.findSystemById(10001);
        Assertions.assertTrue(system.isPresent(), "System with ID 10001 should exist");
        

        Assertions.assertEquals("Ubuntu", system.get().getSystemName(), "System name should be Ubuntu");
    }
    
    @Test
    @Transactional
    public void testUpdateSystemName() {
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
    
    @Test
    @Transactional
    public void testDeleteSystemById() {
		// Delete the system
		_softwareSysRepo.deleteSystemById(10001);

		// Verify the system has been deleted
		Optional<SoftwareSystem> deletedSystem = _softwareSysRepo.findSystemById(10001);
		Assertions.assertFalse(deletedSystem.isPresent(), "System should be deleted");
		//count should be 1
		Assertions.assertEquals(1, _softwareSysRepo.count());
		
		// Engineer with id 10004 should not have an assigned system but still exist
		var engineer = _userRepo.getEngineerById(10004);
		//check if engineer exists
		Assertions.assertNotNull(engineer);
		Assertions.assertNull(engineer.getSystem());
		
		// ticket with id 2001 should not have a system but still exist
		var ticket = _ticketRepo.findById(2001);
		//check if ticket exists
		Assertions.assertNotNull(ticket);
		Assertions.assertNull(ticket.getSoftwareSystem());
    }

    @Test
    @Transactional
    public void cannotDeleteNonExistentSystem() {
        // Delete the system
        _softwareSysRepo.deleteSystemById(600);

        // System count is still 2
        Assertions.assertEquals(2, _softwareSysRepo.count());
    }
}
