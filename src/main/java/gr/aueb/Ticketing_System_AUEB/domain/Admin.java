package gr.aueb.Ticketing_System_AUEB.domain;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

@Entity
@DiscriminatorValue("ADMIN")
public class Admin extends User {

    /**
     * Default constructor of Admin
     */
    public Admin(){}
}
