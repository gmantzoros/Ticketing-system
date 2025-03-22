package gr.aueb.softwareSystemMicroservice.infrastructure.rest.resource;

import gr.aueb.softwareSystemMicroservice.infrastructure.client.DummyRepresentation;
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
        return Response.ok().entity("Software system microservice is up and running! ").build();
    }

    @GET
    @Path("/dummy")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getDummy(){

        var dummy = new DummyRepresentation(23,"soft system" );
        return Response.ok().entity(dummy).build();
    }


}
