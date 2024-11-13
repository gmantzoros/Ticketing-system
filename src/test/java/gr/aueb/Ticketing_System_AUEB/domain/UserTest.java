package gr.aueb.Ticketing_System_AUEB.domain;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

//These tests will be adapted accordingly, when the User class becomes abstract and the Customer and Engineer classes are  implemented
public class UserTest {

    @Test
    public void makeNamedUser()
    {
        User u1 = new User();
        u1.setFirstName("Bob");
        Assertions.assertEquals("Bob",u1.getFirstName());
    }

    @Test
    public void cannotSetNullValues()
    {
        User u1 = new User();

        //Act & assert
        //setting null first name
        IllegalArgumentException exception_fn =Assertions.assertThrows(IllegalArgumentException.class,()->{
            u1.setFirstName(null);
        });
        Assertions.assertEquals("First name cannot be null", exception_fn.getMessage());

        //setting null last name
        IllegalArgumentException exception_ln =Assertions.assertThrows(IllegalArgumentException.class,()->{
            u1.setLastName(null);
        });

        //setting null email
        IllegalArgumentException exception_em =Assertions.assertThrows(IllegalArgumentException.class,()->{
            u1.setEmail(null);
        });
    }

    @Test
    public void cannotSetShortOrLongNames()
    {
        //Arrange
        User u1 = new User();
        String[] illegalNames = { "","I","3g","aBitTooLongOfaNameHere","Invalid&","Invalid.","Invalid_"};

        //Act & Assert
        for (String name : illegalNames) {
            //illegal first names
            Assertions.assertThrows(IllegalArgumentException.class, () -> {
                u1.setFirstName(name);
            });
            //illegal last names
            Assertions.assertThrows(IllegalArgumentException.class, () -> {
                u1.setLastName(name);
            });
        }

    }
}
