package gr.aueb.userMicroservice.infrastructure.health;

import gr.aueb.userMicroservice.service.UserServiceImpl;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.health.HealthCheck;
import org.eclipse.microprofile.health.HealthCheckResponse;
import org.eclipse.microprofile.health.Readiness;

@ApplicationScoped
@Readiness
public class ReadinessCheck implements HealthCheck {

    @Inject
    private UserServiceImpl _userService;

    @Override
    public HealthCheckResponse call() {
        if(isReady()){
            return HealthCheckResponse.up("User microservice is ready");
        }
        return HealthCheckResponse.down("User microservice is not ready");
    }

    /**
     Checks the database to ensure the application is ready
     */
    private boolean isReady() {
        try{
            var customers = _userService.getCustomers();
            if(customers == null) return false;

            var engineers = _userService.getEngineers();
            if(engineers == null) return false;
            return true;
        }
        catch (Exception e) {return false;}
    }
}
