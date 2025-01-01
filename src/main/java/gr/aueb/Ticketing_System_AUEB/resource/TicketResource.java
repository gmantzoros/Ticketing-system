package gr.aueb.Ticketing_System_AUEB.resource;

import gr.aueb.Ticketing_System_AUEB.domain.Customer;
import gr.aueb.Ticketing_System_AUEB.domain.SoftwareSystem;
import gr.aueb.Ticketing_System_AUEB.domain.Ticket;
import gr.aueb.Ticketing_System_AUEB.persistence.SoftwareSystemRepository;
import gr.aueb.Ticketing_System_AUEB.persistence.TicketRepository;
import gr.aueb.Ticketing_System_AUEB.persistence.UserRepository;
import gr.aueb.Ticketing_System_AUEB.representation.TicketMapper;
import gr.aueb.Ticketing_System_AUEB.representation.TicketRepresentation;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.json.bind.annotation.JsonbProperty;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

import java.time.LocalDateTime;

@Path("/ticket")
@RequestScoped
public class TicketResource {

    @Inject
    TicketRepository _ticketRepo;

    @Inject
    SoftwareSystemRepository _softwareSystemRepo;

    @Inject
    UserRepository _userRepo;

    @Inject
    TicketMapper _ticketMapper;

    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Transactional
    public Response createTicket(TicketRepresentation ticketRepr) {
        if (ticketRepr == null || ticketRepr.description == null || ticketRepr.softwareSystem == null) {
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
        ticket.setEngineer(null); //Ticket initializes with no engineer assigned

        _ticketRepo.persist(ticket);
        return Response.status(201).entity("Ticket created successfully.").build();
    }






}