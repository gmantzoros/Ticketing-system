package gr.aueb.Ticketing_System_AUEB.domain;

import jakarta.persistence.*;

import java.util.regex.Pattern;

//Will become abstract when it is time to create customer and engineer classes
@Entity
@Table(name="users")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(
        name = "type",
        discriminatorType = DiscriminatorType.STRING
)
public abstract class User
{
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    protected int id;

    @Column(name="first_name",length = 20, nullable = false)
    protected String firstName;

    @Column(name="last_name",length = 20, nullable = false)
    protected String lastName;

    @Column(name="email",length = 50, nullable = false)
    protected String email;

    @Column(name="user_name",length = 20, nullable = false, unique = true)
    protected String userName;

    @Column(name="password",length = 30, nullable = false)
    protected String password;

    private static final int MIN_NAME_SIZE =3;
    private static final int MAX_NAME_SIZE =20;
    private static final int MIN_PASS_SIZE =8;
    private static final int MAX_PASS_SIZE =30;
    private static final String NAME_REGEX = "^[a-zA-Z0-9]+$"; //only alphanumeric
    private static final String EMAIL_REGEX = "^[a-zA-Z0-9._]+@[a-zA-Z]+\\.[a-zA-Z]{2,}$";


    /**
     * Default constructor
     */
    protected User() {
    }

    /**
     * Constructor with more arguments. Uses setters
     */
    protected User(String firstName, String lastName, String email, String userName, String password){
        setFirstName(firstName);
        setLastName(lastName);
        setEmail(email);
        setUserName(userName);
        setPassword(password);
    }

    /**
     * ======IMPORTANT NOTE======
     * At a later time, the checks for valid parameters can be performed directly by
     * the service that will be receiving the input of the person using the software.
     * For now, we keep them inside the setters to test some valid and invalid cases.
     */

    //Getters and Setters
    public int getId()
    {
        return id;
    }
    
    

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        if(firstName == null)
        {
            throw new IllegalArgumentException("First name cannot be null");
        }
        if(firstName.length() < MIN_NAME_SIZE || firstName.length() > MAX_NAME_SIZE)
        {
            throw new IllegalArgumentException(String.format("First name cannot be between %s and %s characters", MIN_NAME_SIZE, MAX_NAME_SIZE));
        }
        if(! firstName.matches(NAME_REGEX))
        {
            throw new IllegalArgumentException("First name should include only alphanumeric characters");
        }
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        if(lastName == null)
        {
            throw new IllegalArgumentException("Last name cannot be null");
        }
        if(lastName.length() < MIN_NAME_SIZE || lastName.length() > MAX_NAME_SIZE)
        {
            throw new IllegalArgumentException(String.format("Last name cannot be between %s and %s characters", MIN_NAME_SIZE, MAX_NAME_SIZE));
        }
        if(! lastName.matches(NAME_REGEX))
        {
            throw new IllegalArgumentException("Last name should include only alphanumeric characters");
        }
        this.lastName = lastName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        if(email == null)
        {
            throw new IllegalArgumentException("Email cannot be null");
        }
        if(!email.matches(EMAIL_REGEX))
        {
            throw new IllegalArgumentException("Email must be in the format: s0meWords@mailType.sth");
        }
        this.email = email;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        if(userName == null)
        {
            throw new IllegalArgumentException("Username cannot be null");
        }
        this.userName = userName;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        if(password==null)
        {
            throw new IllegalArgumentException("Password cannot be null");
        }
        if(password.length() < MIN_PASS_SIZE || password.length() > MAX_PASS_SIZE )
        {
            throw new IllegalArgumentException("Password must have between 8 and 30 characters");
        }
        this.password = password;
    }
}
