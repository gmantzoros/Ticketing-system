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

    /**
     * Creates a new customer based on the provided customer representation.
     * Validates the input for required fields and customer information before creating a new customer.
     *
     * @param custRepr The customer representation containing the information to create a new customer.
     * @return A Response indicating the outcome of the customer creation:
     *         - 400 if the input is invalid or the customer could not be created,
     *         - 201 if the customer was successfully created.
     */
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

    /**
     * Creates a new engineer based on the provided engineer representation.
     * Validates the input for required fields and engineer information before creating a new engineer.
     *
     * @param engRepr The engineer representation containing the information to create a new engineer.
     * @return A Response indicating the outcome of the engineer creation:
     *         - 400 if the input is invalid or the engineer could not be created,
     *         - 201 if the engineer was successfully created.
     */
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

    /**
     * Retrieves the customer with the specified ID.
     * If the customer with the given ID does not exist, a 404 Not Found response is returned.
     * If the customer exists, the customer representation is returned in the response body.
     *
     * @param custId The ID of the customer to retrieve.
     * @return A Response containing:
     *         - 404 if the customer does not exist,
     *         - 200 OK with the customer representation if the customer exists.
     */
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

    /**
     * Retrieves a list of all customers.
     * If no customers exist, a 404 Not Found response is returned.
     * If customers exist, a list of customer representations is returned in the response body.
     *
     * @return A Response containing:
     *         - 404 if no customers are found,
     *         - 200 OK with a list of customer representations if customers exist.
     */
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

    /**
     * Retrieves the engineer with the specified ID.
     * If the engineer with the given ID does not exist, a 404 Not Found response is returned.
     * If the engineer exists, the engineer representation is returned in the response body.
     *
     * @param engId The ID of the engineer to retrieve.
     * @return A Response containing:
     *         - 404 if the engineer does not exist,
     *         - 200 OK with the engineer representation if the engineer exists.
     */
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

    /**
     * Retrieves a list of all engineers.
     * If no engineers exist, a 404 Not Found response is returned.
     * If engineers exist, a list of engineer representations is returned in the response body.
     *
     * @return A Response containing:
     *         - 404 if no engineers are found,
     *         - 200 OK with a list of engineer representations if engineers exist.
     */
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

    /**
     * Updates an engineer's information based on the provided engineer representation.
     * Validates the engineer ID, checks if the engineer exists, and ensures that the username is unique.
     * If the update is successful, a 204 No Content response is returned.
     *
     * @param engId The ID of the engineer to update.
     * @param engRepr The engineer representation containing the updated information.
     * @return A Response indicating:
     *         - 400 if the engineer ID is invalid or the username already exists,
     *         - 404 if the engineer does not exist,
     *         - 204 if the engineer is successfully updated.
     */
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

    /**
     * Updates a customer's information based on the provided customer representation.
     * Validates the customer ID, checks if the customer exists, and ensures that the username is unique.
     * If the update is successful, a 204 No Content response is returned.
     *
     * @param custId The ID of the customer to update.
     * @param custRepr The customer representation containing the updated information.
     * @return A Response indicating:
     *         - 400 if the customer ID is invalid or the username already exists,
     *         - 404 if the customer does not exist,
     *         - 204 if the customer is successfully updated.
     */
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

    /**
     * Retrieves a list of available engineers for a given software system.
     * Validates the software system ID and checks if engineers are available for that system.
     * If no engineers are found, a 404 Not Found response is returned.
     *
     * @param engId The ID of the engineer (not used in the current implementation but included in the method signature).
     * @param softSysId The ID of the software system for which to find available engineers.
     * @return A Response containing:
     *         - 400 if the software system ID is invalid,
     *         - 404 if no engineers are found for the software system,
     *         - 200 OK with a list of available engineers for the software system.
     */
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

    /**
     * Updates the software system assignment for the specified engineer.
     * Validates the engineer and software system IDs, and attempts to update the assignment.
     * If the update is successful, a 204 No Content response is returned.
     * If the engineer is not found, a 404 Not Found response is returned.
     * If a timeout occurs while updating the software system, a 504 Gateway Timeout response is returned.
     *
     * @param engId The ID of the engineer to update.
     * @param softSysId The ID of the software system to assign to the engineer.
     * @return A Response indicating:
     *         - 400 if the engineer or software system IDs are invalid,
     *         - 404 if the engineer is not found,
     *         - 504 if a timeout occurs during the update,
     *         - 204 if the update is successful.
     */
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

    /**
     * Unassigns the specified software system from all engineers.
     * Validates the software system ID and attempts to unassign the system.
     * If successful, a 204 No Content response is returned.
     *
     * @param softSysId The ID of the software system to unassign.
     * @return A Response indicating:
     *         - 400 if the software system ID is invalid,
     *         - 204 if the system is successfully unassigned.
     */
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

    /**
     * Updates and retrieves the performance of the specified engineer.
     * Validates the engineer ID and attempts to update the engineer's performance.
     * If the engineer does not exist, a 404 Not Found response is returned.
     * If the update is successful, a 204 No Content response is returned.
     *
     * @param engId The ID of the engineer whose performance is to be updated.
     * @return A Response indicating:
     *         - 400 if the engineer ID is invalid,
     *         - 404 if the engineer is not found,
     *         - 204 if the performance update is successful.
     */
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

    /**
     * Logs in a user based on the provided login credentials.
     * Accepts a login request in the form of a CustomerRepresentation (which works for both customers and engineers).
     * Validates the login request and checks if the user exists with the given username and password.
     * Returns appropriate responses based on the validation:
     * - 400 if the login request or credentials are invalid,
     * - 404 if no user is found with the provided credentials,
     * - 200 if the user exists and is successfully logged in.
     *
     * @param loginRepr The representation of the login request, containing the username and password.
     * @return A Response indicating the result of the login attempt:
     *         - 400 if the login request or credentials are invalid,
     *         - 404 if the user does not exist with the provided credentials,
     *         - 200 if the login is successful.
     */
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

    /**
     * Deletes the specified engineer based on their ID.
     * Validates the engineer ID and attempts to delete the engineer.
     * If the engineer does not exist, a 404 Not Found response is returned.
     * If the deletion process times out, a 504 Gateway Timeout response is returned.
     * If successful, a 204 No Content response is returned.
     *
     * @param engId The ID of the engineer to be deleted.
     * @return A Response indicating:
     *         - 400 if the engineer ID is invalid,
     *         - 404 if the engineer does not exist,
     *         - 504 if the deletion times out,
     *         - 204 if the engineer is successfully deleted.
     */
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

    /**
     * Deletes the specified customer based on their ID.
     * Validates the customer ID and attempts to delete the customer.
     * If the customer does not exist, a 404 Not Found response is returned.
     * If the deletion process times out, a 504 Gateway Timeout response is returned.
     * If successful, a 204 No Content response is returned.
     *
     * @param custId The ID of the customer to be deleted.
     * @return A Response indicating:
     *         - 400 if the customer ID is invalid,
     *         - 404 if the customer does not exist,
     *         - 504 if the deletion times out,
     *         - 204 if the customer is successfully deleted.
     */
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
                    .entity("ticket microservice timed out").build();
        }

        return Response.status(204).build();
    }
}
