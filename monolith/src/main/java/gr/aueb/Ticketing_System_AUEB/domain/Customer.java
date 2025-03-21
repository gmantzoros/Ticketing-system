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

    /**
     * Starts a new ticket for this customer.
     *
     * @param description      Description of the ticket issue.
     * @param softwareSystem   The software system associated with the ticket.
     * @return The newly created ticket.
     * @throws IllegalArgumentException if the description is null or blank.
     */
    public Ticket startNewTicket(String description, SoftwareSystem softwareSystem) {
        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("Ticket description cannot be null or blank.");
        }

        Ticket ticket = new Ticket();
        ticket.setCreatedTime(LocalDateTime.now());
        ticket.setDescription(description);
        ticket.setOpen(true); // A new ticket is open by default
        ticket.setCustomer(this); // Associate the ticket with this customer
        ticket.setSoftwareSystem(softwareSystem); //Associate the ticket with this software system

        return ticket;
    }

    /**
     * Sends a message to the discussion of a ticket.
     *
     * @param ticket  The ticket to which the message is being sent.
     * @param content The content of the message.
     * @throws IllegalArgumentException if the ticket is null.
     * @throws IllegalArgumentException if the content is null, empty, or blank.
     */
    public void sendMessage(Ticket ticket, String content) {
        if (ticket == null) {
            throw new IllegalArgumentException("Ticket cannot be null.");
        }
        if (content == null || content.isBlank()) {
            throw new IllegalArgumentException("Message content cannot be null or blank.");
        }

        DiscussionMessage message = new DiscussionMessage(content, LocalDateTime.now());
        message.setTicket(ticket);
        message.setUser(this); // Associate the message with the customer
        ticket.getDiscussionMessages().add(message); // Add the message to the ticket
    }

}
