package gr.aueb.ticketMicroservice.infrastructure.rest.resource;

import gr.aueb.ticketMicroservice.IntegrationBase;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.equalTo;

@QuarkusTest
public class DiscussionMessageResourceTests extends IntegrationBase {

    public static String API_ROOT = "http://localhost:9092";
    public static final String TICKET = "/ticket";

    //==================== Tests for POST /ticket/{ticketId}/message/{userId} endpoint (add message to ticket)====================

    @Test
    @Transactional
    public void canAddMessageToTicket() {
        // JSON payload to send
        String messageJson = """
            {
                "content": "my message"
            }
        """;

        // Send POST request and validate response
        given()
                .contentType(ContentType.JSON)
                .body(messageJson)
                .when()
                .post(API_ROOT + TICKET + "/2001/message/10004")
                .then()
                .statusCode(201) // Assert the response status
                .body(equalTo("Message added successfully.")); // Assert the response body
    }

    @Test
    @Transactional
    public void cannotAddMessageWithNullContent() {
        // JSON payload with null content
        String messageJson = """
            {
                "content": null
            }
        """;

        // Send POST request and validate response
        given()
                .contentType(ContentType.JSON)
                .body(messageJson)
                .when()
                .post(API_ROOT + TICKET + "/2001/message/10004")
                .then()
                .statusCode(400) // Assert the response status
                .body(equalTo("The message content is null or empty.")); // Assert the response body
    }

    @Test
    @Transactional
    public void cannotAddMessageToNonExistentTicket() {
        // JSON payload to send
        String messageJson = """
            {
                "content": "my message"
            }
        """;

        // Send POST request and validate response
        given()
                .contentType(ContentType.JSON)
                .body(messageJson)
                .when()
                .post(API_ROOT + TICKET + "/99999/message/10004")
                .then()
                .statusCode(404) // Assert the response status
                .body(equalTo("Ticket with id 99999 does not exist.")); // Assert the response body
    }

    @Test
    @Transactional
    public void cannotAddMessageFromNonExistentUser() {
        // JSON payload to send
        String messageJson = """
            {
                "content": "my message"
            }
        """;

        // Send POST request and validate response
        given()
                .contentType(ContentType.JSON)
                .body(messageJson)
                .when()
                .post(API_ROOT + TICKET + "/2001/message/99999")
                .then()
                .statusCode(404) // Assert the response status
                .body(equalTo("User with id 99999 does not exist.")); // Assert the response body
    }

    // Tests for GET /ticket/{ticketId}/discussion endpoint

    @Test
    @Transactional
    public void canRetrieveTicketDiscussion() {
        // Send GET request and validate response
        given()
                .when()
                .get(API_ROOT + TICKET + "/2001/discussion")
                .then()
                .statusCode(200) // Assert the response status
                .contentType(ContentType.JSON); // Assert the response content type
    }

    @Test
    @Transactional
    public void cannotRetrieveDiscussionForNonExistentTicket() {
        // Send GET request and validate response
        given()
                .when()
                .get(API_ROOT + TICKET + "/99999/discussion")
                .then()
                .statusCode(404) // Assert the response status
                .body(equalTo("Ticket with id 99999 does not exist.")); // Assert the response body
    }


}
