package gr.aueb.Ticketing_System_AUEB.domain;

public class Engineer extends User {

    public Engineer() {
    	
    	// default values
        this.firstName = "Default";
        this.lastName = "Default";
        this.email = "default@example.com";
        this.userName = "default";
        this.password = "defaultPassword";
    }

    public Engineer(String firstName, String lastName, String email, String userName, String password) {
        super(firstName, lastName, email, userName, password);
    }
}