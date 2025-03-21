package gr.aueb.Ticketing_System_AUEB.representation;

import gr.aueb.Ticketing_System_AUEB.domain.Ticket;
//import jakarta.json.bind.annotation.JsonbTransient;

import java.time.LocalDateTime;

public class DiscussionMessageRepresentation
{
    public Integer id;

    //@JsonbTransient // Exclude from serialization to avoid circular reference
    public Ticket ticket;

    public String content;
    public LocalDateTime sentTime = LocalDateTime.now(); //Assign a default value of the current time upon initialization

    public String userName;  // Can refer to the username of either a Customer, an Engineer or the admin

    // Empty Default Constructor to allow the class to be properly detected by coverage tool
    public DiscussionMessageRepresentation(){}
}
