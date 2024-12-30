package gr.aueb.Ticketing_System_AUEB.representation;

import io.quarkus.runtime.annotations.RegisterForReflection;

import java.time.LocalDateTime;

@RegisterForReflection
public class TicketRepresentation {
    public Integer id;
    public String description;
    public SoftwareSystemRepresentation softwareSystem;
    public LocalDateTime createdTime;
    public LocalDateTime closedTime;
    public Boolean isOpen;
    public Integer reviewScore;
    public CustomerRepresentation customer;
    public EngineerRepresentation engineer;
}