package gr.aueb.Ticketing_System_AUEB.representation;

import io.quarkus.runtime.annotations.RegisterForReflection;

import java.time.LocalDateTime;

@RegisterForReflection
public class TicketRepresentation {
    public Integer id;
    public String description;
    public LocalDateTime createdTime = LocalDateTime.now(); //default value now()
    
    public LocalDateTime closedTime;
    public Boolean isOpen = true; //default value true
    public Integer reviewScore;

    public SoftwareSystemRepresentation softwareSystem;
    public String customer;
    public String engineer = "not-assigned"; //default value not-assigned

    // Empty Default Constructor to allow the class to be properly detected by coverage tool
    public TicketRepresentation(){}
}