package gr.aueb.Ticketing_System_AUEB.resource;

import gr.aueb.Ticketing_System_AUEB.domain.Customer;
import gr.aueb.Ticketing_System_AUEB.domain.User;
import gr.aueb.Ticketing_System_AUEB.persistence.UserRepository;
import gr.aueb.Ticketing_System_AUEB.representation.CustomerMapper;
import gr.aueb.Ticketing_System_AUEB.representation.CustomerRepresentation;
import gr.aueb.Ticketing_System_AUEB.representation.EngineerMapper;
import gr.aueb.Ticketing_System_AUEB.representation.EngineerRepresentation;
import gr.aueb.Ticketing_System_AUEB.util.Validator;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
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

    @Inject
    EngineerMapper _engMapper;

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


        var customer = _custMapper.toCustomer(custRepr);
        if(_userRepo.exists(customer.getUserName())){
            return Response.status(400).build(); //existing username will return Bad request
        }

        //Add it to db using the repo
        _userRepo.persist(customer);
        return Response.status(201).build();
    }

    @POST
    @Path("/engineer")
    @Consumes(MediaType.APPLICATION_JSON)
    @Transactional
    public Response createCustomer(EngineerRepresentation engRepr){

        if(engRepr ==null){ //null customers are not allowed
            return Response.status(400).build();
        }

        //invalid customers are not allowed
        if(! Validator.IsValidUserInfo(engRepr.firstName, engRepr.lastName, engRepr.email, engRepr.userName, engRepr.password)){
            return Response.status(400).build();
        }


        var customer = _engMapper.toEngineer(engRepr);
        if(_userRepo.exists(customer.getUserName())){
            return Response.status(400).build(); //existing username will return Bad request
        }

        //Add it to db using the repo
        _userRepo.persist(customer);
        return Response.status(201).build();
    }


    @GET
    @Path("/customer/{id}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Transactional
    public Response getCustomerbyId(@PathParam("id") int custId){

        var customer = _userRepo.getCustomerById(custId);

        if(customer==null){
            return Response.status(404).build(); //if query returns nothing,  return NotFound
        }

        //prepare representation
        var custRepr = _custMapper.toRepresentation(customer);

        return Response.ok(custRepr).build();
    }

    @GET
    @Path("/engineer/{id}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Transactional
    public Response getEngineerbyId(@PathParam("id") int engId){

        var engineer = _userRepo.getEngineerById(engId);

        if(engineer==null){
            return Response.status(404).build(); //if query returns nothing,  return NotFound
        }

        //prepare representation
        var engRepr = _engMapper.toRepresentation(engineer);

        return Response.ok(engRepr).build();
    }
}
