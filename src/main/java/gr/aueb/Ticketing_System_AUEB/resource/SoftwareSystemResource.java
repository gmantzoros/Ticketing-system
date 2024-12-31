package gr.aueb.Ticketing_System_AUEB.resource;

import gr.aueb.Ticketing_System_AUEB.persistence.SoftwareSystemRepository;
import gr.aueb.Ticketing_System_AUEB.representation.SoftwareSystemMapper;
import gr.aueb.Ticketing_System_AUEB.representation.SoftwareSystemRepresentation;
import gr.aueb.Ticketing_System_AUEB.domain.SoftwareSystem;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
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
}
