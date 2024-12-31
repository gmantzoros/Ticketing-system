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
import static io.restassured.RestAssured.when;
import static org.hamcrest.Matchers.equalTo;

@QuarkusTest
public class UserResourceTests extends IntegrationBase
{
    public static String API_ROOT  = "http://localhost:8081";
    public static final String USER = "/user";

    private String _customerJsonFull;
    private String _customerJsonInvalidPw;
    private String _engJsonFull;
    private String _engJsonInvalid;
    private String _customerUpdatedJsonFull;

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

        _customerUpdatedJsonFull = """
            {
                "firstName": "Jeffrey",
                "lastName": "Doe",
                "email": "jeffrey@mail.com",
                "userName": "jeffreyUser",
                "password": "myPasswordJBEST"
            }
        """;

        _engJsonFull = """
            {
                "firstName": "John",
                "lastName": "Doe",
                "email": "john@mail.com",
                "userName": "johndoe",
                "password": "myPassword"
            }
        """;

        _engJsonInvalid = """
            {
                "firstName": "John",
                "lastName": "Doe",
                "email": "john@ma3il.com",
                "userName": "johndoe",
                "password": "myPassword"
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
    public void cannotCreateDuplicateCustomer()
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

    @Test
    @Transactional
    public void canCreateEngineer()
    {
        // Send POST request and validate response
        given()
                .contentType(ContentType.JSON)
                .body(_engJsonFull)
                .when()
                .post(API_ROOT + USER + "/engineer")
                .then()
                .statusCode(201); // Assert the response status

        var userCount = _userRepo.count();
        Assertions.assertEquals(6,userCount); //Another user was added to the db
    }

    @Test
    @Transactional
    public void cannotCreateInvalidEngineer()
    {
        // Send POST request and validate response
        given()
                .contentType(ContentType.JSON)
                .body(_engJsonInvalid)
                .when()
                .post(API_ROOT + USER + "/engineer")
                .then()
                .statusCode(400); // Assert the response status
    }

    @Test
    @Transactional
    public void cannotCreateDuplicateEngineer()
    {
        // First attempt will succeed
        given()
                .contentType(ContentType.JSON)
                .body(_customerJsonFull)
                .when()
                .post(API_ROOT + USER + "/engineer")
                .then()
                .statusCode(201); // Assert the response status

        // Second try will fail
        given()
                .contentType(ContentType.JSON)
                .body(_customerJsonFull)
                .when()
                .post(API_ROOT + USER + "/engineer")
                .then()
                .statusCode(400); // Assert the response status

        var userCount = _userRepo.count();
        Assertions.assertEquals(6,userCount); //Another user was added to the db
    }

    @Test
    @Transactional
    public void canGetCustomerWithCorrectId()
    {
        when().get(API_ROOT + USER + "/customer/10002")
                .then()
                .statusCode(200)                          //Should return 200 OK
                .body("id",equalTo(10002))
                .body("firstName",equalTo("Bob")) //Should be the correct object
                .body("password",equalTo(null));  //Should not expose the password
    }

    @Test
    @Transactional
    public void cannotGetCustomerWithInvalidId()
    {
        when().get(API_ROOT + USER + "/customer/10004")
                .then()
                .statusCode(404); // Assert the response status
    }

    @Test
    @Transactional
    public void canGetEngineerWithCorrectId()
    {
        when().get(API_ROOT + USER + "/engineer/10004")
                .then()
                .statusCode(200)
                .body("id",equalTo(10004))
                .body("firstName",equalTo("Nikos")) //Should be the correct object
                .body("password",equalTo(null));  //Should not expose the password;
    }

    @Test
    @Transactional
    public void cannotGetEngineerWithInvalidId()
    {
        when().get(API_ROOT + USER + "/engineer/10002")
                .then()
                .statusCode(404); // Assert the response status
    }
}
