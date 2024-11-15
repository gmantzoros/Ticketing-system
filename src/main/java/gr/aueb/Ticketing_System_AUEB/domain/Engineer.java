package gr.aueb.Ticketing_System_AUEB.domain;

import jakarta.persistence.*;

@Entity
@DiscriminatorValue("ENGINEER")
public class Engineer extends User {

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "software_system_id", nullable = false)
	private SoftwareSystem assignedSystem;
	
	
    public Engineer() {
    	
    	// default values
        this.firstName = "Default";
        this.lastName = "Default";
        this.email = "default@example.com";
        this.userName = "default";
        this.password = "defaultPassword";
        this.assignedSystem = null;
    }

    public Engineer(String firstName, String lastName, String email, String userName, String password, SoftwareSystem assignedSystem) {
        super(firstName, lastName, email, userName, password);
        this.assignedSystem = assignedSystem;
    }
    
    public SoftwareSystem getSystem() {
        return assignedSystem;
    }

    public void setSystem(SoftwareSystem system) {
        this.assignedSystem = system;
    }
}