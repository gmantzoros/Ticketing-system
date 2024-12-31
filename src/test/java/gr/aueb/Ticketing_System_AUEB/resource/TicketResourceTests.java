package gr.aueb.Ticketing_System_AUEB.resource;

import gr.aueb.Ticketing_System_AUEB.IntegrationBase;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;

@QuarkusTest
public class TicketResourceTests extends IntegrationBase {

    public static String API_ROOT = "http://localhost:8081";
    public static final String TICKET = "/ticket";

    @Test
    @Transactional
    public void canCreateTicket() {
        // JSON payload to send
        String ticketJson = """
            {
                "description": "my problem",
                "createdTime": "2021-06-01T12:00:00",
                "isOpen": true,
                "customer": {
                    "id": 10002,
                    "firstName": "Bob",
                    "lastName": "Brown",
                    "email": "Bob@mail.com",
                    "userName": "BobTheUser",
                    "password": "BobSecurePw"
                },
                "engineer": {
                    "id": 10004,
                    "firstName": "Nikos",
                    "lastName": "Smith",
                    "email": "Nikos@mail.com",
                    "userName": "Nikos1",
                    "password": "Nikospass"
                },
                "softwareSystem": {
                    "id": 10001,
                    "systemName": "Ubuntu"
                }
            }
        """;

        // Send POST request and validate response
        given()
                .contentType(ContentType.JSON)
                .body(ticketJson)
                .when()
                .post(API_ROOT + TICKET)
                .then()
                .statusCode(201); // Assert the response status
    }

    @Test
    @Transactional
    public void cannotCreateTicketWithNullFields() {
        // JSON payload to send
        String ticketJson = """
            {
                "description": null,
                "softwareSystem": null
            }
        """;

        // Send POST request and validate response
        given()
                .contentType(ContentType.JSON)
                .body(ticketJson)
                .when()
                .post(API_ROOT + TICKET)
                .then()
                .statusCode(400); // Assert the response status
    }

    @Test
    @Transactional
    public void cannotCreateTicketWithNonExistentSoftwareSystem() {
        // JSON payload to send
        String ticketJson = """
            {
                "description": "my problem",
                "softwareSystem": {
                    "id": 999,
                    "name": "non-existent system"
                }
            }
        """;

        // Send POST request and validate response
        given()
                .contentType(ContentType.JSON)
                .body(ticketJson)
                .when()
                .post(API_ROOT + TICKET)
                .then()
                .statusCode(404); // Assert the response status
    }
}