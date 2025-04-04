package gr.aueb.ticketMicroservice.infrastructure.client;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

import java.util.List;

@ApplicationScoped
@RegisterRestClient(configKey = "user-api")
@Path("/user")
public interface UserClient {

    /**
     * Retrieves a customer by their ID from the User microservice.
     *
     * @param Id The ID of the customer.
     * @return The representation of the customer in JSON format.
     */
    @GET
    @Path("/customer/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public CustomerRepresentation getCustomerById(@PathParam("id") Integer Id);

    /**
     * Retrieves an engineer by their ID from the User microservice.
     *
     * @param Id The ID of the engineer.
     * @return The representation of the engineer in JSON format.
     */
    @GET
    @Path("/engineer/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public EngineerRepresentation getEngineerById(@PathParam("id") Integer Id);

    /**
     * Retrieves a list of available engineers that belong to the Software System
     * with ID: softSysId from the User microservice.
     *
     * @param Id The ID of the Software System.
     * @return The list of representations of the engineers in JSON format.
     */
    @GET
    @Path("/engineer/assign/{softSysId}")
    @Produces(MediaType.APPLICATION_JSON)
    public List<EngineerRepresentation> getAvailableEngineersForSystem(@PathParam("softSysId") Integer Id);
}
