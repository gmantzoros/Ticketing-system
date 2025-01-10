package gr.aueb.Ticketing_System_AUEB.resource;

import gr.aueb.Ticketing_System_AUEB.domain.*;
import gr.aueb.Ticketing_System_AUEB.persistence.SoftwareSystemRepository;
import gr.aueb.Ticketing_System_AUEB.persistence.TicketRepository;
import gr.aueb.Ticketing_System_AUEB.persistence.UserRepository;
import gr.aueb.Ticketing_System_AUEB.representation.*;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.json.bind.annotation.JsonbProperty;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Path("/ticket")
@RequestScoped
public class TicketResource {

    @Inject
    TicketRepository _ticketRepo;

    @Inject
    TicketMapper _ticketMapper;

    @Inject
    SoftwareSystemRepository _softwareSystemRepo;

    @Inject
    UserRepository _userRepo;

    @Inject
    TaskMapper _taskMapper;

    @Inject
    DiscussionMessageMapper _DiscussionMessageMapper;

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Transactional
    public Response createTicket(TicketRepresentation ticketRepr) {

        if(ticketRepr == null){
            return Response.status(400).entity("The representation object isnull.").build();
        }

        if (ticketRepr.description == null || ticketRepr.softwareSystem == null) {
            return Response.status(400).entity("The description or the softwareSystem is null.").build();
        }

        //Find the software system
        SoftwareSystem softwareSystem = _softwareSystemRepo.findById(ticketRepr.softwareSystem.id);
        if (softwareSystem == null) {
            return Response.status(404).entity("The specified softwareSystem does not exist.").build();
        }

        //Find the customer
        Customer customer = _userRepo.findCustomerByUserName(ticketRepr.customer);
        if (customer == null) {
            return Response.status(404).entity("The specified customer does not exist.").build();
        }

        Ticket ticket = _ticketMapper.toEntity(ticketRepr);
        ticket.setSoftwareSystem(softwareSystem);
        ticket.setDescription(ticketRepr.description);
        ticket.setCreatedTime(LocalDateTime.now());
        ticket.setOpen(true);
        ticket.setCustomer(customer);
        //Find suitable Engineer From Admin
        Engineer suitableEngineer = Admin.findSuitableEngineer(ticket);
        ticket.setEngineer(suitableEngineer); //Assign suitable Engineer

        _ticketRepo.persist(ticket);
        return Response.status(201).entity("Ticket created successfully.").build();
    }

    @PUT
    @Path("/{id}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Transactional
    public Response updateTicketDescription(@PathParam("id") Integer id, TicketRepresentation ticketRepr) {
        if(ticketRepr == null){
            return Response.status(400).entity("The representation object isnull.").build();
        }

        if (ticketRepr.description == null) {
            return Response.status(400).entity("The description is null.").build();
        }

        Ticket ticket = _ticketRepo.findById(id);
        if (ticket == null) {
            return Response.status(404).entity("Ticket with id " + id + " does not exist.").build();
        }

        ticket.setDescription(ticketRepr.description);
        _ticketRepo.persist(ticket);

        return Response.status(204).build();
    }

    @GET
    @Path("/{ticketId}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getTicketById(@PathParam("ticketId") Integer ticketId) {
        Ticket ticket = _ticketRepo.findById(ticketId);
        if (ticket == null) {
            return Response.status(404).entity("Ticket with id " + ticketId + " does not exist.").build();
        }

        TicketRepresentation ticketRepr = _ticketMapper.toRepresentation(ticket);
        return Response.status(200).entity(ticketRepr).build();
    }

    @GET
    @Path("/customer/{customerId}/open")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getOpenTicketsByCustomerId(@PathParam("customerId") Integer customerId) {
        Customer customer = (Customer) _userRepo.findById(customerId);
        if (customer == null) {
            return Response.status(404).entity("Customer with id " + customerId + " does not exist.").build();
        }

        List<Ticket> openTickets = _ticketRepo.getOpenTicketsByCustomer(customerId);
        List<TicketRepresentation> openTicketReprs = openTickets.stream()
                .map(_ticketMapper::toRepresentation)
                .collect(Collectors.toList());

        return Response.status(200).entity(openTicketReprs).build();
    }

    @GET
    @Path("/customer/{customerId}/closed")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getClosedTicketsByCustomerId(@PathParam("customerId") Integer customerId) {
        Customer customer = (Customer) _userRepo.findById(customerId);
        if (customer == null) {
            return Response.status(404).entity("Customer with id " + customerId + " does not exist.").build();
        }

        List<Ticket> closedTickets = _ticketRepo.getClosedTicketsByCustomer(customerId);
        List<TicketRepresentation> closedTicketReprs = closedTickets.stream()
                .map(_ticketMapper::toRepresentation)
                .collect(Collectors.toList());

        return Response.status(200).entity(closedTicketReprs).build();
    }

    @GET
    @Path("/engineer/{engineerId}/open")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getOpenTicketsByEngineerId(@PathParam("engineerId") Integer engineerId) {
        Engineer engineer = (Engineer) _userRepo.findById(engineerId);
        if (engineer == null) {
            return Response.status(404).entity("Engineer with id " + engineerId + " does not exist.").build();
        }

        List<Ticket> openTickets = _ticketRepo.getOpenTicketsByEngineer(engineerId);
        List<TicketRepresentation> openTicketReprs = openTickets.stream()
                .map(_ticketMapper::toRepresentation)
                .collect(Collectors.toList());

        return Response.status(200).entity(openTicketReprs).build();
    }

    @GET
    @Path("/engineer/{engineerId}/closed")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getClosedTicketsByEngineerId(@PathParam("engineerId") Integer engineerId) {
        Engineer engineer = (Engineer) _userRepo.findById(engineerId);
        if (engineer == null) {
            return Response.status(404).entity("Engineer with id " + engineerId + " does not exist.").build();
        }

        List<Ticket> closedTickets = _ticketRepo.getClosedTicketsByEngineer(engineerId);
        List<TicketRepresentation> closedTicketReprs = closedTickets.stream()
                .map(_ticketMapper::toRepresentation)
                .collect(Collectors.toList());

        return Response.status(200).entity(closedTicketReprs).build();
    }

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

        Ticket ticket = _ticketRepo.findById(ticketId);
        if (ticket == null) {
            return Response.status(404).entity("Ticket with id " + ticketId + " does not exist.").build();
        }

        if (ticket.getOpen()) {
            return Response.status(400).entity("Cannot submit a review for an open ticket.").build();
        }

        if(ticket.getReviewScore() != null){
            return Response.status(400).entity("Cannot submit a review for a ticket that has already been reviewed.").build();
        }

        ticket.setReviewScore(ticketRepr.reviewScore);
        _ticketRepo.persist(ticket);

        return Response.status(204).build();
    }

    @GET
    @Path("/{ticketId}/task")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getTasksByTicketId(@PathParam("ticketId") Integer ticketId) {
        Ticket ticket = _ticketRepo.findById(ticketId);
        if (ticket == null) {
            return Response.status(404).entity("Ticket with id " + ticketId + " does not exist.").build();
        }

        List<Task> tasks = _ticketRepo.getTasksByTicket(ticketId);
        List<TaskRepresentation> taskReprs = tasks.stream()
                .map(_taskMapper::toRepresentation)
                .collect(Collectors.toList());

        return Response.status(200).entity(taskReprs).build();
    }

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

        // Fetch the ticket
        Ticket ticket = _ticketRepo.findById(ticketId);
        if (ticket == null) {
            return Response.status(404).entity("Ticket with id " + ticketId + " does not exist.").build();
        }

        // Create the task
        Task task = new Task();
        task.setDescription(taskRepr.description);
        task.setCompleted(false);

        // Handle optional prerequisiteTaskId
        Integer prerequisiteId = null;
        if (!prerequisiteTaskId.equals("null")) {
            prerequisiteId = Integer.parseInt(prerequisiteTaskId);
        }

        // Check that the prequisiteTaskId matches a task in the ticket
        if (prerequisiteId != null) {
            List<Task> tasks = _ticketRepo.getTasksByTicket(ticketId);
            Integer finalPrerequisiteId = prerequisiteId;
            if (tasks.stream().noneMatch(t -> t.getId().equals(finalPrerequisiteId))) {
                return Response.status(404).entity("Task with id " + prerequisiteId + " does not exist in the ticket.").build();
            }
        }

        // Add task to the ticket
        _ticketRepo.addTaskToTicket(ticketId, task, prerequisiteId);

        return Response.status(201).entity("Task created successfully.").build();
    }

    @PUT
    @Path("/{ticketId}/task/{taskId}/complete")
    @Produces(MediaType.APPLICATION_JSON)
    @Transactional
    public Response markTaskAsComplete(@PathParam("ticketId") Integer ticketId, @PathParam("taskId") Integer taskId) {
        //Check that the ticket exist
        Ticket ticket = _ticketRepo.findById(ticketId);
        if (ticket == null) {
            return Response.status(404).entity("Ticket with id " + ticketId + " does not exist.").build();
        }

        try {
            _ticketRepo.markTaskAsComplete(ticketId, taskId);
            return Response.status(204).build();
        } catch (IllegalArgumentException e) { //Task not Found
            return Response.status(404).entity(e.getMessage()).build();
        } catch (IllegalStateException e) { //Prerequisite tasks are not completed
            return Response.status(400).entity(e.getMessage()).build();
        }
    }

    @PUT
    @Path("/{ticketId}/close")
    @Produces(MediaType.APPLICATION_JSON)
    @Transactional
    public Response closeTicket(@PathParam("ticketId") Integer ticketId) {
        //Check that the ticket exist
        Ticket ticket = _ticketRepo.findById(ticketId);
        if (ticket == null) {
            return Response.status(404).entity("Ticket with id " + ticketId + " does not exist.").build();
        }

        try {
            _ticketRepo.closeTicket(ticketId);
            return Response.status(204).build();
        } catch (IllegalStateException e) {
            return Response.status(400).entity(e.getMessage()).build(); //All tasks must be completed before closing the ticket
        }
    }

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
        Ticket ticket = _ticketRepo.findById(ticketId);
        if (ticket == null) {
            return Response.status(404).entity("Ticket with id " + ticketId + " does not exist.").build();
        }

        // Check that the user exists
        User user = _userRepo.findById(userId);
        if (user == null) {
            return Response.status(404).entity("User with id " + userId + " does not exist.").build();
        }

        // Add the message to the ticket
        _ticketRepo.addMessageToTicket(ticketId, user, dmRepr.content);

        return Response.status(201).entity("Message added successfully.").build();
    }

    @GET
    @Path("/{ticketId}/discussion")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getTicketDiscussion(@PathParam("ticketId") Integer ticketId) {
        // Check that the ticket exists
        Ticket ticket = _ticketRepo.findById(ticketId);
        if (ticket == null) {
            return Response.status(404).entity("Ticket with id " + ticketId + " does not exist.").build();
        }

        // Retrieve discussion messages
        List<DiscussionMessage> discussionMessages = _ticketRepo.getDiscussionMessagesByTicket(ticketId);
        List<DiscussionMessageRepresentation> messageReprs = discussionMessages.stream()
                .map(_DiscussionMessageMapper::toRepresentation)
                .collect(Collectors.toList());

        return Response.status(200).entity(messageReprs).build();
    }

    @DELETE
    @Path("/{ticketId}")
    @Transactional
    public Response deleteTicket(@PathParam("ticketId") Integer ticketId) {
        //If the id is <0 then return bad request
        if (ticketId <= 0) {
            return Response.status(400).entity("The ticket id is invalid.").build();
        }
        Ticket ticket = _ticketRepo.findById(ticketId);
        if (ticket == null) {
            return Response.status(404).entity("Ticket with id " + ticketId + " does not exist.").build();
        }

        _ticketRepo.deleteTicketById(ticketId);
        return Response.status(204).build();
    }
}