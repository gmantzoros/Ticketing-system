package gr.aueb.ticketMicroservice.infrastructure.rest.resource;

import gr.aueb.ticketMicroservice.IntegrationBase;
import io.quarkus.test.junit.QuarkusTest;
import io.restassured.http.ContentType;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;

import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.Matchers.equalTo;

@QuarkusTest
public class TaskResourceTests extends IntegrationBase {

    public static String API_ROOT = "http://localhost:9092";
    public static final String TICKET = "/ticket";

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
}
