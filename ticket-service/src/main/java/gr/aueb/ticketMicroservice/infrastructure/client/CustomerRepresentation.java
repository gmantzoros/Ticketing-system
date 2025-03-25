package gr.aueb.ticketMicroservice.infrastructure.client;

public class CustomerRepresentation
{
    public int id;
    public String firstName;
    public String lastName;
    public String email;
    public String userName;
    public String password;

    // Empty Default Constructor to allow the class to be properly detected by coverage tool
    public CustomerRepresentation(){}
}
