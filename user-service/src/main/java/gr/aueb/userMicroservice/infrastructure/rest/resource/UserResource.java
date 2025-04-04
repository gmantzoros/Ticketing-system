package gr.aueb.userMicroservice.infrastructure.rest.resource;

import gr.aueb.userMicroservice.infrastructure.rest.representation.CustomerMapper;
import gr.aueb.userMicroservice.infrastructure.rest.representation.CustomerRepresentation;
import gr.aueb.userMicroservice.infrastructure.rest.representation.EngineerMapper;
import gr.aueb.userMicroservice.infrastructure.rest.representation.EngineerRepresentation;
import gr.aueb.userMicroservice.service.UserServiceImpl;
import gr.aueb.userMicroservice.util.CallServiceResult;
import gr.aueb.userMicroservice.util.Validator;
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
    // Dependencies
    @Inject
    private UserServiceImpl _userService;

    @Inject
    private CustomerMapper _custMapper;

    @Inject
    private EngineerMapper _engMapper;

    @POST
    @Path("/customer")
    @Consumes(MediaType.APPLICATION_JSON)
    @Transactional
    public Response createCustomer(CustomerRepresentation custRepr){

        // Null and invalid customers not allowed
        if(custRepr ==null){
            return Response.status(400).build();
        }
        if(! Validator.IsValidUserInfo(custRepr.firstName, custRepr.lastName, custRepr.email, custRepr.userName, custRepr.password)){
            return Response.status(400).build();
        }

        // Extract Customer from representation
        var customer = _custMapper.toCustomer(custRepr);

        // Try to create new customer
        var wasSuccessfullyCreated = _userService.tryCreateCustomer(customer);
        if(! wasSuccessfullyCreated) return Response.status(400).build();
        return Response.status(201).build();
    }

    @POST
    @Path("/engineer")
    @Consumes(MediaType.APPLICATION_JSON)
    @Transactional
    public Response createEngineer(EngineerRepresentation engRepr){

        // Null and invalid engineers not allowed
        if(engRepr ==null){ //null customers are not allowed
            return Response.status(400).build();
        }
        if(! Validator.IsValidUserInfo(engRepr.firstName, engRepr.lastName, engRepr.email, engRepr.userName, engRepr.password)){
            return Response.status(400).build();
        }

        // Try to create new engineer from the representation values
        var engineer = _engMapper.toEngineer(engRepr);
        var wasSuccessfullyCreated = _userService.tryCreateEngineer(engineer);
        if(! wasSuccessfullyCreated) return Response.status(400).build();
        return Response.status(201).build();
    }

    @GET
    @Path("/customer/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getCustomerById(@PathParam("id") int custId){

        // Check if customer with given id exists
        var customer = _userService.getCustomerById(custId);
        if(customer==null){
            return Response.status(404).build(); //if query returns nothing,  return NotFound
        }

        // Return customer representation
        var custRepr = _custMapper.toRepresentation(customer);
        return Response.ok(custRepr).build();
    }

    @GET
    @Path("/customer")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getCustomers(){

        // Check for customers
        var customers = _userService.getCustomers();
        if(customers.isEmpty()){
            return Response.status(404).build(); //if query returns nothing,  return NotFound
        }

        // Return customer representation
        var custReprList = _custMapper.toRepresentationList(customers);
        return Response.ok(custReprList).build();
    }

    @GET
    @Path("/engineer/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getEngineerById(@PathParam("id") int engId){

        // Check if engineer with given id exists
        var engineer = _userService.getEngineerById(engId);
        if(engineer==null){
            return Response.status(404).build(); //if query returns nothing,  return NotFound
        }

        // Return engineer representation
        var engRepr = _engMapper.toRepresentation(engineer);
        return Response.ok(engRepr).build();
    }

    @GET
    @Path("/engineer")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getEngineers(){

        // Check if engineer with given id exists
        var engineers = _userService.getEngineers();
        if(engineers.isEmpty()){
            return Response.status(404).build(); //if query returns nothing,  return NotFound
        }

        // Return engineer representation
        var engReprList = _engMapper.toRepresentationList(engineers);
        return Response.ok(engReprList).build();
    }

    @PUT
    @Path("/engineer/{id}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Transactional
    public Response updateEngineerById(@PathParam("id") int engId, EngineerRepresentation engRepr){

        //Reject invalid ids
        if(engId<=0) return Response.status(400).build();

        // Check if engineer with given id exists
        var engineer = _userService.getEngineerById(engId);
        if(engineer==null){
            return Response.status(404).build();
        }

        // Get the new info from representation
        var engineerFromRepr = _engMapper.toEngineer(engRepr);
        var username = engineerFromRepr.getUserName();
        if(_userService.userNameExists(username)){
            return Response.status(400).build(); //existing username will return Bad request
        }

        //Update the valid engineer
        _userService.updateUser(engId,engineerFromRepr);
        return Response.status(204).build();
    }

    @PUT
    @Path("/customer/{id}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Transactional
    public Response updateCustomerById(@PathParam("id") int custId, CustomerRepresentation custRepr){
        //Reject invalid ids
        if(custId<=0) return Response.status(400).build();

        var customer = _userService.getCustomerById(custId);
        if(customer ==null){
            return Response.status(404).build(); //if query returns nothing,  return NotFound
        }

        //get the info from representaion
        var customerFromRepr = _custMapper.toCustomer(custRepr);
        if(_userService.userNameExists(customerFromRepr.getUserName())){
            return Response.status(400).build(); //existing username will return Bad request
        }

        //Update the valid customer
        _userService.updateUser(custId,customerFromRepr);

        return Response.status(204).build();
    }

    @GET
    @Path("/engineer/assign/{softSysId}")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getAvailableEngineersForSystem(@PathParam("engId") int engId, @PathParam("softSysId") int softSysId){

        //Reject invalid ids
        if(softSysId<=0) return Response.status(400).entity("softSysId must be positive").build();

        var engineersList = _userService.getEngineersOfSoftSystem(softSysId);
        if(engineersList.isEmpty()) return Response.status(404).entity("no engineers found for system").build();
        return Response.ok(engineersList).build();
    }

    @PUT
    @Path("/engineer/{engId}/softSystem/{softSysId}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Transactional
    public Response updateEngineerSoftwareSystem(@PathParam("engId") int engId,@PathParam("softSysId") int softSysId){

        //Reject invalid ids
        if(engId<=0) return Response.status(400).entity("invalid id").build();
        if(softSysId<=0) return Response.status(400).entity("invalid id").build();

        // Try to update the soft system
        var updateResult = _userService.updateSoftSysOfEngineer(engId,softSysId);

        if(updateResult== CallServiceResult.FAILURE){
            return Response.status(404).entity("engineer not found").build();
        }

        if(updateResult== CallServiceResult.TIMEOUT){
            return Response.status(504)
                    .entity("software system microservice timed out").build();
        }

        return Response.status(204).build();
    }

    @PUT
    @Path("/engineer/unassignSystem/{softSysId}")
    @Transactional
    public Response unassignEngineerSoftwareSystem(@PathParam("softSysId") int softSysId){

        //Reject invalid ids
        if(softSysId<=0) return Response.status(400).build();

        // Try to update the soft system
        // Note: If the requested system does not exist, nothing will happen
        _userService.unassignSystemFromEngineers(softSysId);
        return Response.status(204).build();
    }

    @GET
    @Path("/engineer/{engId}/performance")
    @Transactional
    public Response updateAndGetPerformance(@PathParam("engId") int engId){

        //Reject invalid ids
        if(engId<=0) return Response.status(400).build();

        // Try to get Engineer with engId
        var engineer = _userService.getEngineerById(engId);
        if(engineer==null){
            return Response.status(404).build();
        }

        // Update performance
        _userService.updatePerformanceOfEngineer(engId);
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

        var username = loginRepr.userName;
        var password =loginRepr.password;
        var user = _userService.findByUsernameAndPassword(username, password);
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
        var engineer = _userService.getEngineerById(engId);
        if(engineer==null){
            return Response.status(404).build(); //if query returns nothing,  return NotFound
        }

        // try to delete the engineer and send a call to unassign their open tickets
        var deletionResult = _userService.deleteEngineerById(engId);

        if(deletionResult== CallServiceResult.TIMEOUT){
            return Response.status(504)
                    .entity("ticket microservice timed out").build();
        }

        return Response.status(204).build();
    }

    @DELETE
    @Path("/customer/{custId}")
    @Transactional
    public Response deleteCustomer(@PathParam("custId") int custId){

        //Reject invalid ids
        if(custId<=0) return Response.status(400).build(); //Invalid id is BadRequest

        // Try to get Customer with customerId
        var customer = _userService.getCustomerById(custId);
        if(customer ==null){
            return Response.status(404).build(); //if query returns nothing,  return NotFound
        }

        var deletionResult = _userService.deleteCustomerById(custId);

        if(deletionResult== CallServiceResult.TIMEOUT){
            return Response.status(504)
                    .entity("software system microservice timed out").build();
        }

        return Response.status(204).build();
    }
}
