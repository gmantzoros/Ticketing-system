package gr.aueb.ticketMicroservice.infrastructure.client;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

@ApplicationScoped
@RegisterRestClient(configKey = "software-system-api")
public interface SoftwareSystemClient {

    /**
     * Retrieves a software system by its ID.
     *
     * @param Id The ID of the software system.
     * @return The representation of the software system in JSON format.
     */
    @GET
    @Path("/softwareSystem/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public SoftwareSystemRepresentation getSystemById(@PathParam("id") Integer Id);

}
