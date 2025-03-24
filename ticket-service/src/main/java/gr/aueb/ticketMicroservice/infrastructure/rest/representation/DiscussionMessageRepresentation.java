package gr.aueb.ticketMicroservice.infrastructure.rest.representation;

import gr.aueb.ticketMicroservice.domain.Ticket;

import java.time.LocalDateTime;

public class DiscussionMessageRepresentation
{
    public Integer id;

    //@JsonbTransient // Exclude from serialization to avoid circular reference
    public Ticket ticket;

    public String content;
    public LocalDateTime sentTime = LocalDateTime.now(); //Assign a default value of the current time upon initialization

    public Integer userId;  // Can refer to the ID of either a Customer, an Engineer or the admin

    // Empty Default Constructor to allow the class to be properly detected by coverage tool
    public DiscussionMessageRepresentation(){}
}
