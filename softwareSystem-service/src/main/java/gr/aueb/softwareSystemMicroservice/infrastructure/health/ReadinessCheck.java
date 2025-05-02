package gr.aueb.softwareSystemMicroservice.infrastructure.health;

import gr.aueb.softwareSystemMicroservice.services.SoftwareSystemServiceImpl;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.health.HealthCheck;
import org.eclipse.microprofile.health.HealthCheckResponse;
import org.eclipse.microprofile.health.Readiness;

@ApplicationScoped
@Readiness
public class ReadinessCheck implements HealthCheck {

    // Dependencies
    @Inject
    private SoftwareSystemServiceImpl _softSysService;

    @Override
    public HealthCheckResponse call() {
        if(isReady()){
            return HealthCheckResponse.up("Software system microservice is ready");
        }
        return HealthCheckResponse.down("Software system microservice is not ready");
    }

    /**
    Checks the database to ensure the application is ready
     */
    private boolean isReady() {
        try{
            var systems = _softSysService.getSystems();
            if(systems != null) return true;
            return false;
        }
        catch (Exception e) {return false;}
    }
}
