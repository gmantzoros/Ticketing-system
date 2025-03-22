package gr.aueb.userMicroservice.infrastructure.client;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

@ApplicationScoped
@RegisterRestClient(configKey = "software-system-api")
public interface DummySoftSysClient {

    @GET
    @Path("/status/dummy")
    public DummyRepresentation getInfo();
}
