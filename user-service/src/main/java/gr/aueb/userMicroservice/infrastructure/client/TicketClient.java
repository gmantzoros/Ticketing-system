package gr.aueb.userMicroservice.infrastructure.client;

import gr.aueb.userMicroservice.infrastructure.rest.representation.PerformanceRepresentation;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.*;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

@ApplicationScoped
@RegisterRestClient(configKey = "ticket-api")
public interface TicketClient {

    @GET
    @Path("ticket/engineer/{engineerId}/performance")
    @Produces(MediaType.APPLICATION_JSON)
    public PerformanceRepresentation getPerformanceByEngineerId(@PathParam("engineerId") Integer engineerId);

    @DELETE
    @Path("ticket/openTickets/{custId}")
    public Response deleteOpenTicketsOfCustomer(@PathParam("custId") Integer custId);

    @PUT
    @Path("ticket/unassignOpenTickets/{engId}")
    public Response unassignOpenTicketsOfEngineer(@PathParam("engId") Integer engId);
}
