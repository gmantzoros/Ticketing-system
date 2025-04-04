package gr.aueb.ticketMicroservice.infrastructure.client;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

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
    @Produces(MediaType.APPLICATION_JSON) //todo: valto integer anti gia string
    public CustomerRepresentation getCustomerById(@PathParam("id") String Id);

    /**
     * Retrieves an engineer by their ID from the User microservice.
     *
     * @param Id The ID of the engineer.
     * @return The representation of the engineer in JSON format.
     */
    @GET
    @Path("/engineer/{id}")
    @Produces(MediaType.APPLICATION_JSON)
    public EngineerRepresentation getEngineerById(@PathParam("id") String Id);
}
