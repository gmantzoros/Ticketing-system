package gr.aueb.ticketMicroservice.infrastructure.rest.representation;

public class TaskRepresentation
{
    public Integer id;
    public String description;
    public Boolean isCompleted = false; //assign default value false upon initialization

    // Empty Default Constructor to allow the class to be properly detected by coverage tool
    public TaskRepresentation(){}
}
