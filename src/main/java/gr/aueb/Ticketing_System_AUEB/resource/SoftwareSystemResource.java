package gr.aueb.Ticketing_System_AUEB.resource;

import gr.aueb.Ticketing_System_AUEB.persistence.SoftwareSystemRepository;
import gr.aueb.Ticketing_System_AUEB.representation.SoftwareSystemMapper;
import gr.aueb.Ticketing_System_AUEB.representation.SoftwareSystemRepresentation;
import gr.aueb.Ticketing_System_AUEB.representation.TicketRepresentation;

import java.util.List;

import org.mapstruct.factory.Mappers;

import gr.aueb.Ticketing_System_AUEB.domain.SoftwareSystem;
import gr.aueb.Ticketing_System_AUEB.domain.Ticket;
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

	//dependencies
    @Inject
    SoftwareSystemRepository _softwareSysRepo;

    @Inject
    SoftwareSystemMapper _softwareSysMapper;
    
    @POST
    @Consumes(MediaType.APPLICATION_JSON)
    @Transactional
    public Response createSoftwareSystem(SoftwareSystemRepresentation softwareSystemRepresentation) {
    	if (softwareSystemRepresentation.systemName == null) {
            return Response.status(Response.Status.BAD_REQUEST).entity("System name is null").build();
        }
    	SoftwareSystem softwareSystem = _softwareSysMapper.toSoftSystem(softwareSystemRepresentation);
    	
    	if (_softwareSysRepo.find("systemName",softwareSystem.getSystemName()).firstResult() != null) {
            return Response.status(Response.Status.BAD_REQUEST).entity("System name already exists").build();
        }
    	
        
        _softwareSysRepo.persist(softwareSystem);
        return Response.status(Response.Status.CREATED).entity(softwareSystemRepresentation).build();
    }
    
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getAllSoftwareSystems() {
        List<SoftwareSystem> softwareSystems = _softwareSysRepo.getSystems();
        List<SoftwareSystemRepresentation> representations = Mappers.getMapper(SoftwareSystemMapper.class).toSoftSystemRepresentationList(softwareSystems);
        return Response.ok(representations).build();
    }
    
    @GET
    @Path("/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    @Transactional
    public Response getSystemById(@PathParam("id") String Id){
    	
    	Integer systemId;
        try {
            systemId = Integer.parseInt(Id);
        } catch (NumberFormatException e) {
            return Response.status(Response.Status.BAD_REQUEST).entity("Invalid System ID").build();
        }

        var system = _softwareSysRepo.findById(systemId);

        if(system==null){
            return Response.status(404).build(); //if query returns nothing,  return NotFound
        }

        //prepare representation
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
        
        SoftwareSystem system = _softwareSysRepo.findById(id);
        if (system == null) {
            return Response.status(404).entity("System with id " + id + " does not exist.").build();
        }
        
        SoftwareSystem existingSystem = _softwareSysRepo.find("systemName", systRepr.systemName).firstResult();
        if (existingSystem != null && !existingSystem.getId().equals(id)) {
            return Response.status(Response.Status.BAD_REQUEST).entity("System name already exists").build();
        }
        
        _softwareSysRepo.updateSystemName(id, systRepr.systemName);
        return Response.status(204).build();
    }
    
    @DELETE
    @Path("{systemId}")
    @Transactional
    public Response deleteSystem(@PathParam("systemId") int systemId){

        //Reject invalid id / bad request
        if(systemId<=0) {
        	return Response.status(400).build(); 
        }

        // Try to get Engineer with engId
        var system = _softwareSysRepo.findById(systemId);
        if(system==null){
            return Response.status(404).build(); //if query returns nothing,  return NotFound
        }

        _softwareSysRepo.deleteSystemById(systemId);

        return Response.status(204).build();
    }

    
    
    
}
