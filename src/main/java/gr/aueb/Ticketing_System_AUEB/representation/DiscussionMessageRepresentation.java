package gr.aueb.Ticketing_System_AUEB.representation;

import gr.aueb.Ticketing_System_AUEB.domain.Ticket;

import java.time.LocalDateTime;

public class DiscussionMessageRepresentation
{
    public Integer id;
    public Ticket ticket;
    public String content;
    public LocalDateTime sentTime;

    public String userName;  // Can refer to the username of either a Customer, an Engineer or the admin
}
