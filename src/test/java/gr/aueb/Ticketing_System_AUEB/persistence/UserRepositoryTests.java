package gr.aueb.Ticketing_System_AUEB.persistence;

import io.quarkus.test.junit.QuarkusTest;
import org.junit.jupiter.api.Assertions;
import gr.aueb.Ticketing_System_AUEB.IntegrationBase;
import org.junit.jupiter.api.Test;

@QuarkusTest
public class UserRepositoryTests extends IntegrationBase {

    //SUT
    private UserRepository _userRepo =  new UserRepository();

    @Test
    public void importIsOK(){
        var userCount = _userRepo.count();
        Assertions.assertEquals(5,userCount);
    }

    @Test
    public void canGetCustomersSeperately(){
        var customerList = _userRepo.getCustomers();
        Assertions.assertEquals(2,customerList.size());
    }

    @Test
    public void canGetEngineersSeperately(){
        var customerList = _userRepo.getEngineers();
        Assertions.assertEquals(2,customerList.size());
    }

    @Test
    public void canGetAdminsSeperately(){
        var customerList = _userRepo.getAdmins();
        Assertions.assertEquals(1,customerList.size());
    }

}
