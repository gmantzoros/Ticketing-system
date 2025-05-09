package gr.aueb.softwareSystemMicroservice.infrastructure.rest.resource;

import gr.aueb.softwareSystemMicroservice.domain.SoftwareSystem;
import gr.aueb.softwareSystemMicroservice.infrastructure.rest.representation.SoftwareSystemMapper;
import gr.aueb.softwareSystemMicroservice.infrastructure.rest.representation.SoftwareSystemRepresentation;
import gr.aueb.softwareSystemMicroservice.services.SoftwareSystemServiceImpl;
import gr.aueb.softwareSystemMicroservice.util.CallServiceResult;
import gr.aueb.softwareSystemMicroservice.util.DelaySingleton;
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
import org.eclipse.microprofile.openapi.annotations.tags.Tag;
import org.mapstruct.factory.Mappers;

import java.util.List;

@Path("/softwareSystem")
@RequestScoped
@Tag(name = "Software System Resource", description = "A set of endpoints for CRUD operations on software systems")
public class SoftwareSystemResource {

	// Dependencies
    @Inject
    private SoftwareSystemServiceImpl _softSysService;

    @Inject
    private SoftwareSystemMapper _softwareSysMapper;

    @Inject
    private DelaySingleton _delay;

    /**
     * Creates a new software system
     * @param softwareSystemRepresentation The details of the soft system to be created.
     * @return Response
     */
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Transactional
    @Operation(operationId = "createSoftwareSystem",
            summary = "Creates a new software system",
            description = "Creates a new software system from the given software system representation, if the same name doesn't already exist")
    @RequestBody(
            required = true,
            content = @Content(
                    mediaType = MediaType.APPLICATION_JSON,
                    schema = @Schema(implementation = SoftwareSystemRepresentation.class))
    )
    @APIResponse(responseCode = "201",
                description = "The software system was created successfully",
                content = @Content(mediaType =MediaType.APPLICATION_JSON,
                                    schema = @Schema(implementation = SoftwareSystemRepresentation.class)))
    @APIResponse(responseCode = "400",
            description = "A null name was provided or the name already existed")
    @Timed(name="createSoftwareSystem", description = "Time taken to create a software system")
    public Response createSoftwareSystem(SoftwareSystemRepresentation softwareSystemRepresentation) {

        // Check if software system representation is valid
    	if (softwareSystemRepresentation.systemName == null) {
            return Response.status(Response.Status.BAD_REQUEST).entity("System name is null").build();
        }
        SoftwareSystem softwareSystem = _softwareSysMapper.toSoftSystem(softwareSystemRepresentation);

        //Try to create the new system
        var systemCreationSucceeded = _softSysService.tryCreateSoftwareSystem(softwareSystem);
        if(!systemCreationSucceeded) return Response.status(Response.Status.BAD_REQUEST).entity("System name already exists").build();
        return Response.status(Response.Status.CREATED).entity(softwareSystemRepresentation).build();

    }

    /**
     * Returns all software systems
     * @return Response
     */
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    @Operation(
            operationId = "getAllSoftwareSystems",
            summary = "Retrieves all software systems",
            description = "Returns a list of all available software systems."
    )
    @APIResponse(
            responseCode = "200",
            description = "A list of software systems",
            content = @Content(mediaType = MediaType.APPLICATION_JSON,
                    schema = @Schema(implementation = SoftwareSystemRepresentation.class,
                                    type = SchemaType.ARRAY))
    )
    @Counted(name="getAllSystems",description = "Increments when all software systems are requested")
    public Response getAllSoftwareSystems() {

        // Get the systems
        List<SoftwareSystem> softwareSystems = _softSysService.getSystems();

        // Return the representations of the systems
        List<SoftwareSystemRepresentation> representations = Mappers.getMapper(SoftwareSystemMapper.class).toSoftSystemRepresentationList(softwareSystems);
        return Response.ok(representations).build();
    }

    /**
     * Returns the software system with the requested id, if it exists.
     * @param Id The requested id
     * @return A response containing the system
     */
    @GET
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    @Transactional
    @Operation(
            operationId = "getSystemById",
            summary = "Gets a software system by ID",
            description = "Returns the software system associated with the given ID."
    )
    @APIResponse(
            responseCode = "200",
            description = "The requested software system",
            content = @Content(mediaType = MediaType.APPLICATION_JSON,
                    schema = @Schema(implementation = SoftwareSystemRepresentation.class))
    )
    @APIResponse(
            responseCode = "400",
            description = "Invalid system ID format"
    )
    @APIResponse(
            responseCode = "404",
            description = "The requested system was not found"
    )
    @Counted(name="getSystemById", description = "Increments when we get a system bu its id")
    public Response getSystemById(@PathParam("id") String Id) throws InterruptedException {

        //test delay for testing ticket microservice fault tolerance
        Thread.sleep(_delay.getTestDelay());

    	// Check if the parameter can be parsed as integer
        int systemId;
        try {
            systemId = Integer.parseInt(Id);
        } catch (NumberFormatException e) {
            return Response.status(Response.Status.BAD_REQUEST).entity("Invalid System ID").build();
        }

        //test delay
        Thread.sleep(_delay.getTestDelay());

        // Search for a system with specified id in the database
        var system = _softSysService.findSystemById(systemId);
        if(system==null){
            return Response.status(404).build(); //if query returns nothing,  return NotFound
        }

        // Prepare representation and return Ok
        var systemRepresentation = Mappers.getMapper(SoftwareSystemMapper.class).toRepresentation(system);
        return Response.ok(systemRepresentation).build();
    }

    /**
     * Updates a software system of the specified id, if it exists.
     * @param id The requested Id
     * @param systRepr The system representation of the new system .
     * @return A response based on the result.
     */
    @PUT
    @Path("/{id}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Transactional
    @Operation(
            operationId = "updateSystemName",
            summary = "Updates a software system's name",
            description = "Updates the name of the software system with the given ID, if it exists and the new name is not taken."
    )
    @Parameter()
    @RequestBody(
            required = true,
            content = @Content(
                    mediaType = MediaType.APPLICATION_JSON,
                    schema = @Schema(implementation = SoftwareSystemRepresentation.class))
    )
    @Parameter(name = "id", description = "ID of the system to update", required = true)
    @APIResponse(
            responseCode = "204",
            description = "System name updated successfully"
    )
    @APIResponse(
            responseCode = "400",
            description = "Invalid input name or name already exists"
    )
    @APIResponse(
            responseCode = "404",
            description = "System with the given id not found"
    )
    @Timed(name="updateSystemName", description = "Time taken to update a software system's name")
    public Response updateSystemName(@PathParam("id") Integer id, SoftwareSystemRepresentation systRepr) {
        if (systRepr == null || systRepr.systemName == null) {
            return Response.status(400).entity("The system name is null.").build();
        }
        
        SoftwareSystem system = _softSysService.findSystemById(id);
        if (system == null) {
            return Response.status(404).entity("System with id " + id + " does not exist.").build();
        }

        // Check if system with the specified name already exists
        var systemName = systRepr.systemName;
        SoftwareSystem existingSystem = _softSysService.findSystemByName(systemName);
        if (existingSystem != null && !existingSystem.getId().equals(id)) {
            return Response.status(Response.Status.BAD_REQUEST).entity("System name already exists").build();
        }

        // Update system
        _softSysService.updateSystemName(id, systemName);
        return Response.status(204).build();
    }

    /**
     * Deletes the software system of the specified id, if it exists.
     * @param systemId The requested Id
     * @return A response based on the result.
     */
    @DELETE
    @Path("{systemId}")
    @Transactional
    @Operation(
            operationId = "deleteSoftwareSystem",
            summary = "Deletes a software system",
            description = "Deletes the software system with the given ID, if it exists."
    )
    @Parameter(name = "systemId", description = "ID of the system to delete", required = true)
    @APIResponse(
            responseCode = "204",
            description = "System deleted successfully"
    )
    @APIResponse(
            responseCode = "400",
            description = "Invalid given software system ID"
    )
    @APIResponse(
            responseCode = "404",
            description = "Software system not found"
    )
    @APIResponse(
            responseCode = "504",
            description = "User microservice timed out"
    )
    @Timed(name="deleteSystem", description = "Time taken to delete a software system")
    public Response deleteSystem(@PathParam("systemId") int systemId){

        // Reject invalid id / bad request
        if(systemId<=0) {
        	return Response.status(400).build(); 
        }

        // try to delete
        try{
            var deletionResult = _softSysService.tryDeleteSystemById(systemId);

            if(deletionResult == CallServiceResult.FAILURE){
                return Response.status(404).entity("system not found").build();
            }
            return Response.status(204).build();
        }
        catch (TimeoutException e){
            return Response.status(504)
                    .entity("User microservice timed out").build();
        }
        catch (CircuitBreakerOpenException ex){
            return Response.status(504)
                    .entity("User microservice is temporarily down, circuit breaker open").build();
        }
        catch (ProcessingException pex){
            return Response.status(504)
                    .entity("Could not establish connection to user microservice").build();
        }

    }

    @PUT
    @Path("/delay")
    public Response toggleDelay(){
        _delay.toggleDelay();
        return Response.status(204).build();
    }
}
