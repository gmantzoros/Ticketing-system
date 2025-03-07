package gr.aueb.Ticketing_System_AUEB.resource;

import gr.aueb.Ticketing_System_AUEB.representation.SoftwareSystemMapper;
import gr.aueb.Ticketing_System_AUEB.representation.SoftwareSystemRepresentation;

import java.util.List;

import gr.aueb.Ticketing_System_AUEB.service.SoftwareSystemServiceImpl;
import org.mapstruct.factory.Mappers;

import gr.aueb.Ticketing_System_AUEB.domain.SoftwareSystem;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.DELETE;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/softwareSystem")
@RequestScoped
public class SoftwareSystemResource {

	// Dependencies
    @Inject
    SoftwareSystemServiceImpl _softSysService;

    @Inject
    SoftwareSystemMapper _softwareSysMapper;
    
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Transactional
    public Response createSoftwareSystem(SoftwareSystemRepresentation softwareSystemRepresentation) {

        // Check if soft sys representation is valid
    	if (softwareSystemRepresentation.systemName == null) {
            return Response.status(Response.Status.BAD_REQUEST).entity("System name is null").build();
        }

        //Try to create the new system
        SoftwareSystem softwareSystem = _softwareSysMapper.toSoftSystem(softwareSystemRepresentation);
        var systemCreationSucceeded = _softSysService.tryCreateSoftwareSystem(softwareSystem);
        if(!systemCreationSucceeded) return Response.status(Response.Status.BAD_REQUEST).entity("System name already exists").build();
        return Response.status(Response.Status.CREATED).entity(softwareSystemRepresentation).build();

//        // Search system by name
//
//        var systemName = softwareSystem.getSystemName();
//
//        // Check if a system with the given name already exists
//        if (_softSysService.findSystemByName(systemName) != null) {
//            return Response.status(Response.Status.BAD_REQUEST).entity("System name already exists").build();
//        }
//
//        // Save the new software system to Db
//        _softSysService.persistNewSystem(softwareSystem);
//        return Response.status(Response.Status.CREATED).entity(softwareSystemRepresentation).build();
    }
    
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getAllSoftwareSystems() {

        // Get the systems
        List<SoftwareSystem> softwareSystems = _softSysService.getSystems();

        // Return the representations of the systems
        List<SoftwareSystemRepresentation> representations = Mappers.getMapper(SoftwareSystemMapper.class).toSoftSystemRepresentationList(softwareSystems);
        return Response.ok(representations).build();
    }
    
    @GET
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    @Transactional
    public Response getSystemById(@PathParam("id") String Id){
    	
    	// Check if param can be parsed as integer
        int systemId;
        try {
            systemId = Integer.parseInt(Id);
        } catch (NumberFormatException e) {
            return Response.status(Response.Status.BAD_REQUEST).entity("Invalid System ID").build();
        }

        // Search for system with specified id
        var system = _softSysService.findSystemById(systemId);
        if(system==null){
            return Response.status(404).build(); //if query returns nothing,  return NotFound
        }

        // Prepare representation and return Ok
        var systRepr = Mappers.getMapper(SoftwareSystemMapper.class).toRepresentation(system);

        return Response.ok(systRepr).build();
    }
    
    @PUT
    @Path("/{id}")
    @Consumes(MediaType.APPLICATION_JSON)
    @Transactional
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
    
    @DELETE
    @Path("{systemId}")
    @Transactional
    public Response deleteSystem(@PathParam("systemId") int systemId){

        // Reject invalid id / bad request
        if(systemId<=0) {
        	return Response.status(400).build(); 
        }

        // Note: engineers with that system will have the assigned system set ot null internally
        var wasDeletedSuccesfully = _softSysService.tryDeleteSystemById(systemId);

        if(! wasDeletedSuccesfully) return Response.status(404).build();
        return Response.status(204).build();
    }
}
