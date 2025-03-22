package gr.aueb.Ticketing_System_AUEB.service;

import gr.aueb.Ticketing_System_AUEB.IntegrationBase;
import gr.aueb.Ticketing_System_AUEB.domain.SoftwareSystem;
import gr.aueb.Ticketing_System_AUEB.infrastructure.persistence.SoftwareSystemRepository;
import gr.aueb.Ticketing_System_AUEB.services.SoftwareSystemServiceImpl;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;

import java.util.Optional;

@QuarkusTest
public class SoftwareSystemServiceImplTests extends IntegrationBase {

    //SUT
    @Inject
    private SoftwareSystemServiceImpl softwareSystemService;
    private final SoftwareSystemRepository _softwareSysRepo =  new SoftwareSystemRepository();

    //TODO: Mock api calls

    //TODO: Recover Delete tests with Mocking
    /*@Test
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
    }

    @Test
    @Transactional
    public void cannotDeleteNonExistentSystem() {
        // Delete the system
        var succeededInDeletion = softwareSystemService.tryDeleteSystemById(600);
        Assertions.assertFalse(succeededInDeletion);

        // System count is still 2
        Assertions.assertEquals(2, _softwareSysRepo.count());
    }*/


}
