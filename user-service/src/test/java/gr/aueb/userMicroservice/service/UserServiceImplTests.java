package gr.aueb.userMicroservice.service;


import gr.aueb.userMicroservice.IntegrationBase;
import gr.aueb.userMicroservice.infrastructure.client.SoftwareSystemClient;
import gr.aueb.userMicroservice.infrastructure.client.SoftwareSystemRepresentation;
import gr.aueb.userMicroservice.infrastructure.client.TicketClient;
import gr.aueb.userMicroservice.infrastructure.persistence.UserRepository;
import gr.aueb.userMicroservice.infrastructure.rest.representation.PerformanceRepresentation;
import gr.aueb.userMicroservice.util.CallServiceResult;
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

import java.time.Duration;

import static org.junit.jupiter.api.Assertions.*;

@QuarkusTest
public class UserServiceImplTests extends IntegrationBase {

    //SUT
    @Inject
    private UserServiceImpl _userService;

    @InjectMock
    @RestClient
    private SoftwareSystemClient _softwareSystemClientMock;

    @InjectMock
    @RestClient
    private TicketClient _ticketClientMock;

    private final UserRepository _userRepo =  new UserRepository();


    @BeforeEach
    public void setup() {

        var softSysRepr = new SoftwareSystemRepresentation();
        softSysRepr.id = 10002;
        softSysRepr.systemName="Ubuntu";

        // setup mock
        Mockito.when(_softwareSystemClientMock.getSystemById("10001"))
                .thenThrow( new ProcessingException(""));

        Mockito.when(_softwareSystemClientMock.getSystemById("10002"))
                .thenReturn(softSysRepr);

        Mockito.when(_softwareSystemClientMock.getSystemById("9999"))
                .thenThrow(new WebApplicationException("System not found", 404));

        // setup mock behavior - ticket client
        var performanceRepr = new PerformanceRepresentation();
        performanceRepr.averageTime = Duration.ofMinutes(60);
        performanceRepr.solvedTickets = 5;
        performanceRepr.rating = 4f;

        Mockito.when(_ticketClientMock.getPerformanceByEngineerId(10004))
                .thenThrow(new ProcessingException(""));

        Mockito.when(_ticketClientMock.getPerformanceByEngineerId(10005))
                .thenReturn(performanceRepr);

        Mockito.when(_ticketClientMock.getPerformanceByEngineerId(10006))
                .thenThrow(new WebApplicationException("Engineer performance not found", 404));
    }

    //============ READING DATA =============
    @Test
    public void canGetCustomersSeperately(){
        var customerList = _userService.getCustomers();
        Assertions.assertEquals(2,customerList.size());
    }

    @Test
    public void canGetEngineersSeperately(){
        var enginnerList = _userService.getEngineers();
        Assertions.assertEquals(3,enginnerList.size());
    }

    //============ GETTING USERS ===================
    @Test
    public void canGetEngineersOfSystem(){
        var engineersList  = _userService.getEngineersOfSoftSystem(10001);
        var engineersList2 = _userService.getEngineersOfSoftSystem(10002);

        Assertions.assertNotNull(engineersList);
        assertEquals(1, engineersList.size());
        var engineer = engineersList.get(0);
        assertEquals(10004, engineer.getId());

        Assertions.assertNotNull(engineersList2);
        assertEquals(2, engineersList2.size());
        var engineer2 = engineersList2.get(0);
        assertEquals(10005, engineer2.getId());
    }

    @Test
    public void canUnassignSystemOfEngineer(){

        //Unassign
        _userService.unassignSystemFromEngineers(10001);

        //Verify the unassignment
        var engineerAfter = _userRepo.getEngineerById(10004);
        assertEquals(0, engineerAfter.getSoftwareSystemId());
    }

    @Test
    public void canTryUnassignSystemWithNoResponsibleEngineers(){

        //Try to unassign non-existent system
        _userService.unassignSystemFromEngineers(9999);

        //Verify the existing assignments have not changed
        var engineersList  = _userService.getEngineersOfSoftSystem(10001);
        Assertions.assertNotNull(engineersList);
        assertEquals(1, engineersList.size());
        var engineer = engineersList.get(0);
        assertEquals(10004, engineer.getId());
    }



    //============ LOGINS ===================
    @Test
    @Transactional
    public void canLoginUserWithValidCredentials() {
        var user = _userService.findByUsernameAndPassword("Nikos1", "Nikospass");
        Assertions.assertNotNull(user, "User should be found with valid credentials");
    }

    @Test
    @Transactional
    public void cannotLoginUserWithInvalidCredentials() {
        var user = _userService.findByUsernameAndPassword("invalidUser", "invalidPassword");
        assertNull(user, "User should not be found with invalid credentials");
    }

    @Test
    @Transactional
    public void cannotLoginUserWithNullUsername() {
        var user = _userService.findByUsernameAndPassword(null, "myPassword");
        assertNull(user, "User should not be found with null username");
    }

    @Test
    @Transactional
    public void cannotLoginUserWithNullPassword() {
        var user = _userService.findByUsernameAndPassword("johndoe", null);
        assertNull(user, "User should not be found with null password");
    }

    //============ UPDATE SOFTWARE SYSTEM OF ENGINEER ===================

    @Test
    @Transactional
    public void canUpdateSoftSysOfEngineer(){

        var res =_userService.updateSoftSysOfEngineer(10004,10002);

        assertEquals(CallServiceResult.SUCCESS,res);

        //Verify assignment
        var engineer = _userService.getEngineerById(10004);
        Assertions.assertNotNull(engineer);
        Assertions.assertEquals(10002, engineer.getSoftwareSystemId());
    }

    @Test
    @Transactional
    public void cannotUpdateSoftSysOfCustomer(){

        // id 10002 is a customer not an engineer
        var res = _userService.updateSoftSysOfEngineer(10002,10002);
        assertEquals(CallServiceResult.FAILURE,res);
    }

    @Test
    @Transactional
    public void cannotUpdateEngineerWithNonExistentSoftSys(){

        // engineer exists but soft sys with id 9999 does not
        var res = _userService.updateSoftSysOfEngineer(10004,9999);
        assertEquals(CallServiceResult.FAILURE,res);
    }

    //============ PERFORMANCE-RELATED ===================
    @Test
    @Transactional
    public void canUpdatePerformance(){

        var res = _userService.updatePerformanceOfEngineer(10005);
        assertEquals(CallServiceResult.SUCCESS,res);

        //Verify that the new performance is in the dB
        var performanceInDb = _userRepo.getEngineerPerformance(10005);
        Assertions.assertEquals(5,performanceInDb.getSolvedTickets());
        Assertions.assertEquals(4f,performanceInDb.getRating());
        Assertions.assertEquals(Duration.ofMinutes(60),performanceInDb.getAverageTime());
    }

    @Test
    public void cannotUpdatePerformanceOnNonExistingEngineer(){

        // engineer exists but soft sys with id 9999 does not
        var res = _userService.updatePerformanceOfEngineer(600);
        assertEquals(CallServiceResult.FAILURE,res);
    }

    @Test
    public void cannotUpdatePerformanceOnFailedApiCall(){

        // Engineer 10006 exists but the api call is mocked to fail
        var res = _userService.updatePerformanceOfEngineer(10006);
        assertEquals(CallServiceResult.FAILURE,res);
    }


    //============ DELETIONS ===================
    //ToDo: Handle deletions
    /*@Test
    @Transactional
    public void canDeleteCustomer(){
        _userService.deleteCustomerById(10002); //deletes the dms for the user along with the user

        //Check the db after the deletion
        var dmNumAfterDeletion = _userRepo.getEntityManager()
                .createQuery("Select dm from DiscussionMessage dm", DiscussionMessage.class)
                .getResultList().size();

        //Assertions
        Assertions.assertEquals(2,dmNumAfterDeletion);
        //Assert that the ticket has null customer id
        var ticket = _userRepo.getEntityManager()
                .createQuery("Select t from Ticket t where t.customer.id = 10002", Ticket.class)
                .getResultList();
        Assertions.assertEquals(0,ticket.size());

        //Assert that the ticket 2001 still exists
        var ticket2 = _userRepo.getEntityManager()
                .createQuery("Select t from Ticket t where t.id = 2001", Ticket.class)
                .getResultList();
        Assertions.assertEquals(1,ticket2.size());
    }

    @Test
    @Transactional
    public void canDeleteEngineer(){
        _userService.deleteEngineerById(10004); //deletes the dms for the user along with the user

        //Check the db after the deletion
        var dmNumAfterDeletion = _userRepo.getEntityManager()
                .createQuery("Select dm from DiscussionMessage dm", DiscussionMessage.class)
                .getResultList().size();

        //Assertions
        Assertions.assertEquals(2,dmNumAfterDeletion);
        //Assert that the ticket has null engineer id
        var ticket = _userRepo.getEntityManager()
                .createQuery("Select t from Ticket t where t.engineer.id = 10004", Ticket.class)
                .getResultList();
        Assertions.assertEquals(0,ticket.size());

        //Assert that the ticket 2001 still exists
        var ticket2 = _userRepo.getEntityManager()
                .createQuery("Select t from Ticket t where t.id = 2001", Ticket.class)
                .getResultList();
        Assertions.assertEquals(1,ticket2.size());

        //Assert that the software system 10001 still exists
        var softwareSystem = _userRepo.getEntityManager()
                .createQuery("Select s from SoftwareSystem s where s.id = 10001", SoftwareSystem.class)
                .getResultList();
        Assertions.assertEquals(1,softwareSystem.size());
    }*/
}