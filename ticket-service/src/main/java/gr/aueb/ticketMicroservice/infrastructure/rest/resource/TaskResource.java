package gr.aueb.ticketMicroservice.infrastructure.rest.resource;

import gr.aueb.ticketMicroservice.domain.Task;
import gr.aueb.ticketMicroservice.domain.Ticket;
import gr.aueb.ticketMicroservice.infrastructure.rest.representation.TaskMapper;
import gr.aueb.ticketMicroservice.infrastructure.rest.representation.TaskRepresentation;
import gr.aueb.ticketMicroservice.service.TicketServiceImpl;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.metrics.annotation.Counted;
import org.eclipse.microprofile.metrics.annotation.Timed;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponses;

import java.util.List;
import java.util.stream.Collectors;

@Path("/ticket")
@RequestScoped
public class TaskResource {

    @Inject
    private TicketServiceImpl _ticketService;

    @Inject
    private TaskMapper _taskMapper;

    /**
     * Retrieves the list of tasks associated with a specific ticket.
     *
     * @param ticketId The ID of the ticket for which tasks are requested.
     * @return A JSON response containing the list of tasks if the ticket exists,
     *         or a 404 error response if the ticket does not exist.
     */
    @GET
    @Path("/{ticketId}/task")
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(summary = "Get tasks for a ticket", description = "Retrieves the list of tasks associated with a specific ticket.")
    @APIResponses(value = {
            @APIResponse(responseCode = "200",
                    description = "List of tasks retrieved successfully.",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = TaskRepresentation.class)
                    )),
            @APIResponse(responseCode = "404", description = "Ticket not found.")
    })
    @Timed(name = "getTasksByTicket_time", description = "Time to retrieve tasks for a ticket.")
    public Response getTasksByTicketId(@PathParam("ticketId") Integer ticketId) {
        Ticket ticket = _ticketService.findTicketById(ticketId);
        if (ticket == null) {
            return Response.status(404).entity("Ticket with id " + ticketId + " does not exist.").build();
        }

        List<Task> tasks = _ticketService.getTasksByTicket(ticketId);
        List<TaskRepresentation> taskReprs = tasks.stream()
                .map(_taskMapper::toRepresentation)
                .collect(Collectors.toList());

        return Response.status(200).entity(taskReprs).build();
    }

    /**
     * Creates a new task for a ticket.
     *
     * @param ticketId The ID of the ticket.
     * @param prerequisiteTaskId The ID of a prerequisite task, or null if none.
     * @param taskRepr The task representation containing the description.
     * @return A response indicating success (201) or failure (400 if description is null, 404 if ticket or prerequisite task does not exist).
     */
    @POST
    @Path("/{ticketId}/task/{prerequisiteTaskId}") // If there is not prerequisiteId, have null value
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @Transactional
    @Operation(summary = "Create a new task for a ticket", description = "Creates a task under a specific ticket with an optional prerequisite task.")
    @APIResponses(value = {
            @APIResponse(responseCode = "201", description = "Task created successfully."),
            @APIResponse(responseCode = "400", description = "Task description is null."),
            @APIResponse(responseCode = "404", description = "Ticket or prerequisite task not found.")
    })
    @Timed(name = "createTaskForTicket_time", description = "Time to create a task for a ticket.")
    public Response createTaskForTicket(
            @PathParam("ticketId") Integer ticketId,
            @PathParam("prerequisiteTaskId") String prerequisiteTaskId, // String for optional handling
            TaskRepresentation taskRepr) {

        // Validate the task representation
        if (taskRepr == null || taskRepr.description == null) {
            return Response.status(400).entity("The task description is null.").build();
        }

        // Fetch and validate the ticket
        Ticket ticket = _ticketService.findTicketById(ticketId);
        if (ticket == null) {
            return Response.status(404).entity("Ticket with id " + ticketId + " does not exist.").build();
        }

        //Store the task description
        var taskDescription = taskRepr.description;

        //check if the task is added
        boolean didItAddTask = _ticketService.createNewTaskForTicket(ticketId, prerequisiteTaskId, taskDescription);

        //check if the prerequisiteTaskId is null
        if(! didItAddTask){
            return Response.status(404).entity("Task with id " + prerequisiteTaskId + " does not exist in the ticket.").build();
        }

        //if everything is ok return 201
        return Response.status(201).entity("Task created successfully.").build();
    }

    /**
     * Marks a task as complete.
     *
     * @param ticketId The ID of the ticket.
     * @param taskId The ID of the task to mark as complete.
     * @return A response indicating success (204) or failure (404 if task does not exist, 400 if prerequisites are not met).
     */
    @PUT
    @Path("/{ticketId}/task/{taskId}/complete")
    @Produces(MediaType.APPLICATION_JSON)
    @Transactional
    @Operation(summary = "Mark task as complete", description = "Marks a specific task under a ticket as completed, if all prerequisites are satisfied.")
    @APIResponses(value = {
            @APIResponse(responseCode = "204", description = "Task marked as complete."),
            @APIResponse(responseCode = "400", description = "Task cannot be completed because prerequisites are not satisfied."),
            @APIResponse(responseCode = "404", description = "Ticket or task not found.")
    })
    @Timed(name = "markTaskAsComplete_time", description = "Time to mark task as complete.")
    public Response markTaskAsComplete(@PathParam("ticketId") Integer ticketId, @PathParam("taskId") Integer taskId) {
        //Check that the ticket exist
        Ticket ticket = _ticketService.findTicketById(ticketId);
        if (ticket == null) {
            return Response.status(404).entity("Ticket with id " + ticketId + " does not exist.").build();
        }

        try {
            _ticketService.markTaskAsComplete(ticketId, taskId);
            return Response.status(204).build();
        } catch (IllegalArgumentException e) { //Task not Found
            return Response.status(404).entity(e.getMessage()).build();
        } catch (IllegalStateException e) { //Prerequisite tasks are not completed
            return Response.status(400).entity(e.getMessage()).build();
        }
    }
}
