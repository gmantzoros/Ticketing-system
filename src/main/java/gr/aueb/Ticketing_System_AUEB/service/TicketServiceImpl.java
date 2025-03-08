package gr.aueb.Ticketing_System_AUEB.service;

import gr.aueb.Ticketing_System_AUEB.domain.*;
import gr.aueb.Ticketing_System_AUEB.persistence.SoftwareSystemRepository;
import gr.aueb.Ticketing_System_AUEB.persistence.TicketRepository;
import gr.aueb.Ticketing_System_AUEB.persistence.UserRepository;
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
    SoftwareSystemRepository _softwareSystemRepo;

    @Inject
    UserRepository _userRepo;

    @Inject
    TicketRepository _ticketRepo;

    @Transactional
    public boolean tryCreateNewTicket(Ticket ticket, int softSystemId, String description, String customerUsername){

        //Find the software system
        SoftwareSystem softwareSystem = _softwareSystemRepo.findById(softSystemId);
        if (softwareSystem == null) return false;

        //Find the customer
        Customer customer = _userRepo.findCustomerByUserName(customerUsername);
        if (customer == null) return false;

        // Override files
        ticket.setSoftwareSystem(softwareSystem);
        ticket.setDescription(description);
        ticket.setCreatedTime(LocalDateTime.now());
        ticket.setOpen(true);
        ticket.setCustomer(customer);

        Engineer suitableEngineer = Admin.findSuitableEngineer(ticket);
        ticket.setEngineer(suitableEngineer); //Assign suitable Engineer
        _ticketRepo.persist(ticket);

        return true;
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

        //Find customer with the requested id
        Customer customer = (Customer) _userRepo.findById(customerId);
        if (customer == null) return null;

        return _ticketRepo.getOpenTicketsByCustomer(customerId);
    }

    //Find closed tickets by customer id
    public List<Ticket> getClosedTicketsByCustomer(Integer customerId) {

        //Find customer with the requested id
        Customer customer = (Customer) _userRepo.findById(customerId);
        if (customer == null) return null;

        return _ticketRepo.getClosedTicketsByCustomer(customerId);
    }

    //Find open tickets by engineer id
    public List<Ticket> getOpenTicketsByEngineer(Integer engineerId) {

        //Find engineer with the requested id
        Engineer engineer = (Engineer) _userRepo.findById(engineerId);
        if (engineer == null) return null;

        return _ticketRepo.getOpenTicketsByEngineer(engineerId);
    }

    //Find closed tickets by engineer id
    public List<Ticket> getClosedTicketsByEngineer(Integer engineerId) {

        //Find engineer with the requested id
        Engineer engineer = (Engineer) _userRepo.findById(engineerId);
        if (engineer == null) return null;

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
    public boolean addMessageToTicket(Integer ticketId, int userId, String messageContent) {

        // Check that the user exists
        User user = _userRepo.findById(userId);
        if (user == null) return false;

        _ticketRepo.addMessageToTicket(ticketId, user, messageContent);
        return true;
    }

    public List<DiscussionMessage> getDiscussionMessagesByTicket(Integer ticketId) {
        return _ticketRepo.getDiscussionMessagesByTicket(ticketId);
    }



    public void deleteTicketById(Integer ticketId) {
        _ticketRepo.deleteTicketById(ticketId);
    }

}
