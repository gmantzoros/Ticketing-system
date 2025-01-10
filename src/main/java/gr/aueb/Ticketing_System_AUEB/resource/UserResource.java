package gr.aueb.Ticketing_System_AUEB.resource;

import gr.aueb.Ticketing_System_AUEB.persistence.SoftwareSystemRepository;
import gr.aueb.Ticketing_System_AUEB.persistence.TicketRepository;
import gr.aueb.Ticketing_System_AUEB.persistence.UserRepository;
import gr.aueb.Ticketing_System_AUEB.representation.*;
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
    SoftwareSystemRepository _softSysRepo;

    @Inject
    TicketRepository _ticketRepo;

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
        if(_userRepo.userNameExists(customer.getUserName())){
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
    public Response createEngineer(EngineerRepresentation engRepr){

        if(engRepr ==null){ //null customers are not allowed
            return Response.status(400).build();
        }

        //invalid customers are not allowed
        if(! Validator.IsValidUserInfo(engRepr.firstName, engRepr.lastName, engRepr.email, engRepr.userName, engRepr.password)){
            return Response.status(400).build();
        }


        var customer = _engMapper.toEngineer(engRepr);
        if(_userRepo.userNameExists(customer.getUserName())){
            return Response.status(400).build(); //existing username will return Bad request
        }

        //Add it to db using the repo
        _userRepo.persist(customer);
        return Response.status(201).build();
    }


    @GET
    @Path("/customer/{id}")
    @Produces(MediaType.APPLICATION_JSON)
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
    @Produces(MediaType.APPLICATION_JSON)
    @Transactional
    public Response getEngineerById(@PathParam("id") int engId){

        var engineer = _userRepo.getEngineerById(engId);

        if(engineer==null){
            return Response.status(404).build(); //if query returns nothing,  return NotFound
        }

        //prepare representation
        var engRepr = _engMapper.toRepresentation(engineer);

        return Response.ok(engRepr).build();
    }

    @PUT
    @Path("/engineer/{id}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Transactional
    public Response updateEngineerById(@PathParam("id") int engId, EngineerRepresentation engRepr){
        //Reject invalid ids
        if(engId<=0) return Response.status(400).build();

        var engineer = _userRepo.getEngineerById(engId);
        if(engineer==null){
            return Response.status(404).build(); //if query returns nothing,  return NotFound
        }

        //get the info from representaion
        var engineerFromRepr = _engMapper.toEngineer(engRepr);
        if(_userRepo.userNameExists(engineerFromRepr.getUserName())){
            return Response.status(400).build(); //existing username will return Bad request
        }

        //Update the valid engineer
        _userRepo.updateUser(engId,engineerFromRepr);

        return Response.status(204).build();
    }

    @PUT
    @Path("/customer/{id}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Transactional
    public Response updateCustomerById(@PathParam("id") int custId, CustomerRepresentation custRepr){
        //Reject invalid ids
        if(custId<=0) return Response.status(400).build();

        var customer = _userRepo.getCustomerById(custId);
        if(customer ==null){
            return Response.status(404).build(); //if query returns nothing,  return NotFound
        }

        //get the info from representaion
        var customerFromRepr = _custMapper.toCustomer(custRepr);
        if(_userRepo.userNameExists(customerFromRepr.getUserName())){
            return Response.status(400).build(); //existing username will return Bad request
        }

        //Update the valid customer
        _userRepo.updateUser(custId,customerFromRepr);

        return Response.status(204).build();
    }

    @PUT
    @Path("/engineer/{engId}/softSystem/{softSysId}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Transactional
    public Response updateEngineerSoftwareSystem(@PathParam("engId") int engId,@PathParam("softSysId") int softSysId){
        //Reject invalid ids
        if(engId<=0) return Response.status(400).build();
        if(softSysId<=0) return Response.status(400).build();

        //Get Engineer
        var engineer = _userRepo.getEngineerById(engId);
        if(engineer==null){
            return Response.status(404).build(); //if query returns nothing,  return NotFound
        }

        //Get SoftwareSystem
        var softSys = _softSysRepo.findSystemById(softSysId);
        if(softSys.isEmpty()){
            return Response.status(404).build(); //if query returns nothing,  return NotFound
        }

        //Update the software system of the engineer
        engineer.setSystem(softSys.get());
        _userRepo.persist(engineer);

        return Response.status(204).build();
    }

    @GET
    @Path("/engineer/{engId}/performance")
    @Transactional
    public Response updateAndGetPerformance(@PathParam("engId") int engId){

        //Reject invalid ids
        if(engId<=0) return Response.status(400).build(); //Invalid id is BadRequest

        // Try to get Engineer with engId
        var engineer = _userRepo.getEngineerById(engId);
        if(engineer==null){
            return Response.status(404).build(); //if query returns nothing,  return NotFound
        }

        // Calculate the newest performance based on closed tickets
        var performance = _ticketRepo.getPerformance(engId);
        //No closed tickets means that performance cannot be calculated
        if(performance==null) {
            Response.status(204).build();
        }


        // Set the new performance to the dB
        _userRepo.setEngineerPerformance(engId,performance);

        return Response.status(204).build();
    }

    @POST
    @Path("/login")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @Transactional
    public Response loginUser(CustomerRepresentation loginRepr) { //Using CustomerRepresentation but works with engineer too

        if(loginRepr ==null){
            return Response.status(400).entity("Login representation is null").build();
        }

        if (loginRepr.userName == null || loginRepr.password == null) {
            return Response.status(400).entity("Invalid login request.").build();
        }

        var user = _userRepo.findByUsernameAndPassword(loginRepr.userName, loginRepr.password);
        if (user == null) {
            return Response.status(404).entity("User with those credentials does not exist.").build();
        }

        return Response.status(200).entity("User exists and is logged in.").build();
    }

    @DELETE
    @Path("/engineer/{engId}")
    @Transactional
    public Response deleteEngineer(@PathParam("engId") int engId){

        //Reject invalid ids
        if(engId<=0) return Response.status(400).build(); //Invalid id is BadRequest

        // Try to get Engineer with engId
        var engineer = _userRepo.getEngineerById(engId);
        if(engineer==null){
            return Response.status(404).build(); //if query returns nothing,  return NotFound
        }

        _userRepo.deleteEngineerById(engId);

        return Response.status(204).build();
    }

    @DELETE
    @Path("/customer/{custId}")
    @Transactional
    public Response deleteCustomer(@PathParam("custId") int custId){

        //Reject invalid ids
        if(custId<=0) return Response.status(400).build(); //Invalid id is BadRequest

        // Try to get Engineer with engId
        var customer = _userRepo.getCustomerById(custId);
        if(customer ==null){
            return Response.status(404).build(); //if query returns nothing,  return NotFound
        }

        _userRepo.deleteCustomerById(custId);

        return Response.status(204).build();
    }
}
