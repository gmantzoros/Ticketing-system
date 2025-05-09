package gr.aueb.ticketMicroservice.infrastructure.rest.resource;

import gr.aueb.ticketMicroservice.service.TicketServiceImpl;
import gr.aueb.ticketMicroservice.domain.Ticket;
import gr.aueb.ticketMicroservice.infrastructure.rest.representation.TicketMapper;
import gr.aueb.ticketMicroservice.infrastructure.rest.representation.TicketRepresentation;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.faulttolerance.exceptions.CircuitBreakerOpenException;
import org.eclipse.microprofile.faulttolerance.exceptions.TimeoutException;
import org.eclipse.microprofile.metrics.annotation.Timed;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponses;
import util.CallServiceResult;
import util.DelaySingleton;

import java.util.List;
import java.util.stream.Collectors;

@Path("/ticket")
@RequestScoped
public class TicketResource {

    @Inject
    private TicketServiceImpl _ticketService;

    @Inject
    private TicketMapper _ticketMapper;

    //=========================== GET TICKET ===================================================

    /**
     * Retrieves all tickets.
     * @return Response containing a list of all tickets.
     */
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(
            summary = "Get all tickets",
            description = "Retrieves a list of all support tickets in the system."
    )
    @APIResponse(
            responseCode = "200",
            description = "List of tickets retrieved successfully",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = TicketRepresentation.class)
            )
    )
    @Timed(name = "getAllTickets_time", description = "Time to retrieve all tickets.")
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
    @Operation(
            summary = "Get ticket by ID",
            description = "Retrieves a ticket based on its unique ID."
    )
    @APIResponses(value = {
            @APIResponse(
                    responseCode = "200",
                    description = "Ticket found",
                    content = @Content(schema = @Schema(implementation = TicketRepresentation.class))
            ),
            @APIResponse(responseCode = "404", description = "Ticket not found")
    })
    @Timed(name = "getTicketById_time", description = "Time to retrieve a ticket by ID.")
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
    @Operation(
            summary = "Get open tickets for customer",
            description = "Retrieves all open tickets associated with the specified customer ID."
    )
    @APIResponses(value = {
            @APIResponse(
                    responseCode = "200",
                    description = "List of open tickets",
                    content = @Content(schema = @Schema(implementation = TicketRepresentation.class))
            ),
            @APIResponse(responseCode = "404", description = "Customer not found or no open tickets"),
            @APIResponse(responseCode = "504", description = "Timeout when contacting user microservice")
    })
    @Timed(name = "getOpenTicketsByCustomerId_time", description = "Time to retrieve open tickets by customer ID.")
    public Response getOpenTicketsByCustomerId(@PathParam("customerId") Integer customerId) {

        //Check if the customer exists
        CallServiceResult callResult = null;
        try {
            callResult = _ticketService.evaluateCustomerId(customerId);
        }
        catch (TimeoutException e){
            return Response.status(504)
                    .entity("User microservice timed out").build();
        }
        catch (CircuitBreakerOpenException ex){
            return Response.status(504)
                    .entity("User microservice is temporarily down, circuit breaker open").build();
        }
        catch (ProcessingException pex){
            return Response.status(504)
                    .entity("Could not establish connection to user microservice").build();
        }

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
    @Operation(
            summary = "Get closed tickets for customer",
            description = "Retrieves all closed tickets associated with the specified customer ID."
    )
    @APIResponses(value = {
            @APIResponse(
                    responseCode = "200",
                    description = "List of closed tickets",
                    content = @Content(schema = @Schema(implementation = TicketRepresentation.class))
            ),
            @APIResponse(responseCode = "404", description = "No closed tickets found")
    })
    @Timed(name = "getClosedTicketsByCustomerId_time", description = "Time to retrieve closed tickets by customer ID.")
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
    @Operation(
            summary = "Get open tickets by engineer ID",
            description = "Retrieves all open tickets assigned to a specific engineer by ID."
    )
    @APIResponses(value = {
            @APIResponse(
                    responseCode = "200",
                    description = "List of open tickets for engineer",
                    content = @Content(schema = @Schema(implementation = TicketRepresentation.class))
            ),
            @APIResponse(responseCode = "404", description = "Engineer not found or no open tickets"),
            @APIResponse(responseCode = "504", description = "Timeout while contacting user microservice")
    })
    @Timed(name = "getOpenTicketsByEngineerId_time", description = "Time to retrieve open tickets by engineer ID.")
    public Response getOpenTicketsByEngineerId(@PathParam("engineerId") Integer engineerId) throws InterruptedException {

        //Check if the customer exists
        CallServiceResult callResult = null;
        try {
            callResult = _ticketService.evaluateEngineerId(engineerId);
        }
        catch (TimeoutException e){
            return Response.status(504)
                    .entity("User microservice timed out").build();
        }
        catch (CircuitBreakerOpenException ex){
            return Response.status(504)
                    .entity("User microservice is temporarily down, circuit breaker open").build();
        }
        catch (ProcessingException pex){
            return Response.status(504)
                    .entity("Could not establish connection to user microservice").build();
        }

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
    @Operation(
            summary = "Get closed tickets by engineer ID",
            description = "Retrieves all closed tickets assigned to a specific engineer by ID."
    )
    @APIResponses(value = {
            @APIResponse(
                    responseCode = "200",
                    description = "List of closed tickets for engineer",
                    content = @Content(schema = @Schema(implementation = TicketRepresentation.class))
            ),
            @APIResponse(responseCode = "404", description = "No closed tickets found for this engineer")
    })
    @Timed(name = "getClosedTicketsByEngineerId_time", description = "Time to retrieve closed tickets by engineer ID.")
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
    @Operation(
            summary = "Create a new ticket",
            description = "Creates a new ticket and assigns an engineer automatically if valid input is provided."
    )
    @APIResponses(value = {
            @APIResponse(
                    responseCode = "201",
                    description = "Ticket created successfully"
            ),
            @APIResponse(responseCode = "400", description = "Invalid request payload or entity references"),
            @APIResponse(responseCode = "504", description = "Timeout when calling external microservices")
    })
    @Transactional
    @Timed(name = "createTicket_time", description = "Time to create a new ticket.")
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
        CallServiceResult callResult1 = null;
        try {
            callResult1 = _ticketService.evaluateSoftSysId(softSysId);
        }
        catch (TimeoutException e){
            return Response.status(504)
                    .entity("Software System microservice timed out").build();
        }
        catch (CircuitBreakerOpenException ex){
            return Response.status(504)
                    .entity("Software System microservice is temporarily down, circuit breaker open").build();
        }
        catch (ProcessingException pex){
            return Response.status(504)
                    .entity("Could not establish connection to Software System microservice").build();
        }

        if( callResult1 == CallServiceResult.FAILURE){
            return Response.status(400).entity("The provided softwareSystemId does not exist.").build();
        }
        if( callResult1 == CallServiceResult.TIMEOUT){
            return Response.status(504).entity("Software System Microservice timed out.").build();
        }

        CallServiceResult callResult2 = null;
        try {
            callResult2 = _ticketService.evaluateCustomerId(customerId);
        }
        catch (TimeoutException e){
            return Response.status(504)
                    .entity("User microservice timed out").build();
        }
        catch (CircuitBreakerOpenException ex){
            return Response.status(504)
                    .entity("User microservice is temporarily down, circuit breaker open").build();
        }
        catch (ProcessingException pex){
            return Response.status(504)
                    .entity("Could not establish connection to user microservice").build();
        }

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
    @Operation(
            summary = "Assign an engineer to a ticket",
            description = "Assigns an engineer to an existing ticket if eligible."
    )
    @APIResponses(value = {
            @APIResponse(responseCode = "204", description = "Engineer successfully assigned"),
            @APIResponse(responseCode = "400", description = "Ticket could not be assigned")
    })
    @Transactional
    @Timed(name = "assignEngineerToTicket_time", description = "Time to assign an engineer to a ticket.")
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
    @Operation(
            summary = "Update ticket description",
            description = "Updates the description of an existing ticket."
    )
    @APIResponses(value = {
            @APIResponse(responseCode = "204", description = "Description updated successfully"),
            @APIResponse(responseCode = "400", description = "Invalid input"),
            @APIResponse(responseCode = "404", description = "Ticket not found")
    })
    @Transactional
    @Timed(name = "updateTicketDescription_time", description = "Time to update ticket description.")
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
    @Operation(
            summary = "Submit a review for a ticket",
            description = "Submits a rating for a ticket, only allowed if the ticket is closed and not already reviewed."
    )
    @APIResponses(value = {
            @APIResponse(responseCode = "204", description = "Review submitted successfully"),
            @APIResponse(responseCode = "400", description = "Invalid review or ticket not in a reviewable state"),
            @APIResponse(responseCode = "404", description = "Ticket not found")
    })
    @Transactional
    @Timed(name = "submitTicketReview_time", description = "Time to submit a ticket review.")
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
    @Operation(summary = "Close a ticket", description = "Closes the ticket if all its tasks are completed.")
    @APIResponses(value = {
            @APIResponse(responseCode = "204", description = "Ticket closed successfully."),
            @APIResponse(responseCode = "400", description = "Ticket cannot be closed because not all tasks are completed."),
            @APIResponse(responseCode = "404", description = "Ticket not found.")
    })
    @Transactional
    @Timed(name = "closeTicket_time", description = "Time to close a ticket.")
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
    @Operation(summary = "Get engineer performance", description = "Retrieves performance statistics for a given engineer based on closed tickets.")
    @APIResponses(value = {
            @APIResponse(responseCode = "200", description = "Performance data returned successfully."),
            @APIResponse(responseCode = "404", description = "No performance data found for this engineer.")
    })
    @Timed(name = "getPerformanceByEngineerId_time", description = "Time to retrieve performance by engineer ID.")
    public Response getPerformanceByEngineerId(@PathParam("engineerId") Integer engineerId) {

        var performanceRepresentation = _ticketService.getPerformance(engineerId);
        if(performanceRepresentation.solvedTickets==0){
            return Response.status(404).build();
        }
        return Response.status(200).entity(performanceRepresentation).build();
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
    @Operation(summary = "Delete a ticket", description = "Deletes a ticket by its ID.")
    @APIResponses(value = {
            @APIResponse(responseCode = "204", description = "Ticket deleted successfully."),
            @APIResponse(responseCode = "400", description = "Invalid ticket ID."),
            @APIResponse(responseCode = "404", description = "Ticket not found.")
    })
    @Timed(name = "deleteTicket_time", description = "Time to delete a ticket.")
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
    @Operation(summary = "Delete open tickets of customer", description = "Deletes all open tickets of a given customer.")
    @APIResponses(value = {
            @APIResponse(responseCode = "204", description = "Open tickets deleted successfully."),
            @APIResponse(responseCode = "400", description = "Invalid customer ID.")
    })
    @Timed(name = "deleteOpenTicketsByCustomerId_time", description = "Time to delete open tickets by customer ID.")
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
    @Operation(summary = "Unassign open tickets of engineer", description = "Unassigns open tickets currently assigned to the specified engineer.")
    @APIResponses(value = {
            @APIResponse(responseCode = "204", description = "Open tickets unassigned successfully.")
    })
    @Timed(name = "unassignOpenTicketsByEngineerId_time", description = "Time to unassign open tickets by engineer ID.")
    public Response unassignOpenTicketsOfEngineer(@PathParam("engId") Integer engId){

        //Note: User microservice ensures a valid eng Id

        // Unassign the open tickets of this engineer (if they exist)
        _ticketService.unassignOpenTicketsOfEngineer(engId);
        return Response.status(204).build();
    }
}