package gr.aueb.Ticketing_System_AUEB.service;

import gr.aueb.Ticketing_System_AUEB.IntegrationBase;
import gr.aueb.Ticketing_System_AUEB.domain.SoftwareSystem;
import gr.aueb.Ticketing_System_AUEB.persistence.SoftwareSystemRepository;
import gr.aueb.Ticketing_System_AUEB.persistence.TicketRepository;
import gr.aueb.Ticketing_System_AUEB.persistence.UserRepository;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
//import jakarta.validation.constraints.AssertFalse;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.Optional;

@QuarkusTest
public class SoftwareSystemServiceImplTests extends IntegrationBase {

    //SUT
    @Inject
    private SoftwareSystemServiceImpl softwareSystemService;
    private final SoftwareSystemRepository _softwareSysRepo =  new SoftwareSystemRepository();
    private final UserRepository _userRepo =  new UserRepository();
    private final TicketRepository _ticketRepo =  new TicketRepository();

    @Test
    @Transactional
    public void canDeleteExistingSystemById() {
        // Delete the existing system
        var succeededInDeletion = softwareSystemService.tryDeleteSystemById(10001);
        Assertions.assertTrue(succeededInDeletion);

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
        var succeededInDeletion = softwareSystemService.tryDeleteSystemById(600);
        Assertions.assertFalse(succeededInDeletion);

        // System count is still 2
        Assertions.assertEquals(2, _softwareSysRepo.count());
    }


}
