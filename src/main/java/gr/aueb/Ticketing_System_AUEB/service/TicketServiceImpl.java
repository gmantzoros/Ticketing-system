package gr.aueb.Ticketing_System_AUEB.service;

import gr.aueb.Ticketing_System_AUEB.domain.*;
import gr.aueb.Ticketing_System_AUEB.persistence.TicketRepository;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.core.Response;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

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

    //Submit a review for a ticket
    public void submitReview(Integer ticketId, int rating) {
        //Find the ticket by id
        _ticketRepo.findTicketById(ticketId).ifPresent(ticket -> {
            //Set the review score
            ticket.setReviewScore(rating);
            _ticketRepo.persist(ticket);
        });
    }

    //Get Tasks by ticket id
    public List<Task> getTasksByTicket(Integer ticketId) {
        return _ticketRepo.getTasksByTicket(ticketId);
    }

    //Create new task for ticket
    @Transactional
    public boolean createNewTaskForTicket(Integer ticketId, String prerequisiteTaskId, String taskDescription){

        // Create the task
        Task task = new Task();
        task.setDescription(taskDescription);
        task.setCompleted(false);

        // Handle optional prerequisiteTaskId
        Integer prerequisiteId = null;
        if (!prerequisiteTaskId.equals("null")){
            prerequisiteId = Integer.parseInt(prerequisiteTaskId);
        }

        // Check that the prequisiteTaskId matches a task in the ticket
        if (prerequisiteId != null) {
            List<Task> tasks = _ticketRepo.getTasksByTicket(ticketId);
            Integer finalPrerequisiteId = prerequisiteId;
            if (tasks.stream().noneMatch(t -> t.getId().equals(finalPrerequisiteId))) {
                return false;
            }
        }

        //Add Task to ticket
        _ticketRepo.addTaskToTicket(ticketId, task, prerequisiteId);

        return true;
    }

    //Function to mark task as complete
    public void markTaskAsComplete(Integer ticketId, Integer taskId) {
        _ticketRepo.findTicketById(ticketId).ifPresent(ticket -> {
            Optional<Task> taskOptional = ticket.getTasks().stream()
                    .filter(task -> task.getId().equals(taskId))
                    .findFirst();

            if (taskOptional.isPresent()) {
                Task task = taskOptional.get();
                if (task.canCompleteTask()) {
                    task.setCompleted(true);
                    persistTicket(ticket);
                } else {
                    throw new IllegalStateException("Prerequisite tasks are not completed");
                }
            } else {
                throw new IllegalArgumentException("Task not found");
            }
        });
    }

    //Close a ticket
    public void closeTicket(Integer ticketId) {
        _ticketRepo.findTicketById(ticketId).ifPresent(ticket -> {
            if (ticket.canCloseTicket()){
                ticket.setClosedTime(LocalDateTime.now());
                ticket.setOpen(false);
                persistTicket(ticket);
            } else {
                throw new IllegalStateException("All tasks must be completed before closing the ticket");
            }
        });
    }

    //Add a message to a ticket
    @Transactional
    public void addMessageToTicket(Integer ticketId, User user, String messageContent) {
        _ticketRepo.addMessageToTicket(ticketId, user, messageContent);
    }


}
