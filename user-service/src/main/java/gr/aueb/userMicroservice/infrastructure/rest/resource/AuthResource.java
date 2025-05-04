package gr.aueb.userMicroservice.infrastructure.rest.resource;

import gr.aueb.userMicroservice.infrastructure.rest.representation.CustomerRepresentation;
import gr.aueb.userMicroservice.service.UserServiceImpl;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import org.eclipse.microprofile.metrics.annotation.Counted;
import org.eclipse.microprofile.openapi.annotations.Operation;
import org.eclipse.microprofile.openapi.annotations.responses.APIResponse;

@Path("/user")
@RequestScoped
public class AuthResource {

    // Dependencies
    @Inject
    private UserServiceImpl _userService;

    /**
     * Logs in a user based on the provided login credentials.
     * Accepts a login request in the form of a CustomerRepresentation (which works for both customers and engineers).
     * Validates the login request and checks if the user exists with the given username and password.
     * Returns appropriate responses based on the validation:
     * - 400 if the login request or credentials are invalid,
     * - 404 if no user is found with the provided credentials,
     * - 200 if the user exists and is successfully logged in.
     *
     * @param loginRepr The representation of the login request, containing the username and password.
     * @return A Response indicating the result of the login attempt:
     *         - 400 if the login request or credentials are invalid,
     *         - 404 if the user does not exist with the provided credentials,
     *         - 200 if the login is successful.
     */
    @POST
    @Path("/login")
    @Consumes(MediaType.APPLICATION_JSON)
    @Produces(MediaType.APPLICATION_JSON)
    @Transactional
    @Operation(
            summary = "User login",
            description = "This operation allows a user to log in by providing login credentials.",
            operationId = "loginUser"
    )
    @APIResponse(
            responseCode = "200",
            description = "Login successful"
    )
    @APIResponse(
            responseCode = "400",
            description = "Invalid login format"
    )
    @APIResponse(
            responseCode = "404",
            description = "Username and password combination does not exist"
    )
    @Counted(name="loginUser", description="Increments when a login occurs" )
    public Response loginUser(CustomerRepresentation loginRepr) { //Using CustomerRepresentation but works with engineer too

        if(loginRepr ==null){
            return Response.status(400).entity("Login representation is null").build();
        }

        if (loginRepr.userName == null || loginRepr.password == null) {
            return Response.status(400).entity("Invalid login request.").build();
        }

        var username = loginRepr.userName;
        var password =loginRepr.password;
        var user = _userService.findByUsernameAndPassword(username, password);
        if (user == null) {
            return Response.status(404).entity("User with those credentials does not exist.").build();
        }

        return Response.status(200).entity("User exists and is logged in.").build();
    }
}
