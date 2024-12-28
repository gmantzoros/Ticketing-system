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

        if(c==null){ //null customer are not allowed
            return Response.status(400).build();
        }

        //Add it to db using the repo
        _userRepo.persist(c);
        return Response.status(201).build();

    }
}
