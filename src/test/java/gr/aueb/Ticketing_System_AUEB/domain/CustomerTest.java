package gr.aueb.Ticketing_System_AUEB.domain;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

public class CustomerTest
{

    private Customer c1;

    @BeforeEach
    public void makeCustomer()
    {
        //In c1 the 'id' field will get the default initialization, namely 0
        c1= new Customer("Bob","Brown","Bob@mail.com","BobTheUser","BobPassword");
    }

    @Test
    public void canGetCustomerId(){
        //Act
        int id = c1.getId();

        //Assert
        Assertions.assertEquals(0,id);
    }

    @Test
    public void canGetCustomerValues()
    {
        //Act
        String firstName = c1.getFirstName();
        String lastName  = c1.getLastName();
        String email     = c1.getEmail();
        String userName  = c1.getUserName();
        String password  = c1.getPassword();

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
    public void CanEditCustomerFields()
    {
        //Act
        // Set the fields with new values
        c1.setFirstName("BobTheSecond");
        c1.setLastName("Brownn");
        c1.setEmail("NewBob@mail.com");
        c1.setUserName("NewBobTheUser");
        c1.setPassword("BobNewPassword");

        //Get the new fields
        String firstName = c1.getFirstName();
        String lastName  = c1.getLastName();
        String email     = c1.getEmail();
        String userName  = c1.getUserName();
        String password  = c1.getPassword();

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
        //Act
        c1.setFirstName("BobTheSecond");
        c1.setFirstName("BobTheThird");

        String firstName = c1.getFirstName();

        //Assert
        Assertions.assertEquals("BobTheThird",firstName);
    }

    //NOte: The following tests of edge-cases will most likely be moved to tests of a relevant service
    @Test
    public void cannotSetNullValues()
    {
        //Act & assert
        //attempting to set null first name
        IllegalArgumentException exception_fn =Assertions.assertThrows(IllegalArgumentException.class,()->{
            c1.setFirstName(null);
        });
        Assertions.assertEquals("First name cannot be null", exception_fn.getMessage());

        //attempting to set null last name
        IllegalArgumentException exception_ln =Assertions.assertThrows(IllegalArgumentException.class,()->{
            c1.setLastName(null);
        });
        Assertions.assertEquals("First name cannot be null", exception_fn.getMessage());

        //attempting to set null email
        IllegalArgumentException exception_em =Assertions.assertThrows(IllegalArgumentException.class,()->{
            c1.setEmail(null);
        });
        Assertions.assertEquals("First name cannot be null", exception_fn.getMessage());

        //attempting to set null username
        IllegalArgumentException exception_un =Assertions.assertThrows(IllegalArgumentException.class,()->{
            c1.setUserName(null);
        });
        Assertions.assertEquals("First name cannot be null", exception_fn.getMessage());

        //attempting to set null password
        IllegalArgumentException exception_pw =Assertions.assertThrows(IllegalArgumentException.class,()->{
            c1.setPassword(null);
        });
        Assertions.assertEquals("First name cannot be null", exception_fn.getMessage());
    }


    @Test
    public void cannotConstructObjectWithInvalidValues()
    {
        //Act-Assert
        IllegalArgumentException exception_fn =Assertions.assertThrows(IllegalArgumentException.class,()->{
            Customer c2 = new Customer(null,"Brown","Bob@mail.com","BobTheUser","BobPassword");
        });
        Assertions.assertEquals("First name cannot be null", exception_fn.getMessage());
    }

    @ParameterizedTest
    @ValueSource(strings = { "","I","3g","aBitTooLongOfaNameHere"
            ,"Invalid&","Invalid.","Invalid_"
    })
    public void cannotSetShortOrLongNames(String name)
    {

        //Act & Assert

        Assertions.assertThrows(IllegalArgumentException.class, () -> {
            c1.setFirstName(name);
        });//invalid first name

        Assertions.assertThrows(IllegalArgumentException.class, () -> {
            c1.setLastName(name);
        });//invalid last name
    }

    @ParameterizedTest
    @ValueSource(strings = { "","I","3g","bob.mail.com","bob@mail1.com","user@.com"
            ,"@mail.com","bob@mail..com","bob@domain.#com", "bob brown@domain.com"
            ,"bo$b@mail.com","bob@mai#l.#com", "bob@mai_l.com"
    })
    public void cannotAcceptInvalidEmailFormats(String mail){
        //Act & Assert
        Assertions.assertThrows(IllegalArgumentException.class, () -> {
            c1.setEmail(mail);
        });
    }

    @ParameterizedTest
    @ValueSource(strings = { "","short","toolooooooooooooooooooooooooong"})
    public void cannotAcceptTooShortOrLongPasswords(String testPassword)
    {
        //Act & Assert
        var exception_pw = Assertions.assertThrows(IllegalArgumentException.class, () -> {
            c1.setPassword(testPassword);
        });
        Assertions.assertEquals("Password must have between 8 and 30 characters", exception_pw.getMessage());
    }

}
