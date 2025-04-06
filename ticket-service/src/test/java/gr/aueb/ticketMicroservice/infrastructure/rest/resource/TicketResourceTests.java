package gr.aueb.ticketMicroservice.infrastructure.rest.resource;

import gr.aueb.ticketMicroservice.IntegrationBase;
import gr.aueb.ticketMicroservice.infrastructure.client.*;
import gr.aueb.ticketMicroservice.infrastructure.persistence.TicketRepository;
import io.quarkus.test.InjectMock;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.WebApplicationException;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import gr.aueb.ticketMicroservice.infrastructure.rest.resource.TicketJsons;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;

@QuarkusTest
public class TicketResourceTests extends IntegrationBase {

    public static String API_ROOT = "http://localhost:8081";
    public static final String TICKET = "/ticket";

    @Inject
    private TicketRepository _ticketRepo;

    @InjectMock
    @RestClient
    private UserClient  _userClientMock;

    @InjectMock
    @RestClient
    private SoftwareSystemClient _softwareSystemClientMock;

    @BeforeEach
    public void setup() {
        //setup mock behavior - user client
        var customerRepr = new CustomerRepresentation();
        customerRepr.id = 10002; //we just need to the id for testing purposes

        var engineerRepr = new EngineerRepresentation();
        engineerRepr.id = 10004; //we just need to the id for testing purposes

        //Mockito the api calls
        Mockito.when(_userClientMock.getCustomerById(10002)).thenReturn(customerRepr);
        Mockito.when(_userClientMock.getCustomerById(30001)).thenReturn(customerRepr);
        Mockito.when(_userClientMock.getCustomerById(9999))
                .thenThrow(new WebApplicationException("Customer does not exist", 404));
        Mockito.when(_userClientMock.getCustomerById(20001)).thenThrow(new ProcessingException(""));

        Mockito.when(_userClientMock.getEngineerById(10004)).thenReturn(engineerRepr);
        Mockito.when(_userClientMock.getEngineerById(9999))
                .thenThrow(new WebApplicationException("Engineer does not exist", 404));
        Mockito.when(_userClientMock.getEngineerById(20001)).thenThrow(new ProcessingException(""));
        Mockito.when(_userClientMock.getEngineerById(30001)).thenReturn(engineerRepr);

        // setup software system mock
        var softSysRepr = new SoftwareSystemRepresentation();
        Mockito.when(_softwareSystemClientMock.getSystemById(20001))
                .thenThrow( new ProcessingException(""));

        Mockito.when(_softwareSystemClientMock.getSystemById(10002))
                .thenReturn(softSysRepr);

        Mockito.when(_softwareSystemClientMock.getSystemById(9999))
                .thenThrow(new WebApplicationException("System not found", 404));
    }

    //Tests for POST /ticket endpoint

    @Test
    @Transactional
    public void canCreateTicket() {

        // Send POST request and validate response
        //Update ticket description with ID: 2001
        given()
                .contentType(ContentType.JSON)
                .body(TicketJsons.ticketJson)
                .when()
                .post(API_ROOT + TICKET )
                .then()
                .statusCode(201); // Assert the response status
    }

    @Test
    @Transactional
    public void cannotCreateTicketWithNullDescription() {

        given()
                .contentType(ContentType.JSON)
                .body(TicketJsons.ticketNullDescriptionJson)
                .when()
                .post(API_ROOT + TICKET )
                .then()
                .statusCode(400); // Assert the response status
    }

    @Test
    @Transactional
    public void cannotCreateTicketWithNullCustomerId() {

        given()
                .contentType(ContentType.JSON)
                .body(TicketJsons.ticketNullCustomerIdJson)
                .when()
                .post(API_ROOT + TICKET )
                .then()
                .statusCode(400); // Assert the response status
    }

    @Test
    @Transactional
    public void cannotCreateTicketWithNullSoftwareSystemId() {

        given()
                .contentType(ContentType.JSON)
                .body(TicketJsons.ticketNullSoftwareSystemIdJson)
                .when()
                .post(API_ROOT + TICKET )
                .then()
                .statusCode(400); // Assert the response status
    }

    //====================Tests for GET /ticket endpoint (get all tickets)===========================
    @Test
    public void canGetAllTickets() {
        // Send GET request and validate response
        given()
                .when()
                .get(API_ROOT + TICKET)
                .then()
                .statusCode(200) // Assert the response status
                .contentType(ContentType.JSON) // Assert the response content type
                .body("id", everyItem(notNullValue())); // Ensure all IDs are not null
    }

    @Test
    @Transactional
    public void cannotCreateTicketWithNullRepresentation() {

        given()
                .contentType(ContentType.JSON)
                .body("null")
                .when()
                .post(API_ROOT + TICKET )
                .then()
                .statusCode(400);
    }

    @Test
    @Transactional
    public void cannotCreateTicketWithNonExistentCustomerId() {

        given()
                .contentType(ContentType.JSON)
                .body(TicketJsons.ticketInvalidCustomerIdJson)
                .when()
                .post(API_ROOT + TICKET )
                .then()
                .statusCode(400);
    }

    @Test
    @Transactional
    public void cannotCreateTicketWithTimeoutOnCustomerMicroservice() {

        given()
                .contentType(ContentType.JSON)
                .body(TicketJsons.customerServiceDownJson)
                .when()
                .post(API_ROOT + TICKET )
                .then()
                .statusCode(504);
    }

    @Test
    @Transactional
    public void cannotCreateTicketWithTimeoutOnSoftSysMicroservice() {

        given()
                .contentType(ContentType.JSON)
                .body(TicketJsons.SoftwareSystemServiceDownJson)
                .when()
                .post(API_ROOT + TICKET )
                .then()
                .statusCode(504);
    }

    @Test
    @Transactional
    public void cannotCreateTicketWithNonExistentSoftSysId() {

        given()
                .contentType(ContentType.JSON)
                .body(TicketJsons.ticketInvalidSoftSysIdJson)
                .when()
                .post(API_ROOT + TICKET )
                .then()
                .statusCode(400);
    }

    //Tests for PUT /ticket/{id} endpoint (update description)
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

    @Test
    @Transactional
    public void cannotUpdateTicketWithNullRepresentation() {

        given()
                .contentType(ContentType.JSON)
                .body("null")
                .when()
                .put(API_ROOT + TICKET + "/2001")
                .then()
                .statusCode(400); // Assert the response status
    }

    //==================== Tests for GET /ticket/{ticketId} endpoint====================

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

    //==================== Tests for GET /ticket/customer/{customerId}/open endpoint====================

    @Test
    public void canRetrieveOpenTicketsByCustomerId() {
        // Retrieve open tickets for customer with ID: 10002
        given()
                .when()
                .get(API_ROOT + TICKET + "/customer/10002/open")
                .then()
                .statusCode(200) // Assert the response status
                .contentType(ContentType.JSON) // Assert the response content type
                .body("id", everyItem(notNullValue())); // Ensure all IDs are not null
    }

    @Test
    public void cannotRetrieveOpenTicketsForNonExistentCustomer() {
        // Attempt to retrieve open tickets for a non-existent customer with ID: 9999
        given()
                .when()
                .get(API_ROOT + TICKET + "/customer/9999/open")
                .then()
                .statusCode(404); // Assert the response status
    }

    @Test
    public void cannotRetrieveOpenTicketsOnTimeout() {
        given()
                .when()
                .get(API_ROOT + TICKET + "/customer/20001/open")
                .then()
                .statusCode(504);
    }

    @Test
    public void canRetrieveZeroOpenTickets() {
        given()
                .when()
                .get(API_ROOT + TICKET + "/customer/30001/open")
                .then()
                .statusCode(404);
    }

    // ====================Tests for GET /ticket/customer/{customerId}/closed endpoint====================

    @Test
    public void canRetrieveClosedTicketsByCustomerId() {
        // Retrieve closed tickets for customer with ID: 10003
        given()
                .when()
                .get(API_ROOT + TICKET + "/customer/10003/closed")
                .then()
                .statusCode(200) // Assert the response status
                .contentType(ContentType.JSON) // Assert the response content type
                .body("id", everyItem(notNullValue())); // Ensure all IDs are not null
    }

    @Test
    public void cannotRetrieveClosedTicketsForNonExistentCustomer() {
        // Attempt to retrieve closed tickets for a non-existent customer with ID: 99999
        given()
                .when()
                .get(API_ROOT + TICKET + "/customer/99999/closed")
                .then()
                .statusCode(404); // Assert the response status
    }

    //==================== Tests for GET /ticket/engineer/{engineerId}/open endpoint====================

    @Test
    public void canRetrieveOpenTicketsByEngineerId() {
        // Retrieve open tickets for engineer with ID: 10004
        given()
                .when()
                .get(API_ROOT + TICKET + "/engineer/10004/open")
                .then()
                .statusCode(200) // Assert the response status
                .contentType(ContentType.JSON) // Assert the response content type
                .body("id", everyItem(notNullValue())); // Ensure all IDs are not null
    }

    @Test
    public void cannotRetrieveOpenTicketsForNonExistentEngineer() {
        // Attempt to retrieve open tickets for a non-existent engineer with ID: 9999
        given()
                .when()
                .get(API_ROOT + TICKET + "/engineer/9999/open")
                .then()
                .statusCode(404); // Assert the response status
    }

    @Test
    public void cannotRetrieveOpenTicketsOfEngineerOnTimeout() {
        given()
                .when()
                .get(API_ROOT + TICKET + "/engineer/20001/open")
                .then()
                .statusCode(504);
    }

    @Test
    public void canRetrieveZeroOpenTicketsOfEngineer() {
        given()
                .when()
                .get(API_ROOT + TICKET + "/engineer/30001/open")
                .then()
                .statusCode(404);
    }

    //==================== Tests for GET /ticket/engineer/{engineerId}/closed endpoint====================

    @Test
    public void canRetrieveClosedTicketsByEngineerId() {
        // Retrieve closed tickets for engineer with ID: 10005 (username: Thanos2)
        given()
                .when()
                .get(API_ROOT + TICKET + "/engineer/10005/closed")
                .then()
                .statusCode(200) // Assert the response status
                .contentType(ContentType.JSON) // Assert the response content type
                .body("id", everyItem(notNullValue())); // Ensure all IDs are not null
    }

    @Test
    public void cannotRetrieveClosedTicketsForNonExistentEngineer() {
        // Attempt to retrieve closed tickets for a non-existent engineer with ID: 99999
        given()
                .when()
                .get(API_ROOT + TICKET + "/engineer/99999/closed")
                .then()
                .statusCode(404); // Assert the response status
    }

    //==================== Tests for POST /ticket/{ticketId}/review endpoint====================

    @Test
    @Transactional
    public void canSubmitReviewForClosedTicket() {
        // JSON payload to send
        String reviewJson = """
            {
                "reviewScore": 3
            }
        """;

        // Send POST request and validate response
        // Submit review for closed ticket with ID: 2005
        given()
                .contentType(ContentType.JSON)
                .body(reviewJson)
                .when()
                .post(API_ROOT + TICKET + "/2005/review")
                .then()
                .statusCode(204); // Assert the response status

        // Validate that the reviewScore was updated
        given()
                .when()
                .get(API_ROOT + TICKET + "/2005")
                .then()
                .statusCode(200)
                .contentType(ContentType.JSON)
                .body("reviewScore", equalTo(3)); // Assert the reviewScore is updated
    }

    @Test
    @Transactional
    public void cannotSubmitReviewForOpenTicket() {
        // JSON payload to send
        String reviewJson = """
            {
                "reviewScore": 3
            }
        """;

        // Send POST request and validate response
        // Attempt to submit review for open ticket with ID: 2004
        given()
                .contentType(ContentType.JSON)
                .body(reviewJson)
                .when()
                .post(API_ROOT + TICKET + "/2004/review")
                .then()
                .statusCode(400); // Assert the response status
    }

    @Test
    @Transactional
    public void cannotSubmitReviewForNonExistentTicket() {
        // JSON payload to send
        String reviewJson = """
            {
                "reviewScore": 3
            }
        """;

        // Send POST request and validate response
        // Attempt to submit review for non-existent ticket with ID: 99999
        given()
                .contentType(ContentType.JSON)
                .body(reviewJson)
                .when()
                .post(API_ROOT + TICKET + "/99999/review")
                .then()
                .statusCode(404); // Assert the response status
    }

    @Test
    @Transactional
    public void cannotSubmitReviewWithNullRating() {
        // JSON payload with null rating
        String reviewJson = """
            {
                "reviewScore": null
            }
        """;

        // Send POST request and validate response
        // Attempt to submit review for ticket with ID: 2003 but with null rating
        given()
                .contentType(ContentType.JSON)
                .body(reviewJson)
                .when()
                .post(API_ROOT + TICKET + "/2003/review")
                .then()
                .statusCode(400); // Assert the response status
    }

    @Test
    @Transactional
    public void cannotSubmitReviewWithNullRepresentation() {

        given()
                .contentType(ContentType.JSON)
                .body("null")
                .when()
                .post(API_ROOT + TICKET + "/2003/review")
                .then()
                .statusCode(400); // Assert the response status
    }

    @Test
    @Transactional
    public void cannotSubmitReviewToAnAlreadyReviewedTicket() {
        // JSON payload with null rating
        String reviewJson = """
            {
                "reviewScore": 3
            }
        """;

        // Send POST request and validate response
        // Attempt to submit review for ticket with ID: 2002 but the ticket is already reviewed
        given()
                .contentType(ContentType.JSON)
                .body(reviewJson)
                .when()
                .post(API_ROOT + TICKET + "/2002/review")
                .then()
                .statusCode(400); // Assert the response status
    }

    // ====================Tests for GET /ticket/{ticketId}/task endpoint====================

    @Test
    @Transactional
    public void canRetrieveTasksByTicketId() {
        // Retrieve tasks for ticket with ID: 2001
        given()
                .when()
                .get(API_ROOT + TICKET + "/2001/task")
                .then()
                .statusCode(200) // Assert the response status
                .contentType(ContentType.JSON) // Assert the response content type
                .body("id", everyItem(notNullValue())) // Ensure all IDs are not null
                .body("description", everyItem(notNullValue())); // Ensure all descriptions are not null
    }

    @Test
    @Transactional
    public void cannotRetrieveTasksForNonExistentTicket() {
        // Attempt to retrieve tasks for a non-existent ticket with ID: 99999
        given()
                .when()
                .get(API_ROOT + TICKET + "/99999/task")
                .then()
                .statusCode(404); // Assert the response status
    }

    //==================== Tests for POST /ticket/{ticketId}/task/{prerequisiteTaskId} endpoint====================

    @Test
    @Transactional
    public void canCreateTaskForTicketWithoutPrerequisite() {
        // JSON payload to send
        String taskJson = """
            {
                "description": "New task without prerequisite"
            }
        """;

        // Send POST request and validate response
        given()
                .contentType(ContentType.JSON)
                .body(taskJson)
                .when()
                .post(API_ROOT + TICKET + "/2001/task/null")
                .then()
                .statusCode(201) // Assert the response status
                .body(equalTo("Task created successfully.")); // Assert the response body
    }

    @Test
    @Transactional
    public void canCreateTaskForTicketWithPrerequisite() {
        // JSON payload to send
        String taskJson = """
            {
                "description": "New task with prerequisite"
            }
        """;

        // Send POST request and validate response
        given()
                .contentType(ContentType.JSON)
                .body(taskJson)
                .when()
                .post(API_ROOT + TICKET + "/2001/task/3001")
                .then()
                .statusCode(201) // Assert the response status
                .body(equalTo("Task created successfully.")); // Assert the response body
    }

    @Test
    @Transactional
    public void cannotCreateTaskForNonExistentTicket() {
        // JSON payload to send
        String taskJson = """
            {
                "description": "Task for non-existent ticket"
            }
        """;

        // Send POST request and validate response
        given()
                .contentType(ContentType.JSON)
                .body(taskJson)
                .when()
                .post(API_ROOT + TICKET + "/99999/task/null")
                .then()
                .statusCode(404); // Assert the response status
    }

    @Test
    @Transactional
    public void cannotCreateTaskWithNonExistentPrerequisite() {
        // JSON payload to send
        String taskJson = """
            {
                "description": "Task with non-existent prerequisite"
            }
        """;

        // Send POST request and validate response
        given()
                .contentType(ContentType.JSON)
                .body(taskJson)
                .when()
                .post(API_ROOT + TICKET + "/2001/task/99999")
                .then()
                .statusCode(404); // Assert the response status
    }

    @Test
    @Transactional
    public void cannotCreateTaskWithNullDescription() {
        // JSON payload with null description
        String taskJson = """
            {
                "description": null
            }
        """;

        // Send POST request and validate response
        given()
                .contentType(ContentType.JSON)
                .body(taskJson)
                .when()
                .post(API_ROOT + TICKET + "/2001/task/3001")
                .then()
                .statusCode(400); // Assert the response status
    }

    //==================== Tests for PUT /ticket/{ticketId}/task/{taskId}/complete endpoint====================

    @Test
    @Transactional
    public void canMarkTaskAsComplete() {
        // Send PUT request and validate response
        given()
                .contentType(ContentType.JSON)
                .when()
                .put(API_ROOT + TICKET + "/2001/task/3001/complete")
                .then()
                .statusCode(204); // Assert the response status
    }

    @Test
    @Transactional
    public void cannotMarkNonExistentTaskAsComplete() {
        // Send PUT request and validate response
        given()
                .contentType(ContentType.JSON)
                .when()
                .put(API_ROOT + TICKET + "/2001/task/99999/complete")
                .then()
                .statusCode(404); // Assert the response status //Task not found
    }

    @Test
    @Transactional
    public void cannotMarkTaskAsCompleteForNonExistentTicket() {
        // Send PUT request and validate response
        given()
                .contentType(ContentType.JSON)
                .when()
                .put(API_ROOT + TICKET + "/99999/task/3001/complete")
                .then()
                .statusCode(404); // Assert the response status //Ticket not found
    }

    //==================== Tests for PUT /ticket/{ticketId}/close endpoint====================

    @Test
    @Transactional
    public void canCloseTicket() {
        //Close Tasks from Ticket 1
        given()
                .contentType(ContentType.JSON)
                .when()
                .put(API_ROOT + TICKET + "/2001/task/3001/complete")
                .then()
                .statusCode(204); // Assert the response status
        given()
                .contentType(ContentType.JSON)
                .when()
                .put(API_ROOT + TICKET + "/2001/task/3002/complete")
                .then()
                .statusCode(204); // Assert the response status
        given()
                .contentType(ContentType.JSON)
                .when()
                .put(API_ROOT + TICKET + "/2001/task/3003/complete")
                .then()
                .statusCode(204); // Assert the response status

        //Now that all tasks are closed ticket should be able to close
        // Send PUT request and validate response
        given()
                .contentType(ContentType.JSON)
                .when()
                .put(API_ROOT + TICKET + "/2001/close")
                .then()
                .statusCode(204); // Assert the response status
    }

    @Test
    @Transactional
    public void cannotCloseTicketWithOpenTasks() {
        // Send PUT request and validate response
        given()
                .contentType(ContentType.JSON)
                .when()
                .put(API_ROOT + TICKET + "/2001/close")
                .then()
                .statusCode(400); // Assert the response status
    }

    @Test
    @Transactional
    public void cannotCloseAlreadyClosedTicket() {
        // Send PUT request and validate response
        given()
                .contentType(ContentType.JSON)
                .when()
                .put(API_ROOT + TICKET + "/2002/close")
                .then()
                .statusCode(400); // Assert the response status
    }

    @Test
    @Transactional
    public void cannotCloseNonExistentTicket() {
        // Send PUT request and validate response
        given()
                .contentType(ContentType.JSON)
                .when()
                .put(API_ROOT + TICKET + "/99999/close")
                .then()
                .statusCode(404); // Assert the response status //Ticket not found
    }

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

    //Tests for DELETE /{ticketId}

    @Test
    @Transactional
    public void canDeleteTicket() {
        // Send DELETE request and validate response
        given()
                .when()
                .delete(API_ROOT + TICKET + "/2001")
                .then()
                .statusCode(204); // Assert the response status
    }

    @Test
    @Transactional
    public void cannotDeleteNonExistentTicket() {
        // Send DELETE request and validate response
        given()
                .when()
                .delete(API_ROOT + TICKET + "/99999")
                .then()
                .statusCode(404) // Assert the response status
                .body(equalTo("Ticket with id 99999 does not exist.")); // Assert the response body
    }

    @Test
    @Transactional
    public void cannotDeleteTicketWithInvalidId() {
        // Send DELETE request and validate response
        given()
                .when()
                .delete(API_ROOT + TICKET + "/-1")
                .then()
                .statusCode(400) // Assert the response status
                .body(equalTo("The ticket id is invalid.")); // Assert the response body
    }

    // Tests for /engineer/{engineerId}/performance
    @Test
    public void canGetPerformanceWithValidId() {
        given()
                .when()
                .get(API_ROOT + TICKET + "/engineer/10005/performance")
                .then()
                .statusCode(200);
    }

    @Test
    public void cannotGetPerformanceWithNoSolvedTickets() {
        given()
                .when()
                .get(API_ROOT + TICKET + "/engineer/10004/performance")
                .then()
                .statusCode(404);
    }

    // Tests for /openTickets/{custId}
    @Test
    public void canDeleteOpenTicketsOfCustomer() {
        given()
                .when()
                .delete(API_ROOT + TICKET + "/openTickets/10003")
                .then()
                .statusCode(204);
    }

    // Tests for /unassignOpenTickets/{engId}
    @Test
    public void canUnassignOpenTicketsOfEngineer() {
        given()
                .when()
                .put(API_ROOT + TICKET + "/unassignOpenTickets/10005")
                .then()
                .statusCode(204);

        // Verify un-assignment in the one open ticket (cannot be found with 'get open tickets')
        var open = _ticketRepo.getOpenTicketsByEngineer(10005);
        Assertions.assertEquals(0,open.size());
    }
}