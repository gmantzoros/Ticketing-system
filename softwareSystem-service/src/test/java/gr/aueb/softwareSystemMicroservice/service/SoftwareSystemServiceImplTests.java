package gr.aueb.softwareSystemMicroservice.service;

import gr.aueb.softwareSystemMicroservice.IntegrationBase;
import gr.aueb.softwareSystemMicroservice.domain.SoftwareSystem;
import gr.aueb.softwareSystemMicroservice.infrastructure.persistence.SoftwareSystemRepository;
import gr.aueb.softwareSystemMicroservice.services.SoftwareSystemServiceImpl;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.Optional;

@QuarkusTest
public class SoftwareSystemServiceImplTests extends IntegrationBase {

    //SUT
    @Inject
    private SoftwareSystemServiceImpl softwareSystemService;
    private final SoftwareSystemRepository _softwareSysRepo =  new SoftwareSystemRepository();

    //TODO: Mock api calls when they are introduced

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
