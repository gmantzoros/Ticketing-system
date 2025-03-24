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

    @GET
    @Path("/status/dummy")
    public DummyRepresentation getInfo();

    @GET
    @Path("/softwareSystem/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public SoftwareSystemRepresentation getSystemById(@PathParam("id") String Id);
}
