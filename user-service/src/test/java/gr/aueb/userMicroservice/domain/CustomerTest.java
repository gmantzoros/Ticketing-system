package gr.aueb.userMicroservice.domain;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

public class CustomerTest
{

    private Customer _cust;

    @BeforeEach
    public void makeCustomer()
    {
        //In _cust the 'id' field will get the default initialization, namely 0
        _cust = new Customer("Bob","Brown","Bob@mail.com","BobTheUser","BobPassword");
    }

    @Test
    public void canGetCustomerId(){
        //Act
        int id = _cust.getId();

        //Assert
        Assertions.assertEquals(0,id);
    }

    @Test
    public void canGetCustomerValues()
    {
        //Act
        String firstName = _cust.getFirstName();
        String lastName  = _cust.getLastName();
        String email     = _cust.getEmail();
        String userName  = _cust.getUserName();
        String password  = _cust.getPassword();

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
        _cust.setFirstName("BobTheSecond");
        _cust.setLastName("Brownn");
        _cust.setEmail("NewBob@mail.com");
        _cust.setUserName("NewBobTheUser");
        _cust.setPassword("BobNewPassword");

        //Get the new fields
        String firstName = _cust.getFirstName();
        String lastName  = _cust.getLastName();
        String email     = _cust.getEmail();
        String userName  = _cust.getUserName();
        String password  = _cust.getPassword();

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
        _cust.setFirstName("BobTheSecond");
        _cust.setFirstName("BobTheThird");

        String firstName = _cust.getFirstName();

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
            _cust.setFirstName(null);
        });
        Assertions.assertEquals("First name cannot be null", exception_fn.getMessage());

        //attempting to set null last name
        IllegalArgumentException exception_ln =Assertions.assertThrows(IllegalArgumentException.class,()->{
            _cust.setLastName(null);
        });
        Assertions.assertEquals("First name cannot be null", exception_fn.getMessage());

        //attempting to set null email
        IllegalArgumentException exception_em =Assertions.assertThrows(IllegalArgumentException.class,()->{
            _cust.setEmail(null);
        });
        Assertions.assertEquals("First name cannot be null", exception_fn.getMessage());

        //attempting to set null username
        IllegalArgumentException exception_un =Assertions.assertThrows(IllegalArgumentException.class,()->{
            _cust.setUserName(null);
        });
        Assertions.assertEquals("First name cannot be null", exception_fn.getMessage());

        //attempting to set null password
        IllegalArgumentException exception_pw =Assertions.assertThrows(IllegalArgumentException.class,()->{
            _cust.setPassword(null);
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
            _cust.setFirstName(name);
        });//invalid first name

        Assertions.assertThrows(IllegalArgumentException.class, () -> {
            _cust.setLastName(name);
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
            _cust.setEmail(mail);
        });
    }

    @ParameterizedTest
    @ValueSource(strings = { "","short","toolooooooooooooooooooooooooong"})
    public void cannotAcceptTooShortOrLongPasswords(String testPassword)
    {
        //Act & Assert
        var exception_pw = Assertions.assertThrows(IllegalArgumentException.class, () -> {
            _cust.setPassword(testPassword);
        });
        Assertions.assertEquals("Password must have between 8 and 30 characters", exception_pw.getMessage());
    }

}
