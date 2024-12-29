package gr.aueb.Ticketing_System_AUEB.resource;

import gr.aueb.Ticketing_System_AUEB.domain.Customer;
import gr.aueb.Ticketing_System_AUEB.persistence.UserRepository;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/user")
@RequestScoped
public class UserResource
{
    //dependencies
    @Inject
    UserRepository _userRepo;

    @POST
    @Path("/customer")
    @Consumes(MediaType.APPLICATION_JSON)
    @Transactional
    public Response createCustomer(Customer c){

        if(c==null){ //null customers are not allowed
            return Response.status(400).build();
        }

        //invalid customers are not allowed
        if(! IsValidUserInfo(c.getFirstName(),c.getLastName(), c.getEmail(),c.getUserName(),c.getPassword())){
            return Response.status(400).build();
        }

        //Add it to db using the repo
        _userRepo.persist(c);
        return Response.status(201).build();

    }

    public boolean IsValidUserInfo(String firstName, String lastName, String email, String userName, String password){
        //restrictions
        final int MIN_NAME_SIZE =3;
        final int MAX_NAME_SIZE =20;
        final int MIN_PASS_SIZE =8;
        final int MAX_PASS_SIZE =30;
        final String NAME_REGEX = "^[a-zA-Z0-9]+$"; //only alphanumeric
        final String EMAIL_REGEX = "^[a-zA-Z0-9._]+@[a-zA-Z]+\\.[a-zA-Z]{2,}$";

        //Null Checks
        if(firstName==null) return false;
        if(lastName ==null) return false;
        if(email    ==null) return false;
        if(userName ==null) return false;
        if(password ==null) return false;

        //Content Checks
        if(firstName.length() < MIN_NAME_SIZE || firstName.length() > MAX_NAME_SIZE) return false;
        if(! firstName.matches(NAME_REGEX)) return false;
        if(lastName.length() < MIN_NAME_SIZE || lastName.length() > MAX_NAME_SIZE) return false;
        if(! lastName.matches(NAME_REGEX)) return false;
        if(!email.matches(EMAIL_REGEX)) return false;
        if(password.length() < MIN_PASS_SIZE || password.length() > MAX_PASS_SIZE ) return false;
        return true;
    }
}
