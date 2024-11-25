package gr.aueb.Ticketing_System_AUEB.domain;

import jakarta.persistence.*;
import java.time.Duration;
import java.util.List;
import java.util.Objects;

@Entity
@DiscriminatorValue("ENGINEER")
public class Engineer extends User {

	@ManyToOne(fetch = FetchType.LAZY, optional = true)
    @JoinColumn(name = "software_system_id", nullable = true)
	private SoftwareSystem assignedSystem;
	
	@Embedded
	private Performance performance;
	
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