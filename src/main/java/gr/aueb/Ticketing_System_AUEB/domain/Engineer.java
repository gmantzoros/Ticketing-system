package gr.aueb.Ticketing_System_AUEB.domain;

import jakarta.persistence.*;
import java.time.Duration;

@Entity
@DiscriminatorValue("ENGINEER")
public class Engineer extends User {

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "software_system_id", nullable = false)
	private SoftwareSystem assignedSystem;
	
	@Embedded
	private Performance performance;
	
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
    
}