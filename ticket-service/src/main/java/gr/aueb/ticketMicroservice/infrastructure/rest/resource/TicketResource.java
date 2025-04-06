package gr.aueb.ticketMicroservice.infrastructure.rest.resource;

import gr.aueb.ticketMicroservice.infrastructure.rest.representation.DiscussionMessageMapper;
import gr.aueb.ticketMicroservice.infrastructure.rest.representation.TaskMapper;
import gr.aueb.ticketMicroservice.service.TicketServiceImpl;
import gr.aueb.ticketMicroservice.domain.DiscussionMessage;
import gr.aueb.ticketMicroservice.domain.Task;
import gr.aueb.ticketMicroservice.domain.Ticket;
import gr.aueb.ticketMicroservice.infrastructure.rest.representation.DiscussionMessageRepresentation;
import gr.aueb.ticketMicroservice.infrastructure.rest.representation.TaskRepresentation;
import gr.aueb.ticketMicroservice.infrastructure.rest.representation.TicketMapper;
import gr.aueb.ticketMicroservice.infrastructure.rest.representation.TicketRepresentation;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import util.CallServiceResult;

import java.util.List;
import java.util.stream.Collectors;

@Path("/ticket")
@RequestScoped
public class TicketResource {

    @Inject
    private TicketServiceImpl _ticketService;

    @Inject
    private TicketMapper _ticketMapper;

    @Inject
    private TaskMapper _taskMapper;

    @Inject
    private DiscussionMessageMapper _DiscussionMessageMapper;

    //=========================== GET TICKET ===================================================

    /**
     * Retrieves all tickets.
     * @return Response containing a list of all tickets.
     */
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getAllTickets() {
        List<Ticket> tickets = _ticketService.getTickets();
        List<TicketRepresentation> ticketReprs = tickets.stream()
                .map(_ticketMapper::toRepresentation)
                .collect(Collectors.toList());
        return Response.status(200).entity(ticketReprs).build();
    }

    /**
     * Retrieves a ticket by ID.
     * @param ticketId The ID of the ticket.
     * @return Response containing the ticket details.
     */
    @GET
    @Path("/{ticketId}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getTicketById(@PathParam("ticketId") Integer ticketId) {
        Ticket ticket = _ticketService.findTicketById(ticketId);
        if (ticket == null) {
            return Response.status(404).entity("Ticket with id " + ticketId + " does not exist.").build();
        }

        TicketRepresentation ticketRepr = _ticketMapper.toRepresentation(ticket);
        return Response.status(200).entity(ticketRepr).build();
    }

    /**
     * Retrieves all open tickets for a specific customer.
     *
     * @param customerId The ID of the customer.
     * @return A JSON response containing the list of open tickets if found,
     *         or a 404 error response if the customer does not exist.
     */
    @GET
    @Path("/customer/{customerId}/open")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getOpenTicketsByCustomerId(@PathParam("customerId") Integer customerId) {

        //Check if the customer exists
        var callResult = _ticketService.evaluateCustomerId(customerId);
        if( callResult == CallServiceResult.FAILURE){
            return Response.status(404).entity("The provided customerId does not exist.").build();
        }
        if( callResult == CallServiceResult.TIMEOUT){
            return Response.status(504).entity("User Microservice timed out.").build();
        }

        // Get open tickets for requested customer
        List<Ticket> openTickets = _ticketService.getOpenTicketsByCustomer(customerId);
        if(openTickets.isEmpty()) return Response.status(404).entity("No open tickets found for customer").build();

        // Return the ticket list representation
        List<TicketRepresentation> openTicketReprs = openTickets.stream()
                .map(_ticketMapper::toRepresentation)
                .collect(Collectors.toList());
        return Response.status(200).entity(openTicketReprs).build();
    }

    /**
     * Retrieves all closed tickets for a specific customer.
     *
     * @param customerId The ID of the customer.
     * @return A JSON response containing the list of closed tickets if found,
     *         or a 404 error response if the customer does not exist.
     */
    @GET
    @Path("/customer/{customerId}/closed")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getClosedTicketsByCustomerId(@PathParam("customerId") Integer customerId) {

        // Get closed tickets for requested customer
        List<Ticket> closedTickets = _ticketService.getClosedTicketsByCustomer(customerId);
        if (closedTickets.isEmpty()) {
            return Response.status(404).entity("No closed tickets found for customer").build();
        }

        // Return the ticket list representation
        List<TicketRepresentation> closedTicketReprs = closedTickets.stream()
                .map(_ticketMapper::toRepresentation)
                .collect(Collectors.toList());
        return Response.status(200).entity(closedTicketReprs).build();
    }

    /**
     * Retrieves all open tickets assigned to a specific engineer.
     *
     * @param engineerId The ID of the engineer.
     * @return A JSON response containing the list of open tickets if found,
     *         or a 404 error response if the engineer does not exist.
     */
    @GET
    @Path("/engineer/{engineerId}/open")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getOpenTicketsByEngineerId(@PathParam("engineerId") Integer engineerId) {

        //Check if the customer exists
        var callResult = _ticketService.evaluateEngineerId(engineerId);
        if( callResult == CallServiceResult.FAILURE){
            return Response.status(404).entity("The provided engineerId does not exist.").build();
        }
        if( callResult == CallServiceResult.TIMEOUT){
            return Response.status(504).entity("User Microservice timed out.").build();
        }

        // Get open tickets for requested engineer
        List<Ticket> openTickets = _ticketService.getOpenTicketsByEngineer(engineerId);
        if (openTickets.isEmpty()) {
            return Response.status(404).entity("No open tickets found for this engineerId.").build();
        }

        // Return the ticket list representation
        List<TicketRepresentation> openTicketReprs = openTickets.stream()
                .map(_ticketMapper::toRepresentation)
                .collect(Collectors.toList());
        return Response.status(200).entity(openTicketReprs).build();
    }

    /**
     * Retrieves all closed tickets assigned to a specific engineer.
     *
     * @param engineerId The ID of the engineer.
     * @return A JSON response containing the list of closed tickets if found,
     *         or a 404 error response if the engineer does not exist.
     */
    @GET
    @Path("/engineer/{engineerId}/closed")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getClosedTicketsByEngineerId(@PathParam("engineerId") Integer engineerId) {

        // Get closed tickets for requested engineer
        List<Ticket> closedTickets = _ticketService.getClosedTicketsByEngineer(engineerId);
        if (closedTickets.isEmpty()) {
            return Response.status(404).entity("Tickets with Engineer ID: " + engineerId + " do not exist.").build();
        }

        // Return the ticket list representation
        List<TicketRepresentation> closedTicketReprs = closedTickets.stream()
                .map(_ticketMapper::toRepresentation)
                .collect(Collectors.toList());

        return Response.status(200).entity(closedTicketReprs).build();
    }

    //=========================== CREATE & UPDATE TICKET ===================================================

    /**
     * Creates a new ticket.
     * @param ticketRepr The ticket representation containing necessary details.
     * @return Response indicating success or failure.
     */
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Transactional
    public Response createTicket(TicketRepresentation ticketRepr) {

        // Check that the representation object is valid
        if(ticketRepr == null){
            return Response.status(400).entity("The representation object isnull.").build();
        }

        if (ticketRepr.description == null) {
            return Response.status(400).entity("The description is null.").build();
        }

        if (ticketRepr.softwareSystemId == null) {
            return Response.status(400).entity("The softwareSystemId is null.").build();
        }

        if (ticketRepr.customerId == null) {
            return Response.status(400).entity("The customerId is null.").build();
        }

        //Note: Engineer id must be null because it's not yet assigned

        // Extract required values from representation
        Ticket ticket = _ticketMapper.toEntity(ticketRepr);
        var softSysId= ticketRepr.softwareSystemId;
        var customerId = ticketRepr.customerId;

        // Check that the given ids are valid
        var callResult1 = _ticketService.evaluateSoftSysId(softSysId);
        if( callResult1 == CallServiceResult.FAILURE){
            return Response.status(400).entity("The provided softwareSystemId does not exist.").build();
        }
        if( callResult1 == CallServiceResult.TIMEOUT){
            return Response.status(504).entity("Software System Microservice timed out.").build();
        }

        var callResult2 = _ticketService.evaluateCustomerId(customerId);
        if( callResult2 == CallServiceResult.FAILURE){
            return Response.status(400).entity("The provided customerId does not exist.").build();
        }
        if( callResult2 == CallServiceResult.TIMEOUT){
            return Response.status(504).entity("User Microservice timed out.").build();
        }

        //Find the suitable engineer and update the ticket engineer field
        ticket.setEngineerId(_ticketService.findSuitableEngineer(ticket.getSoftwareSystemId()));

        //Persist the ticket into the db
        _ticketService.persistTicket(ticket);

        return Response.status(201).entity("Ticket created successfully.").build();
    }

    /**
     * Assign an engineer to a ticket
     * @param ticketId The requested ticket id
     * @return The response
     */
    @PUT
    @Path("/{id}/assign")
    @Transactional
    public Response assignEngineerToTicket(@PathParam("id") Integer ticketId) {
        //Assign the ticket
        var didItAssign = _ticketService.assignEngineerToTicket(ticketId);
        if(! didItAssign){
            return Response.status(400).entity("Could not assign an engineer").build();
        }
        return Response.status(204).build();
    }

    /**
     * Updates the description of a ticket.
     * @param id The ID of the ticket.
     * @param ticketRepr The updated ticket representation.
     * @return Response indicating success or failure.
     */
    @PUT
    @Path("/{id}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Transactional
    public Response updateTicketDescription(@PathParam("id") Integer id, TicketRepresentation ticketRepr) {
        if(ticketRepr == null){
            return Response.status(400).entity("The representation object is null.").build();
        }

        if (ticketRepr.description == null) {
            return Response.status(400).entity("The description is null.").build();
        }

        //Update the ticket description
        var didItUpdate = _ticketService.updateTicketDescription(id, ticketRepr.description);
        if(! didItUpdate){
            return Response.status(404).entity("Ticket with id " + id + " does not exist.").build();
        }
        return Response.status(204).build();
    }

    /**
     * Submits a review score for a specific ticket.
     *
     * @param ticketId   The ID of the ticket to be reviewed.
     * @param ticketRepr The representation containing the review score.
     * @return A response indicating success or failure:
     *         - 204 No Content if the review is successfully submitted.
     *         - 400 Bad Request if the request is invalid (e.g., null review, ticket still open, or already reviewed).
     *         - 404 Not Found if the ticket does not exist.
     */
    @POST
    @Path("/{ticketId}/review")
    @Consumes(MediaType.APPLICATION_JSON)
    @Transactional
    public Response submitTicketReview(@PathParam("ticketId") Integer ticketId, TicketRepresentation ticketRepr) {
        if (ticketRepr == null) {
            return Response.status(400).entity("The ticket representation is null.").build();
        }

        if (ticketRepr.reviewScore == null) {
            return Response.status(400).entity("The rating is null.").build();
        }

        Ticket ticket = _ticketService.findTicketById(ticketId);
        if (ticket == null) {
            return Response.status(404).entity("Ticket with id " + ticketId + " does not exist.").build();
        }

        if (ticket.getOpen()) {
            return Response.status(400).entity("Cannot submit a review for an open ticket.").build();
        }

        if(ticket.getReviewScore() != null){
            return Response.status(400).entity("Cannot submit a review for a ticket that has already been reviewed.").build();
        }

        //Submit the review
        _ticketService.submitReview(ticketId ,ticketRepr.reviewScore);

        return Response.status(204).build();
    }

    /**
     * Closes a ticket.
     * @param ticketId The ID of the ticket.
     * @return Response indicating success or failure.
     */
    @PUT
    @Path("/{ticketId}/close")
    @Produces(MediaType.APPLICATION_JSON)
    @Transactional
    public Response closeTicket(@PathParam("ticketId") Integer ticketId) {
        //Check that the ticket exist
        Ticket ticket = _ticketService.findTicketById(ticketId);
        if (ticket == null) {
            return Response.status(404).entity("Ticket with id " + ticketId + " does not exist.").build();
        }

        try {
            _ticketService.closeTicket(ticketId);
            return Response.status(204).build();
        } catch (IllegalStateException e) {
            return Response.status(400).entity(e.getMessage()).build(); //All tasks must be completed before closing the ticket
        }
    }

    /**
     * Retrieves the performance of a specific engineer based on their closed tickets.
     *
     * @param engineerId The ID of the engineer.
     */
    @GET
    @Path("/engineer/{engineerId}/performance")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getPerformanceByEngineerId(@PathParam("engineerId") Integer engineerId) {

        var performanceRepresentation = _ticketService.getPerformance(engineerId);
        if(performanceRepresentation.solvedTickets==0){
            return Response.status(404).build();
        }
        return Response.status(200).entity(performanceRepresentation).build();
    }

    //=========================== TASK ENDPOINTS ===================================================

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

    //=========================== DM ENDPOINTS ===================================================

    /**
     * Adds a message to a ticket's discussion.
     *
     * @param ticketId The ID of the ticket.
     * @param userId The ID of the user adding the message.
     * @param dmRepr The message representation containing the content.
     * @return A response indicating success (201) or failure (400 if content is empty, 404 if ticket or user does not exist).
     */
    @POST
    @Path("/{ticketId}/message/{userId}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @Transactional
    public Response addMessageToTicket(@PathParam("ticketId") Integer ticketId, @PathParam("userId") Integer userId, DiscussionMessageRepresentation dmRepr) {
        if (dmRepr == null || dmRepr.content == null || dmRepr.content.isEmpty()) {
            return Response.status(400).entity("The message content is null or empty.").build();
        }

        // Check that the ticket exists
        Ticket ticket = _ticketService.findTicketById(ticketId);
        if (ticket == null) {
            return Response.status(404).entity("Ticket with id " + ticketId + " does not exist.").build();
        }

        // Try to add the message to the ticket
        var addedSuccessfully = _ticketService.addMessageToTicket(ticketId, userId, dmRepr.content);
        if(! addedSuccessfully) return Response.status(404).entity("User with id " + userId + " does not exist.").build();
        return Response.status(201).entity("Message added successfully.").build();
    }

    /**
     * Retrieves the discussion messages for a given ticket.
     *
     * @param ticketId The ID of the ticket.
     * @return A response containing a list of discussion messages (200) or an error (404 if ticket does not exist).
     */
    @GET
    @Path("/{ticketId}/discussion")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getTicketDiscussion(@PathParam("ticketId") Integer ticketId) {
        // Check that the ticket exists
        Ticket ticket = _ticketService.findTicketById(ticketId);
        if (ticket == null) {
            return Response.status(404).entity("Ticket with id " + ticketId + " does not exist.").build();
        }

        // Retrieve discussion messages
        List<DiscussionMessage> discussionMessages = _ticketService.getDiscussionMessagesByTicket(ticketId);
        List<DiscussionMessageRepresentation> messageReprs = discussionMessages.stream()
                .map(_DiscussionMessageMapper::toRepresentation)
                .collect(Collectors.toList());

        return Response.status(200).entity(messageReprs).build();
    }

    //=========================== TICKET DELETIONS ENDPOINTS ===================================================
    /**
     * Deletes a ticket by its ID.
     *
     * @param ticketId The ID of the ticket to delete.
     * @return A response indicating success (204) or failure (400 if ID is invalid, 404 if ticket does not exist).
     */
    @DELETE
    @Path("/{ticketId}")
    @Transactional
    public Response deleteTicket(@PathParam("ticketId") Integer ticketId) {
        //If the id is <0 then return bad request
        if (ticketId <= 0) {
            return Response.status(400).entity("The ticket id is invalid.").build();
        }
        Ticket ticket = _ticketService.findTicketById(ticketId);
        if (ticket == null) {
            return Response.status(404).entity("Ticket with id " + ticketId + " does not exist.").build();
        }

        _ticketService.deleteTicketById(ticketId);
        return Response.status(204).build();
    }

    /**
     * Deletes the open tickets of a customer, if they exist
     * @param custId The ID of the reuested customer
     * @return A response
     */
    @DELETE
    @Path("/openTickets/{custId}")
    @Transactional
    public Response deleteOpenTicketsOfCustomer(@PathParam("custId") Integer custId) {
        //If the id is <0 then return bad request
        if (custId <= 0) {
            return Response.status(400).entity("The customer id is invalid.").build();
        }

        // Delete the open tickets of this customer (if they exist)
        _ticketService.deleteOpenTicketsOfCustomer(custId);
        return Response.status(204).build();
    }

    /**
     * Unassigns the open ticket of the engineer with the given id
     * @param engId The requested engineer id
     * @return a response
     */
    @PUT
    @Path("/unassignOpenTickets/{engId}")
    @Transactional
    public Response unassignOpenTicketsOfEngineer(@PathParam("engId") Integer engId){

        //Note: User microservice ensures a valid eng Id

        // Unassign the open tickets of this engineer (if they exist)
        _ticketService.unassignOpenTicketsOfEngineer(engId);
        return Response.status(204).build();
    }
}