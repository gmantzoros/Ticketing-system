package gr.aueb.userMicroservice.infrastructure.rest.resource;

import gr.aueb.userMicroservice.infrastructure.client.DummySoftSysClient;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.rest.client.inject.RestClient;

@Path("/status")
@RequestScoped
public class StatusResource
{
    @Inject
    @RestClient
    private DummySoftSysClient _dummySoftSysclient;

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getStatus(){
        return Response.ok().entity("User microservice is up and running! ").build();
    }

    @GET
    @Path("/testConnections")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getExternals(){

        //hit port 8081
        var dummyRepr = _dummySoftSysclient.getInfo();
        var string = "From "+dummyRepr.getWord() + " microservice we found number: " + dummyRepr.getNumber();

        return Response.ok().entity(string).build();
    }


}
