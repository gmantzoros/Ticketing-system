package gr.aueb.Ticketing_System_AUEB.resource;

import gr.aueb.Ticketing_System_AUEB.IntegrationBase;
import gr.aueb.Ticketing_System_AUEB.persistence.UserRepository;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;

@QuarkusTest
public class UserResourceTests extends IntegrationBase
{
    public static String API_ROOT  = "http://localhost:8081";
    public static final String USER = "/user";

    private String _customerJsonFull;
    private String _customerJsonInvalidPw;

    private UserRepository _userRepo =  new UserRepository();

    //SUT
    private final UserResource _userResource = new UserResource();

    @BeforeEach
    public void setup(){
        _customerJsonFull = """
            {
                "firstName": "John",
                "lastName": "Doe",
                "email": "john@mail.com",
                "userName": "johndoe",
                "password": "myPassword"
            }
        """;

        _customerJsonInvalidPw = """
            {
                "firstName": "John",
                "lastName": "Doe",
                "email": "john@mail.com",
                "userName": "johndoe",
                "password": "myP"
            }
        """;
    }

    @Test
    public void importIsOK(){
        var userCount = _userRepo.count();
        Assertions.assertEquals(5,userCount);
    }

    @Test
    @Transactional
    public void canCreateCustomer()
    {
        // Send POST request and validate response
        given()
                .contentType(ContentType.JSON)
                .body(_customerJsonFull)
                .when()
                .post(API_ROOT + USER + "/customer")
                .then()
                .statusCode(201); // Assert the response status

        var userCount = _userRepo.count();
        Assertions.assertEquals(6,userCount); //Another user was added to the db
    }

    @Test
    @Transactional
    public void cannotCreateInvalidCustomer()
    {
        // Send POST request and validate response
        given()
                .contentType(ContentType.JSON)
                .body(_customerJsonInvalidPw)
                .when()
                .post(API_ROOT + USER + "/customer")
                .then()
                .statusCode(400); // Assert the response status
    }

    @Test
    @Transactional
    public void canCreateCustomer2()
    {
        // First attempt will succeed
        given()
                .contentType(ContentType.JSON)
                .body(_customerJsonFull)
                .when()
                .post(API_ROOT + USER + "/customer")
                .then()
                .statusCode(201); // Assert the response status

        // Second try will fail
        given()
                .contentType(ContentType.JSON)
                .body(_customerJsonFull)
                .when()
                .post(API_ROOT + USER + "/customer")
                .then()
                .statusCode(400); // Assert the response status

        var userCount = _userRepo.count();
        Assertions.assertEquals(6,userCount); //Another user was added to the db
    }

}
