package gr.aueb.userMicroservice.infrastructure.rest.resource;

import gr.aueb.userMicroservice.infrastructure.rest.representation.EngineerMapper;
import gr.aueb.userMicroservice.infrastructure.rest.representation.EngineerRepresentation;
import gr.aueb.userMicroservice.service.UserServiceImpl;
import gr.aueb.userMicroservice.util.CallServiceResult;
import gr.aueb.userMicroservice.util.DelaySingleton;
import gr.aueb.userMicroservice.util.Validator;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.faulttolerance.exceptions.CircuitBreakerOpenException;
import org.eclipse.microprofile.faulttolerance.exceptions.TimeoutException;
import org.eclipse.microprofile.metrics.annotation.Counted;
import org.eclipse.microprofile.metrics.annotation.Timed;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.enums.SchemaType;
import org.eclipse.microprofile.openapi.annotations.media.Content;
import org.eclipse.microprofile.openapi.annotations.media.Schema;
import org.eclipse.microprofile.openapi.annotations.parameters.Parameter;
import org.eclipse.microprofile.openapi.annotations.parameters.RequestBody;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;

@Path("/user")
@RequestScoped
public class EngineerResource {

    // Dependencies
    @Inject
    private UserServiceImpl _userService;

    @Inject
    private EngineerMapper _engMapper;

    @Inject
    private DelaySingleton _delay;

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
    @Operation(
            operationId = "createEngineer",
            summary = "Create a new engineer",
            description = "This operation creates a new engineer."
    )
    @RequestBody(
            name = "engineer",
            description = "Engineer details to be created",
            required = true,
            content = @Content(
                    mediaType = MediaType.APPLICATION_JSON,
                    schema = @Schema(implementation = EngineerRepresentation.class)
            )
    )
    @APIResponse(
            responseCode = "201",
            description = "Engineer created successfully",
            content = @Content(
                    mediaType = MediaType.APPLICATION_JSON,
                    schema = @Schema(implementation = EngineerRepresentation.class)
            )
    )
    @APIResponse(
            responseCode = "400",
            description = "Invalid input data"
    )
    @Counted(name="createEngineer", description="Increments when a new engineer joins" )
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
     * Retrieves the engineer with the specified ID.
     * @param engId The ID of the engineer to retrieve.
     * @return A Response containing:
     *         - 404 if the engineer does not exist,
     *         - 200 OK with the engineer representation if the engineer exists.
     */
    @GET
    @Path("/engineer/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(
            operationId = "getEngineerById",
            summary = "Retrieve an engineer by ID",
            description = "This operation retrieves an engineer's details by their unique ID."
    )
    @Parameter(name = "id", description = "ID of the engineer to retrieve", required = true)
    @APIResponse(
            responseCode = "200",
            description = "Engineer retrieved successfully",
            content = @Content(
                    mediaType = MediaType.APPLICATION_JSON,
                    schema = @Schema(implementation = EngineerRepresentation.class)
            )
    )
    @APIResponse(
            responseCode = "404",
            description = "Engineer with given id not found"
    )
    public Response getEngineerById(@PathParam("id") int engId) throws InterruptedException {

        //test delay for testing ticket microservice fault tolerance
        Thread.sleep(_delay.getTestDelay());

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
     * @return A Response containing:
     *         - 404 if no engineers are found,
     *         - 200 OK with a list of engineer representations if engineers exist.
     */
    @GET
    @Path("/engineer")
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(
            operationId = "getEngineers",
            summary = "Retrieve all engineers",
            description = "This operation retrieves a list of all engineers in the system."
    )
    @APIResponse(
            responseCode = "200",
            description = "List of engineers retrieved successfully",
            content = @Content(
                    mediaType = MediaType.APPLICATION_JSON,
                    schema = @Schema(implementation = EngineerRepresentation.class, type = SchemaType.ARRAY)
            )
    )
    @APIResponse(
            responseCode = "404",
            description = "No engineers found"
    )
    @Timed(name = "getEngineers", description = "Measures the rate that all engineers are requested")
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
    @Operation(
            operationId = "updateEngineerById",
            summary = "Update engineer details by ID",
            description = "This operation updates an engineer's details based on their ID."
    )
    @APIResponse(
            responseCode = "204",
            description = "Engineer updated successfully"
    )
    @APIResponse(
            responseCode = "400",
            description = "Invalid input data or username of engineer already exists"
    )
    @APIResponse(
            responseCode = "404",
            description = "Engineer not found"
    )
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
     * Retrieves a list of available engineers for a given software system.
     * Validates the software system ID and checks if engineers are available for that system.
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
    @Operation(
            operationId = "getAvailableEngineersForSystem",
            summary = "Get available engineers for a software system",
            description = "This operation retrieves a list of engineers available for a specific software system."
    )
    @Parameter(name = "engId", description = "ID of the engineer to retrieve", required = true)
    @Parameter(name = "softSysId", description = "ID of the software system to retrieve", required = true)
    @APIResponse(
            responseCode = "200",
            description = "List of available engineers for the software system",
            content = @Content(
                    mediaType = MediaType.APPLICATION_JSON,
                    schema = @Schema(implementation = EngineerRepresentation.class, type = SchemaType.ARRAY)
            )
    )
    @APIResponse(
            responseCode = "400",
            description = "Invalid software system ID"
    )
    @APIResponse(
            responseCode = "404",
            description = "No engineers found for the system"
    )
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
    @Operation(
            operationId = "updateEngineerSoftwareSystem",
            summary = "Update engineer's software system",
            description = "This operation assigns a software system to an engineer."
    )
    @Parameter(name = "engId", description = "ID of the engineer to retrieve", required = true)
    @Parameter(name = "softSysId", description = "ID of the software system to retrieve", required = true)
    @APIResponse(
            responseCode = "204",
            description = "Engineer’s software system updated successfully"
    )
    @APIResponse(
            responseCode = "400",
            description = "Invalid input data"
    )
    @APIResponse(
            responseCode = "404",
            description = "Engineer or software system not found"
    )
    @APIResponse(
            responseCode = "504",
            description = "Software system microservice timed out"
    )
    @Counted(name = "updateEngineerSoftwareSystem", description = "increments when an engineer changed their assigned system")
    public Response updateEngineerSoftwareSystem(@PathParam("engId") int engId,@PathParam("softSysId") int softSysId){

        //Reject invalid ids
        if(engId<=0) return Response.status(400).entity("invalid id").build();
        if(softSysId<=0) return Response.status(400).entity("invalid id").build();

        // Try to update the soft system
        try{
            var updateResult = _userService.updateSoftSysOfEngineer(engId,softSysId);
            if(updateResult== CallServiceResult.FAILURE){
                return Response.status(404).entity("engineer not found").build();
            }

            return Response.status(204).build();
        }
        catch (TimeoutException e){
            return Response.status(504)
                    .entity("Software system microservice timed out").build();
        }
        catch (CircuitBreakerOpenException ex){
            return Response.status(504)
                    .entity("Software system microservice is temporarily down, circuit breaker open").build();
        }
        catch (ProcessingException pex){
            return Response.status(504)
                    .entity("Could not establish connection to software system microservice").build();
        }
    }

    /**
     * Unassigns the specified software system from all engineers.
     * Validates the software system ID and attempts to unassign the system.
     * @param softSysId The ID of the software system to unassign.
     * @return A Response indicating:
     *         - 400 if the software system ID is invalid,
     *         - 204 if the system is successfully unassigned.
     */
    @PUT
    @Path("/engineer/unassignSystem/{softSysId}")
    @Transactional
    @Operation(
            operationId = "unassignEngineerSoftwareSystem",
            summary = "Unassign engineer from a software system",
            description = "This operation unassigns an engineer from a software system."
    )
    @Parameter(name = "softSysId", description = "ID of the software system to retrieve", required = true)
    @APIResponse(
            responseCode = "204",
            description = "Engineer unassigned from the software system successfully"
    )
    @APIResponse(
            responseCode = "400",
            description = "Invalid software system ID"
    )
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
     * @param engId The ID of the engineer whose performance is to be updated.
     * @return A Response indicating:
     *         - 400 if the engineer ID is invalid,
     *         - 404 if the engineer is not found,
     *         - 204 if the performance update is successful.
     */
    @GET
    @Path("/engineer/{engId}/performance")
    @Transactional
    @Operation(
            operationId = "updateEngineerPerformance",
            summary = "Update performance of an engineer",
            description = "This operation updates the performance of an engineer and retrieves the updated information."
    )
    @Parameter(name = "engId", description = "ID of the engineer to retrieve", required = true)
    @APIResponse(
            responseCode = "204",
            description = "Performance of engineer updated successfully"
    )
    @APIResponse(
            responseCode = "400",
            description = "Invalid engineer ID"
    )
    @APIResponse(
            responseCode = "404",
            description = "Engineer not found"
    )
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
     * Deletes the specified engineer based on their ID.
     * Validates the engineer ID and attempts to delete the engineer.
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
    @Operation(
            operationId = "deleteEngineer",
            summary = "Delete an engineer",
            description = "This operation deletes an engineer from the system."
    )
    @Parameter(name = "engId", description = "ID of the engineer to retrieve", required = true)
    @APIResponse(
            responseCode = "204",
            description = "Engineer deleted successfully"
    )
    @APIResponse(
            responseCode = "400",
            description = "Invalid engineer ID"
    )
    @APIResponse(
            responseCode = "404",
            description = "Engineer not found"
    )
    @APIResponse(
            responseCode = "504",
            description = "Ticket microservice timed out"
    )
    public Response deleteEngineer(@PathParam("engId") int engId){

        //Reject invalid ids
        if(engId<=0) return Response.status(400).build(); //Invalid id is BadRequest

        // Try to get Engineer with engId
        var engineer = _userService.getEngineerById(engId);
        if(engineer==null){
            return Response.status(404).build(); //if query returns nothing,  return NotFound
        }

        // try to delete the engineer and send a call to unassign their open tickets
        try{
            var deletionResult = _userService.deleteEngineerById(engId);
            return Response.status(204).build();
        }
        catch (TimeoutException e){
            return Response.status(504)
                    .entity("Ticket microservice timed out").build();
        }
        catch (CircuitBreakerOpenException ex){
            return Response.status(504)
                    .entity("Ticket microservice is temporarily down, circuit breaker open").build();
        }
        catch (ProcessingException pex){
            return Response.status(504)
                    .entity("Could not establish connection to ticket microservice").build();
        }
    }

    /**
     * Toggles the artificial delay used for testing timeouts in the User Microservice.
     * This endpoint enables or disables a delay in the engineer-related endpoints
     * (e.g., to simulate slow responses and test timeout or circuit breaker mechanisms).
     * When enabled, certain endpoints (like {@code getEngineerById}) will introduce a fixed delay (e.g., Thread.sleep).
     * When disabled, the endpoints will respond normally without delay.
     *
     * @return HTTP 204 No Content when the delay is successfully toggled.
     */
    @PUT
    @Path("/engineer/delay")
    public Response toggleDelay(){
        _delay.toggleDelay();
        return Response.status(204).build();
    }
}
