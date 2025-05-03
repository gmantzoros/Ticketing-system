package gr.aueb.ticketMicroservice.infrastructure.rest.resource;

import gr.aueb.ticketMicroservice.domain.DiscussionMessage;
import gr.aueb.ticketMicroservice.domain.Ticket;
import gr.aueb.ticketMicroservice.infrastructure.rest.representation.DiscussionMessageMapper;
import gr.aueb.ticketMicroservice.infrastructure.rest.representation.DiscussionMessageRepresentation;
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

@Path("/ticket")
@RequestScoped
public class DiscussionMessageResource {

    @Inject
    private TicketServiceImpl _ticketService;

    @Inject
    private DiscussionMessageMapper _DiscussionMessageMapper;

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
    @Operation(summary = "Add a message to a ticket's discussion", description = "Adds a discussion message from a user to the specified ticket.")
    @APIResponses(value = {
            @APIResponse(responseCode = "201", description = "Message added successfully."),
            @APIResponse(responseCode = "400", description = "The message content is null or empty."),
            @APIResponse(responseCode = "404", description = "Ticket or user not found.")
    })
    @Timed(name = "addMessageToTicket_time", description = "How long it takes to add a message to a ticket.")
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
    @Operation(summary = "Get discussion messages for a ticket", description = "Retrieves all discussion messages associated with the specified ticket.")
    @APIResponses(value = {
            @APIResponse(responseCode = "200",
                    description = "List of discussion messages retrieved successfully.",
                    content = @Content(
                            mediaType = "application/json",
                            schema = @Schema(implementation = DiscussionMessageRepresentation.class)
                    )),
            @APIResponse(responseCode = "404", description = "Ticket not found.")
    })
    @Timed(name = "getTicketDiscussion_time", description = "How long it takes to retrieve discussion messages.")
    public Response getTicketDiscussion(@PathParam("ticketId") Integer ticketId) {
        // Check that the ticket exists
        Ticket ticket = _ticketService.findTicketById(ticketId);
        if (ticket == null) {
            return Response.status(404).entity("Ticket with id " + ticketId + " does not exist.").build();
        }

        // Retrieve discussion messages
        List<DiscussionMessage> discussionMessagesList = _ticketService.getDiscussionMessagesByTicket(ticketId);

        // Change to representation and return
        var discussionMessagesReprList = _DiscussionMessageMapper.toRepresentationList(discussionMessagesList);
        return Response.status(200).entity(discussionMessagesReprList).build();
    }
}
