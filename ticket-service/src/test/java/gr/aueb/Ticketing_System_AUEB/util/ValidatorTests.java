package gr.aueb.Ticketing_System_AUEB.util;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

public class ValidatorTests
{
    @Test
    public void canAcceptValidusers(){
        //Act
        var res = Validator.IsValidUserInfo("Bob","Ross","bob@mail.com","BobTheUser","StrongPassWord1@");
        //Arrange
        Assertions.assertTrue(res);

    }

    @ParameterizedTest
    @ValueSource(strings = { "","I","3g","bob.mail.com","bob@mail1.com","user@.com"
            ,"@mail.com","bob@mail..com","bob@domain.#com", "bob brown@domain.com"
            ,"bo$b@mail.com","bob@mai#l.#com", "bob@mai_l.com"
    })
    public void cannotAcceptInvalidEmailFormats(String mail){
        //Act
        var res = Validator.IsValidUserInfo("Bob","Ross",mail,"BobTheUser","StrongPassWord1@");
        //Arrange
        Assertions.assertFalse(res);

    }

    @ParameterizedTest
    @ValueSource(strings = { "","I","3g","aBitTooLongOfaNameHere"
            ,"Invalid&","Invalid.","Invalid_"
    })
    public void cannotSetShortOrLongNames(String name)
    {
        //Act
        var res = Validator.IsValidUserInfo(name,"Ross","bob@mail.com","BobTheUser","StrongPassWord1@");
        //Arrange
        Assertions.assertFalse(res);
    }

    @ParameterizedTest
    @ValueSource(strings = { "","I","3g","aBitTooLongOfaNameHere"
            ,"Invalid&","Invalid.","Invalid_"
    })
    public void cannotSetShortOrLongLastNames(String name)
    {
        //Act
        var res = Validator.IsValidUserInfo("Bob",name,"bob@mail.com","BobTheUser","StrongPassWord1@");
        //Arrange
        Assertions.assertFalse(res);
    }

    @ParameterizedTest
    @ValueSource(strings = { "shortPw","aBitTooLoooooooongOfaPasswordHere"})
    public void cannotSetShortOrLongPasswords(String password)
    {
        //Act
        var res = Validator.IsValidUserInfo("Bob","Ross","bob@mail.com","BobTheUser",password);
        //Arrange
        Assertions.assertFalse(res);
    }

    @Test
    public void cannotSetNullInfo()
    {
        //Act
        var res1 = Validator.IsValidUserInfo(null ,"Ross","bob@mail.com","BobTheUser","StrongPassWord1@");
        var res2 = Validator.IsValidUserInfo("Bob",null,"bob@mail.com","BobTheUser","StrongPassWord1@");
        var res3 = Validator.IsValidUserInfo("Bob","Ross",null,"BobTheUser","StrongPassWord1@");
        var res4 = Validator.IsValidUserInfo("Bob","Ross","bob@mail.com",null,"StrongPassWord1@");
        var res5 = Validator.IsValidUserInfo("Bob","Ross","bob@mail.com","BobTheUser",null);

        //Arrange
        Assertions.assertFalse(res1);
        Assertions.assertFalse(res2);
        Assertions.assertFalse(res3);
        Assertions.assertFalse(res4);
        Assertions.assertFalse(res5);
    }
}
