package gr.aueb.Ticketing_System_AUEB.domain;

import jakarta.persistence.*;

import java.time.Duration;

@Entity
@DiscriminatorValue("ENGINEER")
public class Engineer extends User {

    @Column(name = "software_system_id", nullable = true)
	private int softwareSystemId;
	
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
        this.softwareSystemId = 0;
        this.performance = null;
    }
    
    /**
     * Helper constructor of Engineer
     * @param firstName The first name of the engineer
     * @param lastName The last name of the engineer
     * @param email The email of the engineer
     * @param userName The username of the engineer
     * @param password The password of the engineer
     * @param assignedSystemId The id of the soft system assigned to the engineer
     * @param rating The rating of the engineer
     * @param averageTime The average time of ticket solving of the engineer
     * @param solvedTickets The number of tickets solved by the engineer
     */
    public Engineer(String firstName, String lastName, String email, String userName, String password,
                    int assignedSystemId, float rating, Duration averageTime, int solvedTickets ) {
        super(firstName, lastName, email, userName, password);
        this.softwareSystemId = assignedSystemId;
        this.performance = new Performance(rating, averageTime, solvedTickets);
    }

    // Getters and Setters
    public void setId(Integer id) {
        this.id = id;
    }

    public int getSoftwareSystemId() {
        return softwareSystemId;
    }

    public void setSoftwareSystemId(int systemId) {
        this.softwareSystemId = systemId;
    }
    
    public Performance getPerformance() {
    	return performance;
    }
    
    public void setPerformance(Performance performance) {
        this.performance = performance;
    }
}