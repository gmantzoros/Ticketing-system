package gr.aueb.Ticketing_System_AUEB.representation;

import jakarta.persistence.Column;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;

public class CustomerRepresentation
{
    public int id;
    public String firstName;
    public String lastName;
    public String email;
    public String userName;
    public String password;
}
