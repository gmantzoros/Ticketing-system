package gr.aueb.Ticketing_System_AUEB.domain;

import jakarta.persistence.*;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;

@Entity
@DiscriminatorValue("ENGINEER")
public class Engineer extends User {

	@ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "software_system_id", nullable = true)
	private SoftwareSystem assignedSystem;
	
	@Embedded
	private Performance performance;

    //One Engineer can have many open tickets
    @OneToMany(mappedBy = "engineer",fetch = FetchType.LAZY)
    private Set<Ticket> openTickets = new HashSet<>();
	
	/**
     * Default constructor of Engineer
     */
    public Engineer() {
    	
    	// default values
        this.firstName = "Default";
        this.lastName = "Default";
        this.email = "default@example.com";
        this.userName = "default";
        this.password = "defaultPassword";
        this.assignedSystem = null;
        this.performance = null;
    }
    
    /**
     * Helper constructor of Engineer
     * @param firstName The first name of the engineer
     * @param lastName The last name of the engineer
     * @param email The number of tickets solved
     * @param userName The number of tickets solved
     * @param password The number of tickets solved
     * @param assignedSystem The number of tickets solved
     * @param rating The number of tickets solved
     * @param averageTime The number of tickets solved
     * @param solvedTickets The number of tickets solved
     */
    public Engineer(String firstName, String lastName, String email, String userName, String password, SoftwareSystem assignedSystem, float rating, Duration averageTime, int solvedTickets ) {
        super(firstName, lastName, email, userName, password);
        this.assignedSystem = assignedSystem;
        this.performance = new Performance(rating, averageTime, solvedTickets);
    }
    
    public SoftwareSystem getSystem() {
        return assignedSystem;
    }

    public void setSystem(SoftwareSystem system) {
        this.assignedSystem = system;
    }
    
    public Performance getPerformance() {
    	return performance;
    }
    
    public void setPerformance(Performance performance) {
        this.performance = performance;
    }

    /**
     * Generates a set of tasks for a specific ticket.
     * @param ticket The ticket for which tasks are being generated.
     * @param taskDescriptions A list of task descriptions to be created.
     * @throws IllegalArgumentException if the ticket or taskDescriptions is null.
     */
    public void generateTasks(Ticket ticket, List<String> taskDescriptions) {
        if (ticket == null) {
            throw new IllegalArgumentException("Ticket cannot be null");
        }
        if (taskDescriptions == null || taskDescriptions.isEmpty()) {
            throw new IllegalArgumentException("Task descriptions cannot be null or empty");
        }

        // Generate tasks and assign them to the ticket
        for (String description : taskDescriptions) {
            if (description == null || description.isBlank()) {
                throw new IllegalArgumentException("Task description cannot be null or blank");
            }
            Task newTask = new Task(description, false); // New tasks are initially not completed
            newTask.setTicket(ticket); // Associate the task with the ticket
            ticket.getTasks().add(newTask); // Add the task to the ticket's task set
        }
    }

    /**
     * Marks a specified task as completed for the given ticket.
     *
     * @param ticket the ticket containing the task to be completed
     * @param task   the task to mark as completed
     * @throws IllegalArgumentException if the ticket is null
     * @throws IllegalArgumentException if the task is null
     * @throws IllegalArgumentException if the task is not associated with the ticket
     */
    public void completeTask(Ticket ticket, Task task) {
        if (ticket == null) {
            throw new IllegalArgumentException("Ticket cannot be null.");
        }
        if (task == null) {
            throw new IllegalArgumentException("Task cannot be null.");
        }

        // Check if the task is part of the ticket's tasks
        if (!ticket.getTasks().contains(task)) {
            throw new IllegalArgumentException("Task is not associated with the provided ticket.");
        }

        // Mark the task as completed
        task.setCompleted(true);
    }

    /**
     * Retrieves the set of the Engineer's currently open tickets.
     *
     * @return a {@code Set<Ticket>} containing all open tickets.
     */
    public Set<Ticket> getOpenTickets(){
        return openTickets;
    }

    /**
     * Adds an open ticket to the Engineer's set of open tickets.
     *
     * @param t the {@code Ticket} to be added.
     * @throws IllegalArgumentException if the ticket is {@code null}.
     * @throws IllegalArgumentException if the ticket is not open.
     */
    public void addOpenTicket(Ticket t){
        if(t==null){
            throw new IllegalArgumentException("Ticket cannot be null");
        }

        if(! t.getOpen()){
            throw new IllegalArgumentException("Cannot add a closed ticket to openTickets set");
        }
        if (openTickets.contains(t)) {
			throw new IllegalArgumentException("Duplicate ticket cannot be added");
		}

        openTickets.add(t);
    }

    /**
     * Removes a ticket from the Engineer's set of open tickets.
     *
     * @param t the {@code Ticket} to be removed.
     * @throws IllegalArgumentException if the ticket is {@code null}.
     */
    public void removeOpenTicket(Ticket t){

        if(t==null){
            throw new IllegalArgumentException("Ticket cannot be null");
        }

        openTickets.remove(t);
    }
    
    /**
     * Checks if a ticket from the Engineer's set of open tickets that has completed tasks can be closed.
     *
     * @param t the {@code Ticket} to be closed.
     */
    public boolean canCloseTicket(Ticket t) {
    	
    	//Check if  ticket is null
    	if (t == null) {
            return false; // Cannot close ticket if  ticket is null
        }
    	
    	//Check if ticket belongs to engineer
    	if (!this.getOpenTickets().contains(t)) {
    	        return false; // ticket is not part of this engineer's open tickets
    	    }
    	
    	// Retrieve tasks 
    	Set<Task> tasks = t.getTasks(); 
    	if (tasks == null || tasks.isEmpty()) {
    	        return false; // Cannot close ticket if tasks are null or empty
    	}
    	
    	//check if all tasks are completed
    	for (Task task : tasks) {
    	        if (task == null || !task.getCompleted()) {
    	            return false; // Return false if a task is null or not completed
    	        }
    	}
    	return true;
    }
    
    /**
     * Closes a ticket from the Engineer's set of open tickets that has completed tasks and can be closed.
     *
     * @param t the {@code Ticket} to be closed.
     */
    public void closeTicket(Ticket t) {
    	
    	if (!this.canCloseTicket(t)) {
            throw new IllegalStateException("The ticket cannot be closed. Ensure all conditions are met.");
        }
    	this.removeOpenTicket(t);
    	t.setClosedTime(LocalDateTime.now());
    	t.setOpen(false);
    }

    /**
     * Sends a message as the Engineer to the discussion of a given ticket.
     *
     * @param ticket  the {@code Ticket} to which the message is sent.
     * @param content the content of the message.
     * @throws IllegalArgumentException if the ticket is {@code null}.
     * @throws IllegalArgumentException if the content is {@code null} or blank.
     */
    public void sendMessage(Ticket ticket, String content) {
        // Validate ticket
        if (ticket == null) {
            throw new IllegalArgumentException("Ticket cannot be null.");
        }

        // Validate content
        if (content == null || content.isBlank()) {
            throw new IllegalArgumentException("Message content cannot be null or blank.");
        }

        // Create a new DiscussionMessage
        DiscussionMessage message = new DiscussionMessage(content, LocalDateTime.now());

        // Set associations
        message.setTicket(ticket);
        message.setUser(this); // 'this' refers to the Engineer sending the message

        // Add the message to the ticket's discussion messages list
        ticket.getDiscussionMessages().add(message);
    }


    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Engineer that = (Engineer) o;
        return 	email == that.email && 
        		lastName == that.lastName &&   
                firstName == that.firstName &&
                assignedSystem == that.assignedSystem;
    }

    @Override
    public int hashCode() {
        return Objects.hash(email, lastName, firstName, assignedSystem);
    }
}