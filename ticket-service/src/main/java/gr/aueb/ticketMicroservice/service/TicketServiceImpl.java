package gr.aueb.ticketMicroservice.service;

import gr.aueb.ticketMicroservice.domain.DiscussionMessage;
import gr.aueb.ticketMicroservice.domain.Ticket;
import gr.aueb.ticketMicroservice.infrastructure.client.*;
import gr.aueb.ticketMicroservice.infrastructure.persistence.TicketRepository;
import gr.aueb.ticketMicroservice.domain.Task;
import gr.aueb.ticketMicroservice.infrastructure.rest.representation.PerformanceRepresentation;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.WebApplicationException;
import org.eclipse.microprofile.faulttolerance.CircuitBreaker;
import org.eclipse.microprofile.faulttolerance.Timeout;
import org.eclipse.microprofile.rest.client.inject.RestClient;
import util.CallServiceResult;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@RequestScoped
public class TicketServiceImpl {

    //Inject rest client for software system microservice
    @Inject
    @RestClient
    private SoftwareSystemClient _softwareSystemClient;

    //Inject rest client for user microservice
    @Inject
    @RestClient
    private UserClient _userClient;

    @Inject
    private TicketRepository _ticketRepo;

    /**
     * Checks whether the provided id is valid, by calling the software system microservice
     * @param softSystemId The requested software system id
     * @return The result of the search
     */
    @Timeout(1500)
    @CircuitBreaker(requestVolumeThreshold = 5, failureRatio = 0.6, delay = 10000)
    public CallServiceResult evaluateSoftSysId(int softSystemId){

        //Find the software system
        try{
            var softwareSystem = _softwareSystemClient.getSystemById(softSystemId);
            return CallServiceResult.SUCCESS;
        }
        catch (WebApplicationException e) {
            return CallServiceResult.FAILURE;
        }
        catch (ProcessingException e) {
            return CallServiceResult.TIMEOUT;
        }
    }

    /**
     * Checks whether the provided id is valid, by calling the user microservice
     * @param customerId The requested customer id
     * @return The result of the search
     */
    @Timeout(1500)
    @CircuitBreaker(requestVolumeThreshold = 5, failureRatio = 0.6, delay = 10000)
    public CallServiceResult evaluateCustomerId(int customerId){

        //Find the customer
        try{
            var customer = _userClient.getCustomerById(customerId);
            return CallServiceResult.SUCCESS;
        }
        catch (WebApplicationException e) {
            return CallServiceResult.FAILURE;
        }
        catch (ProcessingException e) {
            return CallServiceResult.TIMEOUT;
        }
    }

    /**
     * Checks whether the provided id is valid, by calling the user microservice
     * @param engineerId The requested customer id
     * @return The result of the search
     */
    @Timeout(1500)
    @CircuitBreaker(requestVolumeThreshold = 5, failureRatio = 0.6, delay = 10000)
    public CallServiceResult evaluateEngineerId(int engineerId){

        //Find the customer
        try{
            var customer = _userClient.getEngineerById(engineerId);
            return CallServiceResult.SUCCESS;
        }
        catch (WebApplicationException e) {
            return CallServiceResult.FAILURE;
        }
        catch (ProcessingException e) {
            return CallServiceResult.TIMEOUT;
        }
    }

    /**
     * Find the engineer that is the least busy.
     * @param softwareSystemId The software system of the engineer
     * @return
     */
    public Integer findSuitableEngineer(Integer softwareSystemId){
        //Get a list with all available engineers for this softwareSystem
        List <EngineerRepresentation> availableEngineers = _userClient.getAvailableEngineersForSystem(softwareSystemId);
        if (availableEngineers.isEmpty()) {return null;}

        //Decide who is the most suitable engineer
        EngineerRepresentation leastBusy = availableEngineers.get(0);
        for (EngineerRepresentation e : availableEngineers){

            if(getOpenTicketsByEngineer(e.id).size() >=  getOpenTicketsByEngineer(leastBusy.id).size()) continue;

            leastBusy = e;
        }

        //Return the most suitable engineer's id
        return leastBusy.id;
    }

    /**
     * Assigns an engineer to existing ticket, in case it was initialized without one
     * Tries to find the most suitable engineer (the least busy one)
     * @param ticketId the requested ticket ID
     * @return The result of the assignment attempt
     */
    public boolean assignEngineerToTicket(int ticketId){

        //Check if the ticket exists
        var ticketOrOptional = _ticketRepo.findTicketById(ticketId);
        if(ticketOrOptional.isEmpty()) return false;

        // Take the software system from the ticket
        var ticket = ticketOrOptional.get();
        var softwareSystemId = ticket.getSoftwareSystemId();

        // Try to find suitable engineer
        var chosenEngineerId = findSuitableEngineer(softwareSystemId);
        if(chosenEngineerId==null) return false;

        // Set the new engineer id and persist
        ticket.setEngineerId(chosenEngineerId);
        _ticketRepo.persist(ticket);

        return true;
    }

    /**
     * Persists the given ticket in the repository.
     *
     * @param ticket The ticket to persist.
     */
    @Transactional
    public void persistTicket(Ticket ticket){
        _ticketRepo.persist(ticket);
    }

    /**
     * Finds a ticket by its unique ID.
     *
     * @param Id The ID of the ticket to find.
     * @return The Ticket object if found, otherwise null.
     */
    public Ticket findTicketById(int Id){
        return _ticketRepo.findById(Id);
    }

    /**
     * Updates the description of a ticket.
     *
     * @param Id          The ID of the ticket to update.
     * @param description The new description to set.
     * @return true if the ticket was successfully updated, false otherwise.
     */
    @Transactional
    public boolean updateTicketDescription(int Id, String description){
        Ticket ticket = _ticketRepo.findById(Id); //Find the ticket
        if (ticket == null) return false; //If the ticket does not exist return false
        ticket.setDescription(description);
        _ticketRepo.persist(ticket); //Persist the changes
        return true;
    }

    //======================== GET TICKETS =======================================

    public List<Ticket> getTickets() {
        return _ticketRepo.getTickets();
    }

    /**
     * Retrieves a list of open tickets associated with a specific customer.
     *
     * @param customerId The ID of the customer.
     * @return A list of open tickets, or null if the customer is not found.
     */
    public List<Ticket> getOpenTicketsByCustomer(Integer customerId) {
        return _ticketRepo.getOpenTicketsByCustomer(customerId);
    }

    /**
     * Retrieves a list of closed tickets associated with a specific customer.
     *
     * @param customerId The ID of the customer.
     * @return A list of closed tickets, or null if the customer is not found.
     */
    public List<Ticket> getClosedTicketsByCustomer(Integer customerId) {
        //Customer may not exist, but we still want to return the archived tickets
        return _ticketRepo.getClosedTicketsByCustomer(customerId);
    }

    /**
     * Retrieves a list of open tickets assigned to a specific engineer.
     *
     * @param engineerId The ID of the engineer.
     * @return A list of open tickets, or null if the engineer is not found.
     */
    public List<Ticket> getOpenTicketsByEngineer(Integer engineerId) {
        return _ticketRepo.getOpenTicketsByEngineer(engineerId);
    }

    /**
     * Retrieves a list of closed tickets assigned to a specific engineer.
     *
     * @param engineerId The ID of the engineer.
     * @return A list of closed tickets, or null if the engineer is not found.
     */
    public List<Ticket> getClosedTicketsByEngineer(Integer engineerId) {
        //Return the closed tickets of the Engineer.
        //Engineer may not exist, but we still want to return the archived tickets
        return _ticketRepo.getClosedTicketsByEngineer(engineerId);
    }

    /**
     * Submits a review score for a ticket.
     *
     * @param ticketId The ID of the ticket.
     * @param rating The rating score to be submitted.
     */
    public void submitReview(Integer ticketId, int rating) {
        //Find the ticket by id
        _ticketRepo.findTicketById(ticketId).ifPresent(ticket -> {
            //Set the review score
            ticket.setReviewScore(rating);
            _ticketRepo.persist(ticket);
        });
    }

    //==================== TASK-RELATED ========================================

    /**
     * Retrieves a list of tasks associated with a specific ticket.
     *
     * @param ticketId The ID of the ticket.
     * @return A list of tasks related to the ticket.
     */
    public List<Task> getTasksByTicket(Integer ticketId) {
        return _ticketRepo.getTasksByTicket(ticketId);
    }

    /**
     * Creates a new task for a specific ticket.
     *
     * @param ticketId The ID of the ticket.
     * @param prerequisiteTaskId The ID of the prerequisite task (if any).
     * @param taskDescription The description of the new task.
     * @return true if the task is successfully created, false otherwise.
     */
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

    /**
     * Marks a task as complete if all prerequisite tasks are completed.
     *
     * @param ticketId The ID of the ticket.
     * @param taskId The ID of the task to be marked as complete.
     * @throws IllegalStateException if prerequisite tasks are not completed.
     * @throws IllegalArgumentException if the task is not found.
     */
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

    /**
     * Closes a ticket if all tasks are completed.
     *
     * @param ticketId The ID of the ticket.
     * @throws IllegalStateException if not all tasks are completed.
     */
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

    //==================== DM-RELATED ========================================
    /**
     * Adds a discussion message to a ticket.
     *
     * @param ticketId The ID of the ticket.
     * @param userId The ID of the user adding the message.
     * @param messageContent The content of the message.
     * @return true if the message was successfully added, false otherwise.
     */
    @Transactional
    public boolean addMessageToTicket(Integer ticketId, int userId, String messageContent) {
        //Check if userId exists in either as customer or as engineer in any of the open tickets
        //if it doesn't user is not part of the system and cannot add a message
        if (_ticketRepo.getOpenTicketsByCustomer(userId).isEmpty() && _ticketRepo.getOpenTicketsByEngineer(userId).isEmpty()) return false;

        //Add the message to the ticket
        _ticketRepo.findTicketById(ticketId).ifPresent(ticket -> {
            DiscussionMessage message = new DiscussionMessage();
            message.setTicket(ticket);
            message.setUserId(userId);
            message.setContent(messageContent);
            message.setSentTime(LocalDateTime.now());
            ticket.addDiscussionMessage(message);
            _ticketRepo.persist(ticket);
        });
        return true;
    }

    /**
     * Retrieves discussion messages for a specific ticket.
     *
     * @param ticketId The ID of the ticket.
     * @return A list of discussion messages related to the ticket.
     */
    public List<DiscussionMessage> getDiscussionMessagesByTicket(Integer ticketId) {
        return _ticketRepo.getDiscussionMessagesByTicket(ticketId);
    }

    public PerformanceRepresentation getPerformance(int engId){

        // Get all the CLOSED tickets concerning a specific engineer
        // Checking of whether this engID exists, will occur at a different place
        var closedTicketList = _ticketRepo.find("SELECT t FROM Ticket t WHERE t.engineerId = ?1 AND t.isOpen = ?2",engId,false).list();

        //Extract the performance metrics
        var solvedTicketNum = closedTicketList.size();

        if(solvedTicketNum==0) return new PerformanceRepresentation();

        Duration sumDuration = Duration.ZERO;
        float sumRating = 0f;

        for (Ticket t: closedTicketList ){
            //get ticketDuration
            Duration ticketDuration = Duration.between(t.getCreatedTime(), t.getClosedTime());
            //add it to the total
            sumDuration = sumDuration.plus(ticketDuration);
            //get ticket rating
            sumRating += t.getReviewScore();
        }
        Duration averageDuration = sumDuration.dividedBy(solvedTicketNum);
        float averageRating = sumRating/solvedTicketNum;

        //Create Performance object
        var performanceRepresentation = new PerformanceRepresentation();
        performanceRepresentation.averageTime = averageDuration;
        performanceRepresentation.rating = averageRating;
        performanceRepresentation.solvedTickets = solvedTicketNum;

        return performanceRepresentation;
    }

    //================================== TICKET DELETIONS =========================================
    /**
     * Deletes open tickets of a customer
     * @param custId The ID of the customer whose tickets will be deleted
     */
    public void deleteOpenTicketsOfCustomer(Integer custId) {

        //Note: Is called by the user microservice which has already checked this id
        //FInd open tickets
        var openTickets = _ticketRepo.getOpenTicketsByCustomer(custId);

        // delete them one by one along with their tasks
        for (Ticket ticket : openTickets) {
            _ticketRepo.deleteTicketById(ticket.getId());
        }
    }

    /**
     * Deletes open tickets of a customer
     * @param engId The ID of the customer whose tickets will be deleted
     */
    @Transactional
    public void unassignOpenTicketsOfEngineer(Integer engId) {

        //Note: Is called by the user microservice which has already checked this id
        //FInd open tickets
        var openTickets = _ticketRepo.getOpenTicketsByEngineer(engId);

        // set responsible engineer to null
        for (Ticket ticket : openTickets) {
            ticket.setEngineerId(null);
        }

        //save to the database
        _ticketRepo.persist(openTickets);
    }

    /**
     * Deletes a ticket by its ID.
     *
     * @param ticketId The ID of the ticket to be deleted.
     */
    public void deleteTicketById(Integer ticketId) {
        _ticketRepo.deleteTicketById(ticketId);
    }

}
