package gr.aueb.Ticketing_System_AUEB.persistence;

import gr.aueb.Ticketing_System_AUEB.domain.*;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Assertions;
import gr.aueb.Ticketing_System_AUEB.IntegrationBase;
import org.junit.jupiter.api.Test;

import java.time.Duration;

@QuarkusTest
public class UserRepositoryTests extends IntegrationBase {

    //Arrange
    private final Customer _custNew = new Customer("jack","ross","jack@mail.com","JackAwesomeUser","jacksSecurePw");

    //SUT
    private final UserRepository _userRepo =  new UserRepository();
    private final SoftwareSystemRepository _softwareSysRepo =  new SoftwareSystemRepository();

    @Test
    public void importIsOK(){
        var userCount = _userRepo.count();
        Assertions.assertEquals(6,userCount);
    }

    @Test
    public void canGetCustomersSeperately(){
        var customerList = _userRepo.getCustomers();
        Assertions.assertEquals(2,customerList.size());
    }

    @Test
    public void canGetCustomer(){
        //Act
        var customer = _userRepo.getCustomerById(10002);

        //Assert
        Assertions.assertNotNull(customer);
        Assertions.assertEquals("Bob",customer.getFirstName());
    }

    @Test
    public void cannotGetCustomerWithEngineerId(){
        //Act
        var customer = _userRepo.getCustomerById(10004);
        //Assert
        Assertions.assertNull(customer);
    }

    @Test
    public void canGetEngineersSeperately(){
        var customerList = _userRepo.getEngineers();
        Assertions.assertEquals(3,customerList.size());
    }

    @Test
    public void canGetEngineer(){
        //Act
        var engineer = _userRepo.getEngineerById(10004);

        //Assert
        Assertions.assertNotNull(engineer);
        Assertions.assertEquals("Nikos", engineer.getFirstName());
    }

    @Test
    public void cannotGetEngineerWithCustomerId(){
        //Act
        var engineer = _userRepo.getEngineerById(10002);

        //Assert
        Assertions.assertNull(engineer);
    }

    @Test
    public void canGetAdminsSeperately(){
        var customerList = _userRepo.getAdmins();
        Assertions.assertEquals(1,customerList.size());
    }

    @Test
    public void canDetectExistingUser(){
        //Act
        var res = _userRepo.exists(10002);

        //Assert
        Assertions.assertTrue(res);
    }

    @Test
    public void canDetectNonExistingUser(){
        //Act
        var res = _userRepo.exists(999);

        //Assert
        Assertions.assertFalse(res);
    }

    @Test
    public void canDetectExistingUserName(){
        //Arrange
        var existingUsernameCustomer = "BobTheUser";
        var existingUsernameEngineer = "Nikos1";
        //Act-Assert
        Assertions.assertTrue(_userRepo.userNameExists(existingUsernameCustomer));
        Assertions.assertTrue(_userRepo.userNameExists(existingUsernameEngineer));
    }

    @Test
    public void canDetectNonExistingUserName(){
        //Arrange
        var existingUsernameCustomer = "BobTheUserB";
        var existingUsernameEngineer = "Nikos1B";
        //Act-Assert
        Assertions.assertFalse(_userRepo.userNameExists(existingUsernameCustomer));
        Assertions.assertFalse(_userRepo.userNameExists(existingUsernameEngineer));
    }
    @Test
    public void canFindCustomerByUsername(){
        //Arrange
        var existingUsernameCustomer = "BobTheUser";
        //Act
        Customer cust = _userRepo.findCustomerByUserName(existingUsernameCustomer);
        //Assert
        Assertions.assertNotNull(cust);
    }

    @Test
    public void cannotFindCustomerByNonExistentUsername(){
        //Arrange
        var existingUsernameCustomer = "BobTheUser2";
        //Act
        Customer cust = _userRepo.findCustomerByUserName(existingUsernameCustomer);
        //Assert
        Assertions.assertNull(cust);
    }

    @Test
    public void canFindEngineerByUsername(){
        //Arrange
        var existingUsernameEngineer = "Nikos1";
        //Act
        Engineer eng = _userRepo.findEngineerByUserName(existingUsernameEngineer);
        //Assert
        Assertions.assertNotNull(eng);
    }

    @Test
    public void cannotFindEngineerWithInvalidUsername(){
        //Arrange
        var existingUsernameEngineer = "Nikos1B";
        //Act
        Engineer eng = _userRepo.findEngineerByUserName(existingUsernameEngineer);
        //Assert
        Assertions.assertNull(eng);
    }


    @Test
    public void canFindExistingEntries(){
        //Act
        var existingCustomer = _userRepo.findById(10002);

        //Assert
        Assertions.assertNotNull(existingCustomer);
        Assertions.assertEquals("Bob"         ,existingCustomer.getFirstName());
        Assertions.assertEquals("Brown"       ,existingCustomer.getLastName());
        Assertions.assertEquals("Bob@mail.com",existingCustomer.getEmail());
        Assertions.assertEquals("BobTheUser"  ,existingCustomer.getUserName());
        Assertions.assertEquals("BobSecurePw" ,existingCustomer.getPassword());
    }

    //============ UPDATES ===================
    @Test
    @Transactional
    public void canUpdateUser(){

        //Act
        _userRepo.updateUser(10002,_custNew);

        //Assert
        var updatedCustomer = _userRepo.findById(10002);
        Assertions.assertNotNull(updatedCustomer);
        Assertions.assertEquals("jack"            , updatedCustomer.getFirstName());
        Assertions.assertEquals("ross"            , updatedCustomer.getLastName());
        Assertions.assertEquals("jack@mail.com"   , updatedCustomer.getEmail());
        Assertions.assertEquals("JackAwesomeUser" , updatedCustomer.getUserName());
        Assertions.assertEquals("jacksSecurePw"   , updatedCustomer.getPassword());

    }

    @Test
    public void cannotUpdateWithNullNewUserInfo() {
        // Act
        _userRepo.updateUser(10002, null);

        // Assert - entry is unchanged
        var sameCustomer = _userRepo.findById(10002);
        Assertions.assertNotNull(sameCustomer);
        Assertions.assertEquals("Bob", sameCustomer.getFirstName());
    }

    @Test
    public void testUpdateUser_UserNotFound() {
        // Act
        _userRepo.updateUser(999, _custNew); // Non-existing user ID

        // Assert
        Assertions.assertNull(_userRepo.findById(999)); // Ensure no new user was created
    }


    //============ PERFORMANCE ===================
    @Test
    public void canGetPerformanceWithValidEngineerId() {

        // Act
        var actualPerformance = _userRepo.getEngineerPerformance(10004); //existing engineer Id

        // Assert
        Assertions.assertNotNull(actualPerformance);
        Assertions.assertEquals(5.4f,actualPerformance.getRating());
        Assertions.assertEquals(75  ,actualPerformance.getSolvedTickets());

    }

    @Test
    public void cannotGetPerformanceWithInvalidEngineerId() {

        // Act
        var actualPerformance1 = _userRepo.getEngineerPerformance(0); //Invalid engineer Id
        var actualPerformance2 = _userRepo.getEngineerPerformance(-5); //Invalid engineer Id

        // Assert
        Assertions.assertNull(actualPerformance1);
        Assertions.assertNull(actualPerformance2);
    }

    @Test
    public void cannotGetPerformanceWithCustomerId() {

        // Act
        var nullPerformance = _userRepo.getEngineerPerformance(10002); //Using a customer Id

        // Assert
        Assertions.assertNull(nullPerformance);
    }

    @Test
    @Transactional
    public void canSetPerformanceWithEngineerId() {
        //Arrange
        var newPerf = new Performance(8, Duration.ofDays(3),4);

        // Act
        var result = _userRepo.setEngineerPerformance(10004,newPerf);

        // Assert
        Assertions.assertTrue(result);

        //Verify that the values have changed
        var perfFromDb = _userRepo.getEngineerById(10004).getPerformance();
        Assertions.assertEquals(newPerf.getSolvedTickets(), perfFromDb.getSolvedTickets());
        Assertions.assertEquals(newPerf.getRating()       , perfFromDb.getRating());
        Assertions.assertEquals(newPerf.getAverageTime()  , perfFromDb.getAverageTime());
    }

    @Test
    @Transactional
    public void cannotSetPerformanceWithInvalidEngineerId() {
        //Arrange
        var newPerf = new Performance(8, Duration.ofDays(3),4);
        // Act
        var result = _userRepo.setEngineerPerformance(8888,newPerf);
        // Assert
        Assertions.assertFalse(result);
    }

    //============ LOGINS ===================
    @Test
    @Transactional
    public void canLoginUserWithValidCredentials() {
        var user = _userRepo.findByUsernameAndPassword("Nikos1", "Nikospass");
        Assertions.assertNotNull(user, "User should be found with valid credentials");
    }

    @Test
    @Transactional
    public void cannotLoginUserWithInvalidCredentials() {
        var user = _userRepo.findByUsernameAndPassword("invalidUser", "invalidPassword");
        Assertions.assertNull(user, "User should not be found with invalid credentials");
    }

    @Test
    @Transactional
    public void cannotLoginUserWithNullUsername() {
        var user = _userRepo.findByUsernameAndPassword(null, "myPassword");
        Assertions.assertNull(user, "User should not be found with null username");
    }

    @Test
    @Transactional
    public void cannotLoginUserWithNullPassword() {
        var user = _userRepo.findByUsernameAndPassword("johndoe", null);
        Assertions.assertNull(user, "User should not be found with null password");
    }

    //============ DELETIONS ===================
    @Test
    @Transactional
    public void canDeleteCustomer(){
        _userRepo.deleteCustomerById(10002); //deletes the dms for the user along with the user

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
        _userRepo.deleteEngineerById(10004); //deletes the dms for the user along with the user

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
    
    @Test
    @Transactional
    public void testUnassignSystemFromEngineers() {
        // Get the system with ID 10001
    	  SoftwareSystem system = _softwareSysRepo.findSystemById(10001).get();

        // Unassign the system from engineers
        _userRepo.unassignSystemFromEngineers(system.getId());
        // Verify that the engineer's assigned system is null
        Engineer Engineer = _userRepo.getEngineerById(10004);
        
        Assertions.assertNull(Engineer.getSystem()); // Engineer with ID 10004 should not have an assigned system he had before from db
    }
    
}
