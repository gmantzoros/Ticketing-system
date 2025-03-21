package gr.aueb.Ticketing_System_AUEB.service;

import gr.aueb.Ticketing_System_AUEB.IntegrationBase;
import gr.aueb.Ticketing_System_AUEB.domain.DiscussionMessage;
import gr.aueb.Ticketing_System_AUEB.domain.SoftwareSystem;
import gr.aueb.Ticketing_System_AUEB.domain.Ticket;
import gr.aueb.Ticketing_System_AUEB.persistence.SoftwareSystemRepository;
import gr.aueb.Ticketing_System_AUEB.persistence.UserRepository;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

@QuarkusTest
public class UserServiceImplTests extends IntegrationBase {


    //SUT
    @Inject
    private UserServiceImpl _userService;

    private final UserRepository _userRepo =  new UserRepository();
    private final SoftwareSystemRepository _softwareSysRepo =  new SoftwareSystemRepository();


    //============ LOGINS ===================

    @Test
    public void canGetEngineersOfSystem(){
        var engineersList  = _userService.getEngineersOfSoftSystem(10001);
        var engineersList2 = _userService.getEngineersOfSoftSystem(10002);

        Assertions.assertNotNull(engineersList);
        Assertions.assertEquals(1, engineersList.size());
        var engineer = engineersList.get(0);
        Assertions.assertEquals(10004, engineer.getId());

        Assertions.assertNotNull(engineersList2);
        Assertions.assertEquals(2, engineersList2.size());
        var engineer2 = engineersList2.get(0);
        Assertions.assertEquals(10005, engineer2.getId());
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
        Assertions.assertNull(user, "User should not be found with invalid credentials");
    }

    @Test
    @Transactional
    public void cannotLoginUserWithNullUsername() {
        var user = _userService.findByUsernameAndPassword(null, "myPassword");
        Assertions.assertNull(user, "User should not be found with null username");
    }

    @Test
    @Transactional
    public void cannotLoginUserWithNullPassword() {
        var user = _userService.findByUsernameAndPassword("johndoe", null);
        Assertions.assertNull(user, "User should not be found with null password");
    }

    //============ DELETIONS ===================
    @Test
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
    }
}