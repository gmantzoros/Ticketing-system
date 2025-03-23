package gr.aueb.softwareSystemMicroservice.infrastructure.client;

import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.PUT;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.PathParam;

import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.rest.client.inject.RegisterRestClient;

@ApplicationScoped
@RegisterRestClient(configKey = "user-api")
public interface UserClient {

    @PUT
    @Path("user/engineer/unassignSystem/{softSysId}")
    public void unassignEngineerSoftwareSystem(@PathParam("softSysId") int softSysId);
}
