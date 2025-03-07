package gr.aueb.Ticketing_System_AUEB.service;

import gr.aueb.Ticketing_System_AUEB.domain.*;
import gr.aueb.Ticketing_System_AUEB.persistence.TicketRepository;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.time.LocalDateTime;

@RequestScoped
public class TicketServiceImpl {

    //Inject the ticket repository
    @Inject
    TicketRepository _ticketRepo;

    //Fill with info and persist a new ticket
    @Transactional
    public void persistNewTicket(Ticket ticket, SoftwareSystem softSystem, String description, Customer customer){
        ticket.setSoftwareSystem(softSystem);
        ticket.setDescription(description);
        ticket.setCreatedTime(LocalDateTime.now());
        ticket.setOpen(true);
        ticket.setCustomer(customer);
        //Find suitable Engineer From Admin (This will propably be a call to the api)
        Engineer suitableEngineer = Admin.findSuitableEngineer(ticket);
        ticket.setEngineer(suitableEngineer); //Assign suitable Engineer
        _ticketRepo.persist(ticket);
    }
}
