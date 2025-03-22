package gr.aueb.userMicroservice.infrastructure.rest.resource;

import gr.aueb.userMicroservice.infrastructure.client.SoftwareSystemClient;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.WebApplicationException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.rest.client.inject.RestClient;

@Path("/status")
@RequestScoped
public class StatusResource
{
    @Inject
    @RestClient
    private SoftwareSystemClient _softwareSystemClient;

    @GET
    @Produces(MediaType.APPLICATION_JSON)
    public Response getStatus(){
        return Response.ok().entity("User microservice is up and running! ").build();
    }

    @GET
    @Path("/testConnections")
    @Produces(MediaType.APPLICATION_JSON)
    public Response getExternals(){

        // try to hit port 8081
        try{
            var softsysRepr = _softwareSystemClient.getSystemById("10001");
            var str = "From soft system microservice we found system:  " + softsysRepr.systemName;

            return Response.ok().entity(str).build();
        }
        catch (WebApplicationException e) {

            //get the returned status
            int status = e.getResponse().getStatus();

            //explain what happened
            if ( status == 404) {
                return Response.status(404).entity("Software system not found").build();
            } else {
                return Response.status(e.getResponse().getStatus()).entity("Error occurred: " + e.getMessage()).build();
            }
        }
    }


}
