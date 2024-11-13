package gr.aueb.Ticketing_System_AUEB.domain;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import javax.swing.*;

//These tests will be adapted accordingly, when the User class becomes abstract and the Customer and Engineer classes are  implemented
//
public class UserTest {

    // Note: Will later be replaced with making a Customer or Engineer instance
    @Test
    public void makeNamedUser()
    {
        User u1 = new User();
        u1.setFirstName("Bob");
        Assertions.assertEquals("Bob",u1.getFirstName());
    }

    @Test
    public void canGetUserValues()
    {
        //Arrange
        User u = new User("Bob","Brown","Bob@mail.com","BobTheUser","BobPassword");

        //Act
        String firstName = u.getFirstName();
        String lastName  = u.getLastName();
        String email     = u.getEmail();
        String userName  = u.getUserName();
        String password  = u.getPassword();

        //Assert
        Assertions.assertNotNull(firstName);
        Assertions.assertNotNull(lastName);
        Assertions.assertNotNull(email);
        Assertions.assertNotNull(userName);
        Assertions.assertNotNull(password);

        Assertions.assertEquals("Bob",firstName);
        Assertions.assertEquals("Brown",lastName);
        Assertions.assertEquals("Bob@mail.com",email);
        Assertions.assertEquals("BobTheUser",userName);
        Assertions.assertEquals("BobPassword",password);
    }

    @Test
    public void CanEditUserFields()
    {
        //Arrange
        User u = new User("Bob","Brown","Bob@mail.com","BobTheUser","BobPassword");

        //Act
        // Set the fields with new values
        u.setFirstName("BobTheSecond");
        u.setLastName("Brownn");
        u.setEmail("NewBob@mail.com");
        u.setUserName("NewBobTheUser");
        u.setPassword("BobNewPassword");

        //Get the new fields
        String firstName = u.getFirstName();
        String lastName  = u.getLastName();
        String email     = u.getEmail();
        String userName  = u.getUserName();
        String password  = u.getPassword();

        //Assert
        Assertions.assertEquals("BobTheSecond",firstName);
        Assertions.assertEquals("Brownn",lastName);
        Assertions.assertEquals("NewBob@mail.com",email);
        Assertions.assertEquals("NewBobTheUser",userName);
        Assertions.assertEquals("BobNewPassword",password);
    }

    @Test
    public void canEditMultipleTimes()
    {
        //Arrange
        User u = new User("Bob","Brown","Bob@mail.com","BobTheUser","BobPassword");

        //Act
        u.setFirstName("BobTheSecond");
        u.setFirstName("BobTheThird");

        String firstName = u.getFirstName();

        //Assert
        Assertions.assertEquals("BobTheThird",firstName);
    }

    //NOte: The following tests of edge-cases will most likely be moved to tests of a relevant service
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

    @ParameterizedTest
    @ValueSource(strings = { "","I","3g","aBitTooLongOfaNameHere"
                            ,"Invalid&","Invalid.","Invalid_"
    })
    public void cannotSetShortOrLongNames(String name)
    {
        //Arrange
        User u1 = new User();

        //Act & Assert

        Assertions.assertThrows(IllegalArgumentException.class, () -> {
            u1.setFirstName(name);
        });//invalid first name

        Assertions.assertThrows(IllegalArgumentException.class, () -> {
            u1.setLastName(name);
        });//invalid last name
    }

    @ParameterizedTest
    @ValueSource(strings = { "","I","3g","bob.mail.com","bob@mail1.com","user@.com"
            ,"@mail.com","bob@mail..com","bob@domain.#com", "bob brown@domain.com"
            ,"bo$b@mail.com","bob@mai#l.#com", "bob@mai_l.com"
    })
    public void cannotAcceptInvalidEmailFormats(String mail){
        //Arrange
        User u1 = new User();

        //Act & Assert
        Assertions.assertThrows(IllegalArgumentException.class, () -> {
            u1.setEmail(mail);
        });
    }
}
