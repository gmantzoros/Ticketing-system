package gr.aueb.userMicroservice.infrastructure.client;

import gr.aueb.userMicroservice.infrastructure.rest.representation.PerformanceRepresentation;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

@ApplicationScoped
@RegisterRestClient(configKey = "ticket-api")
public interface TicketClient {

    @GET
    @Path("ticket/engineer/{engineerId}/performance")
    @Produces(MediaType.APPLICATION_JSON)
    public PerformanceRepresentation getPerformanceByEngineerId(@PathParam("engineerId") Integer engineerId);
}
