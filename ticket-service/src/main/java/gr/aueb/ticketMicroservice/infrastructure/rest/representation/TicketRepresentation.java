package gr.aueb.ticketMicroservice.infrastructure.rest.representation;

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

    public Integer softwareSystemId;
    public Integer customerId;
    public Integer engineerId = 999999; //default value

    // Empty Default Constructor to allow the class to be properly detected by coverage tool
    public TicketRepresentation(){}
}