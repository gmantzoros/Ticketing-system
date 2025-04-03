package gr.aueb.ticketMicroservice.infrastructure.rest.resource;

import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;

@Path("/status")
@RequestScoped
public class StatusResource
{
    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getStatus(){
        return Response.ok().entity("Ticket microservice is up and running" ).build();
    }

}
