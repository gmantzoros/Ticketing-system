package gr.aueb.ticketMicroservice.infrastructure.rest.resource;

import gr.aueb.ticketMicroservice.infrastructure.client.DummyClient;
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
    DummyClient dummyClient;

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getStatus(){

        //Call port 8081
        var dummyRepr = dummyClient.getInfo();
        var mystring = "\nhello from" + dummyRepr.getWord() + "which sent number: " + dummyRepr.getNumber();

        return Response.ok().entity("Ticket microservice is up and running" + mystring).build();
    }

}
