package gr.aueb.Ticketing_System_AUEB.resource;

import gr.aueb.Ticketing_System_AUEB.IntegrationBase;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static io.restassured.RestAssured.given;

@QuarkusTest
public class UserResourceTests extends IntegrationBase
{
    public static String API_ROOT  = "http://localhost:8081";
    public static final String USER = "/user";

    //SUT
    private final UserResource _userResource = new UserResource();

    @Test
    @Transactional
    public void canCreateCustomer()
    {
        // JSON payload to send
        String customerJson = """
            {
                "firstName": "John",
                "lastName": "Doe",
                "email": "john@mail.com",
                "userName": "johndoe",
                "password": "securepassword"
            }
        """;

        // Send POST request and validate response
        given()
                .contentType(ContentType.JSON)
                .body(customerJson)
                .when()
                .post(API_ROOT + USER + "/customer")
                .then()
                .statusCode(201); // Assert the response status
    }

    @Test
    @Transactional
    public void cannotCreateInvalidCustomer()
    {
        // JSON payload to send
        String customerJson = """
            {
                "firstName": "John",
                "lastName": "Doe",
                "email": "john@mail.com",
                "userName": "johndoe",
                "password": "securep"
            }
        """;

        // Send POST request and validate response
        given()
                .contentType(ContentType.JSON)
                .body(customerJson)
                .when()
                .post(API_ROOT + USER + "/customer")
                .then()
                .statusCode(400); // Assert the response status
    }

    @Test
    @Transactional
    public void cannotCreateCustomerWithNoRequestBody()
    {
        // Send POST request and validate response
        given().contentType(ContentType.JSON).body("")
                .when().post(API_ROOT + USER + "/customer")
                .then().statusCode(400); // Assert the response status
    }

    //===========Validation Tests ==============
    @ParameterizedTest
    @ValueSource(strings = { "","I","3g","bob.mail.com","bob@mail1.com","user@.com"
            ,"@mail.com","bob@mail..com","bob@domain.#com", "bob brown@domain.com"
            ,"bo$b@mail.com","bob@mai#l.#com", "bob@mai_l.com"
    })
    public void cannotAcceptInvalidEmailFormats(String mail){
        //Act
        var res = _userResource.IsValidUserInfo("Bob","Ross",mail,"BobTheUser","StrongPassWord1@");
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
        var res = _userResource.IsValidUserInfo(name,"Ross","bob@mail.com","BobTheUser","StrongPassWord1@");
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
        var res = _userResource.IsValidUserInfo("Bob",name,"bob@mail.com","BobTheUser","StrongPassWord1@");
        //Arrange
        Assertions.assertFalse(res);
    }

    @ParameterizedTest
    @ValueSource(strings = { "shortPw","aBitTooLoooooooongOfaPasswordHere"})
    public void cannotSetShortOrLongPasswords(String password)
    {
        //Act
        var res = _userResource.IsValidUserInfo("Bob","Ross","bob@mail.com","BobTheUser",password);
        //Arrange
        Assertions.assertFalse(res);
    }

    @Test
    public void cannotSetNullInfo()
    {
        //Act
        var res1 = _userResource.IsValidUserInfo(null ,"Ross","bob@mail.com","BobTheUser","StrongPassWord1@");
        var res2 = _userResource.IsValidUserInfo("Bob",null,"bob@mail.com","BobTheUser","StrongPassWord1@");
        var res3 = _userResource.IsValidUserInfo("Bob","Ross",null,"BobTheUser","StrongPassWord1@");
        var res4 = _userResource.IsValidUserInfo("Bob","Ross","bob@mail.com",null,"StrongPassWord1@");
        var res5 = _userResource.IsValidUserInfo("Bob","Ross","bob@mail.com","BobTheUser",null);

        //Arrange
        Assertions.assertFalse(res1);
        Assertions.assertFalse(res2);
        Assertions.assertFalse(res3);
        Assertions.assertFalse(res4);
        Assertions.assertFalse(res5);
    }

}
