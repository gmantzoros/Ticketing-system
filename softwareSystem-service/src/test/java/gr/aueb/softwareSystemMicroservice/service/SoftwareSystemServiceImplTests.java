package gr.aueb.softwareSystemMicroservice.service;

import gr.aueb.softwareSystemMicroservice.IntegrationBase;
import gr.aueb.softwareSystemMicroservice.domain.SoftwareSystem;
import gr.aueb.softwareSystemMicroservice.infrastructure.client.UserClient;
import gr.aueb.softwareSystemMicroservice.infrastructure.persistence.SoftwareSystemRepository;
import gr.aueb.softwareSystemMicroservice.services.SoftwareSystemServiceImpl;
import gr.aueb.softwareSystemMicroservice.util.CallServiceResult;
import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.WebApplicationException;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Optional;

@QuarkusTest
public class SoftwareSystemServiceImplTests extends IntegrationBase {

    //SUT
    @Inject
    private SoftwareSystemServiceImpl softwareSystemService;
    private final SoftwareSystemRepository _softwareSysRepo =  new SoftwareSystemRepository();

    @InjectMock
    @RestClient
    private UserClient _userClientMock;

    @BeforeEach
    public void setup(){

        var webException = new WebApplicationException(" not found", 404);
        var processingException = new ProcessingException("");

        // setup mock behavior
        Mockito.doNothing().when(_userClientMock).unassignEngineerSoftwareSystem(10001);

        Mockito.doThrow(webException)
                .when(_userClientMock).unassignEngineerSoftwareSystem(9999);

        //This exists but for the sake of testing we return web exception
        Mockito.doThrow(webException)
                .when(_userClientMock).unassignEngineerSoftwareSystem(10002);

        //This exists but for the sake of testing we return process exception
        Mockito.doThrow(processingException)
                .when(_userClientMock).unassignEngineerSoftwareSystem(10003);

    }

    //=================== DELETIONS =======================
    @Test
    @Transactional
    public void canDeleteExistingSystemById() {
        // Delete the existing system
        var deletionResult = softwareSystemService.tryDeleteSystemById(10001);
        Assertions.assertEquals(CallServiceResult.SUCCESS,deletionResult);

        // Verify the system has been deleted
        Optional<SoftwareSystem> deletedSystem = _softwareSysRepo.findSystemById(10001);
        Assertions.assertFalse(deletedSystem.isPresent(), "System should be deleted");

        //count should be 2
        Assertions.assertEquals(2, _softwareSysRepo.count());
    }

    @Test
    @Transactional
    public void cannotDeleteNonExistentSystem2() {
        // Delete the system
        var deletionResult = softwareSystemService.tryDeleteSystemById(600);
        Assertions.assertEquals(CallServiceResult.FAILURE,deletionResult);

        // System count is still 3
        Assertions.assertEquals(3, _softwareSysRepo.count());
    }

    @Test
    @Transactional
    public void cannotDeleteNonExistentSystem() {
        // Delete the system
        var deletionResult = softwareSystemService.tryDeleteSystemById(10002);
        Assertions.assertEquals(CallServiceResult.FAILURE,deletionResult);

        // System count is still 3
        Assertions.assertEquals(3, _softwareSysRepo.count());
    }

    @Test
    @Transactional
    public void cannotDeleteSystemWhenTimeoutOccurs() {
        // Delete the system
        var deletionResult = softwareSystemService.tryDeleteSystemById(10003);
        Assertions.assertEquals(CallServiceResult.TIMEOUT,deletionResult);

        // System count is still 3
        Assertions.assertEquals(3, _softwareSysRepo.count());
    }
}
