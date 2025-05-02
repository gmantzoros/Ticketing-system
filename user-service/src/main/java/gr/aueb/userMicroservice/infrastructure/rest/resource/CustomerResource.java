package gr.aueb.userMicroservice.infrastructure.rest.resource;

import gr.aueb.userMicroservice.infrastructure.rest.representation.CustomerMapper;
import gr.aueb.userMicroservice.infrastructure.rest.representation.CustomerRepresentation;
import gr.aueb.userMicroservice.service.UserServiceImpl;
import gr.aueb.userMicroservice.util.CallServiceResult;
import gr.aueb.userMicroservice.util.Validator;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.metrics.annotation.Counted;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.enums.SchemaType;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;
import org.eclipse.microprofile.openapi.annotations.parameters.RequestBody;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;

@Path("/user")
@RequestScoped
public class CustomerResource
{
    // Dependencies
    @Inject
    private UserServiceImpl _userService;

    @Inject
    private CustomerMapper _custMapper;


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
    @Operation(
            operationId = "createCustomer",
            summary = "Create a new customer",
            description = "This operation creates a new customer in the system."
    )
    @RequestBody(
            name = "customer",
            description = "Customer details to be created",
            required = true,
            content = @Content(
                    mediaType = MediaType.APPLICATION_JSON,
                    schema = @Schema(implementation = CustomerRepresentation.class)
            )
    )
    @APIResponse(
            responseCode = "201",
            description = "Customer created successfully",
            content = @Content(
                    mediaType = MediaType.APPLICATION_JSON,
                    schema = @Schema(implementation = CustomerRepresentation.class)
            )
    )
    @APIResponse(
            responseCode = "400",
            description = "Invalid input data"
    )
    @Counted(name="createCustomer", description="Increments when a new customer joins " )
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
    @Operation(
            summary = "Retrieve a customer by ID",
            description = "This operation retrieves a customer's details by their unique ID.",
            operationId = "getCustomerById"
    )
    @Parameter(name = "id", description = "ID of the customer to retrieve", required = true)
    @APIResponse(
            responseCode = "200",
            description = "Customer retrieved successfully",
            content = @Content(
                    mediaType = MediaType.APPLICATION_JSON,
                    schema = @Schema(implementation = CustomerRepresentation.class)
            )
    )
    @APIResponse(
            responseCode = "404",
            description = "Customer not found"
    )
    @Counted(name="getCustomerById", description="Increments when a new customer is requested by Id " )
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
    @Operation(
            summary = "Retrieve all customers",
            description = "This operation retrieves a list of all customers in the system.",
            operationId = "getAllCustomers"
    )
    @APIResponse(
            responseCode = "200",
            description = "List of customers retrieved successfully",
            content = @Content(
                    mediaType = MediaType.APPLICATION_JSON,
                    schema = @Schema(implementation = CustomerRepresentation.class, type = SchemaType.ARRAY)
            )
    )
    @APIResponse(
            responseCode = "404",
            description = "No customers found"
    )
    @Counted(name="getCustomers", description="Increments when a all customers are requested" )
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
    @Operation(
            summary = "Update customer by ID",
            description = "This operation updates the customer's details based on their ID.",
            operationId = "updateCustomerById"
    )
    @Parameter(name = "id", description = "ID of the customer to update", required = true)
    @RequestBody(
            name = "customer",
            description = "Customer details to be created",
            required = true,
            content = @Content(
                    mediaType = MediaType.APPLICATION_JSON,
                    schema = @Schema(implementation = CustomerRepresentation.class)
            )
    )
    @APIResponse(
            responseCode = "204",
            description = "Customer updated successfully",
            content = @Content(
                    mediaType = "application/json",
                    schema = @Schema(implementation = CustomerRepresentation.class)
            )
    )
    @APIResponse(
            responseCode = "400",
            description = "Invalid input data or username already exists"
    )
    @APIResponse(
            responseCode = "404",
            description = "Customer not found"
    )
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
    @APIResponse(
            responseCode = "204",
            description = "Customer deleted successfully"
    )
    @APIResponse(
            responseCode = "404",
            description = "Customer not found"
    )
    @APIResponse(
            responseCode = "504",
            description = "Ticket microservice timed out"
    )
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
    @Operation(
            summary = "User login",
            description = "This operation allows a user to log in by providing login credentials.",
            operationId = "loginUser"
    )
    @APIResponse(
            responseCode = "200",
            description = "Login successful"
    )
    @APIResponse(
            responseCode = "400",
            description = "Invalid login format"
    )
    @APIResponse(
            responseCode = "404",
            description = "Username and password combination does not exist"
    )
    @Counted(name="loginUser", description="Increments when a login occurs" )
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
}
