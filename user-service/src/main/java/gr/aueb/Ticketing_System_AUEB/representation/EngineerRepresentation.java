package gr.aueb.Ticketing_System_AUEB.representation;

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
    public SoftwareSystemRepresentation softSystRepresentation;

    // Empty Default Constructor to allow the class to be properly detected by coverage tool
    public EngineerRepresentation(){}
}
