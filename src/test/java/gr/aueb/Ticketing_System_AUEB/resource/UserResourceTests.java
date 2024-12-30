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

}
