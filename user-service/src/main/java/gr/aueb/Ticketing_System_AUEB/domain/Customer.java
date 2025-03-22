package gr.aueb.Ticketing_System_AUEB.domain;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;

import java.time.LocalDateTime;

@Entity
@DiscriminatorValue("CUSTOMER")
public class Customer extends User {
    /**
     * Default constructor of Customer
     */
    public Customer(){}

    /**
     * Helper constructor of Customer
     * @param firstName The first name of the customer
     * @param lastName The last name of the customer
     * @param email The email of the customer
     * @param userName The username of the customer
     * @param password The password of the customer
     */
    public Customer(String firstName, String lastName, String email, String userName, String password) {
        super(firstName, lastName, email, userName, password);
    }
    
    public void setId(Integer id) {
        this.id = id;
    }


}
