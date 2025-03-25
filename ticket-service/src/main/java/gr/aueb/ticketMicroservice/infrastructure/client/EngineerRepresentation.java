package gr.aueb.ticketMicroservice.infrastructure.client;

import gr.aueb.ticketMicroservice.infrastructure.rest.representation.PerformanceRepresentation;
import io.quarkus.runtime.annotations.RegisterForReflection;

@RegisterForReflection
public class EngineerRepresentation
{
    // Fields from user
    public int id;
    public String firstName;
    public String lastName;
    public String email;
    public String userName;
    public String password;

    //Engineer-only fields
    public PerformanceRepresentation performanceRepresentation;
    public int softwareSystemId;

    // Empty Default Constructor to allow the class to be properly detected by coverage tool
    public EngineerRepresentation(){}
}
