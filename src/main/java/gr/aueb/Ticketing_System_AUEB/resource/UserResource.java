package gr.aueb.Ticketing_System_AUEB.resource;

import gr.aueb.Ticketing_System_AUEB.persistence.UserRepository;
import gr.aueb.Ticketing_System_AUEB.representation.CustomerMapper;
import gr.aueb.Ticketing_System_AUEB.representation.CustomerRepresentation;
import gr.aueb.Ticketing_System_AUEB.util.Validator;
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

    @Inject
    CustomerMapper _custMapper;

    @POST
    @Path("/customer")
    @Consumes(MediaType.APPLICATION_JSON)
    @Transactional
    public Response createCustomer(CustomerRepresentation custRepr){

        if(custRepr ==null){ //null customers are not allowed
            return Response.status(400).build();
        }

        //invalid customers are not allowed
        if(! Validator.IsValidUserInfo(custRepr.firstName, custRepr.lastName, custRepr.email, custRepr.userName, custRepr.password)){
            return Response.status(400).build();
        }

        //Add it to db using the repo
        var customer = _custMapper.toCustomer(custRepr);

        if(_userRepo.exists(customer.getUserName())){
            return Response.status(400).build(); //excisting username will return Bad request
        }

        _userRepo.persist(customer);
        return Response.status(201).build();
    }
}
