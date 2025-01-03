package gr.aueb.Ticketing_System_AUEB.resource;

import gr.aueb.Ticketing_System_AUEB.IntegrationBase;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@QuarkusTest
public class TicketResourceTests extends IntegrationBase {

    public static String API_ROOT = "http://localhost:8081";
    public static final String TICKET = "/ticket";

    //Tests for /ticket endpoint

    @Test
    @Transactional
    public void canCreateTicket() {
        // JSON payload to send
        String ticketJson = """
            {
                "description": "my problem",
                "softwareSystem": {
                    "id": 10001,
                    "systemName": "Ubuntu"
                },
                "customer": "BobTheUser"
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

    //Tests for POST /ticket/{id} endpoint

    @Test
    @Transactional
    public void canUpdateTicketDescription() {
        // JSON payload to update the ticket description
        String updateTicketJson = """
            {
                "description": "my new problem"
            }
        """;

        // Send PUT request and validate response
        //Update ticket description with ID: 2001
        given()
                .contentType(ContentType.JSON)
                .body(updateTicketJson)
                .when()
                .put(API_ROOT + TICKET + "/2001")
                .then()
                .statusCode(204); // Assert the response status
    }

    @Test
    @Transactional
    public void cannotUpdateNonExistentTicket() {
        // JSON payload to update the ticket description
        String updateTicketJson = """
            {
                "description": "my new problem"
            }
        """;

        // Send PUT request and validate response
        //Ticket with ID: 99999 does not exist
        given()
                .contentType(ContentType.JSON)
                .body(updateTicketJson)
                .when()
                .put(API_ROOT + TICKET + "/99999")
                .then()
                .statusCode(404); // Assert the response status
    }

    @Test
    @Transactional
    public void cannotUpdateTicketWithNullDescription() {
        // JSON payload with null description
        String updateTicketJson = """
            {
                "description": null
            }
        """;

        // Send PUT request and validate response
        //Update ticket description with ID: 2001 but with a null description
        given()
                .contentType(ContentType.JSON)
                .body(updateTicketJson)
                .when()
                .put(API_ROOT + TICKET + "/2001")
                .then()
                .statusCode(400); // Assert the response status
    }

    // Tests for GET /ticket/{ticketId} endpoint

    @Test
    @Transactional
    public void canRetrieveTicketById() {
        // Retrieve ticket with ID: 2002
        given()
                .when()
                .get(API_ROOT + TICKET + "/2002")
                .then()
                .statusCode(200) // Assert the response status
                .contentType(ContentType.JSON) // Assert the response content type
                .body("id", equalTo(2002)); // Assert the ticket ID in the response
    }

    @Test
    @Transactional
    public void cannotRetrieveNonExistentTicket() {
        // Attempt to retrieve a non-existent ticket with ID: 99999
        given()
                .when()
                .get(API_ROOT + TICKET + "/99999")
                .then()
                .statusCode(404); // Assert the response status
    }

    // Tests for GET /ticket/customer/{customerId}/open endpoint

    @Test
    @Transactional
    public void canRetrieveOpenTicketsByCustomerId() {
        // Retrieve open tickets for customer with ID: 10002 (username=BobTheUser)
        given()
                .when()
                .get(API_ROOT + TICKET + "/customer/10002/open")
                .then()
                .statusCode(200) // Assert the response status
                .contentType(ContentType.JSON) // Assert the response content type
                .body("id", everyItem(notNullValue())) // Ensure all IDs are not null
                .body("customer", everyItem(equalTo("BobTheUser"))); // Ensure the customer username matches
    }

    @Test
    @Transactional
    public void cannotRetrieveOpenTicketsForNonExistentCustomer() {
        // Attempt to retrieve open tickets for a non-existent customer with ID: 99999
        given()
                .when()
                .get(API_ROOT + TICKET + "/customer/99999/open")
                .then()
                .statusCode(404); // Assert the response status
    }

    // Tests for GET /ticket/customer/{customerId}/closed endpoint

    @Test
    @Transactional
    public void canRetrieveClosedTicketsByCustomerId() {
        // Retrieve closed tickets for customer with ID: 10002 (username=BobTheUser)
        given()
                .when()
                .get(API_ROOT + TICKET + "/customer/10002/closed")
                .then()
                .statusCode(200) // Assert the response status
                .contentType(ContentType.JSON) // Assert the response content type
                .body("id", everyItem(notNullValue())) // Ensure all IDs are not null
                .body("customer", everyItem(equalTo("BobTheUser"))); // Ensure the customer username matches
    }

    @Test
    @Transactional
    public void cannotRetrieveClosedTicketsForNonExistentCustomer() {
        // Attempt to retrieve closed tickets for a non-existent customer with ID: 99999
        given()
                .when()
                .get(API_ROOT + TICKET + "/customer/99999/closed")
                .then()
                .statusCode(404); // Assert the response status
    }

    // Tests for GET /ticket/engineer/{engineerId}/open endpoint

    @Test
    @Transactional
    public void canRetrieveOpenTicketsByEngineerId() {
        // Retrieve open tickets for engineer with ID: 10004 (username: Nikos1)
        given()
                .when()
                .get(API_ROOT + TICKET + "/engineer/10004/open")
                .then()
                .statusCode(200) // Assert the response status
                .contentType(ContentType.JSON) // Assert the response content type
                .body("id", everyItem(notNullValue())) // Ensure all IDs are not null
                .body("engineer", everyItem(equalTo("Nikos1"))); // Ensure the engineer username matches
    }

    @Test
    @Transactional
    public void cannotRetrieveOpenTicketsForNonExistentEngineer() {
        // Attempt to retrieve open tickets for a non-existent engineer with ID: 99999
        given()
                .when()
                .get(API_ROOT + TICKET + "/engineer/99999/open")
                .then()
                .statusCode(404); // Assert the response status
    }

    // Tests for GET /ticket/engineer/{engineerId}/closed endpoint

    @Test
    @Transactional
    public void canRetrieveClosedTicketsByEngineerId() {
        // Retrieve closed tickets for engineer with ID: 10005 (username: Thanos2)
        given()
                .when()
                .get(API_ROOT + TICKET + "/engineer/10004/closed")
                .then()
                .statusCode(200) // Assert the response status
                .contentType(ContentType.JSON) // Assert the response content type
                .body("id", everyItem(notNullValue())) // Ensure all IDs are not null
                .body("engineer", everyItem(equalTo("Thanos2"))); // Ensure the engineer username matches
    }

    @Test
    @Transactional
    public void cannotRetrieveClosedTicketsForNonExistentEngineer() {
        // Attempt to retrieve closed tickets for a non-existent engineer with ID: 99999
        given()
                .when()
                .get(API_ROOT + TICKET + "/engineer/99999/closed")
                .then()
                .statusCode(404); // Assert the response status
    }


}