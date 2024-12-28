package gr.aueb.Ticketing_System_AUEB.resource;

import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;

@QuarkusTest
public class UserResourceTests
{
    public static String API_ROOT  = "http://localhost:8081";
    public static final String USER = "/user";

    @Test
    @Transactional
    public void testCreateCustomerEndpoint()
    {
        // JSON payload to send
        String customerJson = """
            {
                "firstName": "John",
                "lastName": "Doe",
                "email": "john.doe@mail.com",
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
}
