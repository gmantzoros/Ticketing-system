package gr.aueb.Ticketing_System_AUEB.service;

import gr.aueb.Ticketing_System_AUEB.domain.*;
import gr.aueb.Ticketing_System_AUEB.persistence.TicketRepository;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@RequestScoped
public class TicketServiceImpl {

    //Inject the ticket repository
    @Inject
    TicketRepository _ticketRepo;

    //Fill with info and persist a new ticket
    @Transactional
    public void createNewTicket(Ticket ticket, SoftwareSystem softSystem, String description, Customer customer){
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

    //Persist a ticket
    @Transactional
    public void persistTicket(Ticket ticket){
        _ticketRepo.persist(ticket);
    }

    //Find a ticket by id
    public Ticket findTicketById(int Id){
        return _ticketRepo.findById(Id);
    }

    //Update a ticket's description
    @Transactional
    public boolean updateTicketDescription(int Id, String description){
        Ticket ticket = _ticketRepo.findById(Id); //Find the ticket
        if (ticket == null) return false; //If the ticket does not exist return false
        ticket.setDescription(description);
        _ticketRepo.persist(ticket); //Persist the changes
        return true;
    }

    //Find open tickets by customer id
    public List<Ticket> getOpenTicketsByCustomer(Integer customerId) {
        return _ticketRepo.getOpenTicketsByCustomer(customerId);
    }

    //Find closed tickets by customer id
    public List<Ticket> getClosedTicketsByCustomer(Integer customerId) {
        return _ticketRepo.getClosedTicketsByCustomer(customerId);
    }

    //Find open tickets by engineer id
    public List<Ticket> getOpenTicketsByEngineer(Integer engineerId) {
        return _ticketRepo.getOpenTicketsByEngineer(engineerId);
    }

    //Find closed tickets by engineer id
    public List<Ticket> getClosedTicketsByEngineer(Integer engineerId) {
        return _ticketRepo.getClosedTicketsByEngineer(engineerId);
    }


}
