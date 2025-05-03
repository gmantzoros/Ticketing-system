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
        List<DiscussionMessage> discussionMessagesList = _ticketService.getDiscussionMessagesByTicket(ticketId);

        // Change to representation and return
        var discussionMessagesReprList = _DiscussionMessageMapper.toRepresentationList(discussionMessagesList);
        return Response.status(200).entity(discussionMessagesReprList).build();
    }
}
