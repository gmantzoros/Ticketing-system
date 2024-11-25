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
