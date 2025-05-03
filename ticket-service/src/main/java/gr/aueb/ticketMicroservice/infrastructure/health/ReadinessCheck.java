package gr.aueb.ticketMicroservice.infrastructure.health;

import gr.aueb.ticketMicroservice.service.TicketServiceImpl;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Inject;
import org.eclipse.microprofile.health.HealthCheck;
import org.eclipse.microprofile.health.HealthCheckResponse;
import org.eclipse.microprofile.health.Readiness;

@ApplicationScoped
@Readiness
public class ReadinessCheck implements HealthCheck {

    @Inject
    private TicketServiceImpl _ticketService;

    @Override
    public HealthCheckResponse call() {
        if (isReady()) {
            return HealthCheckResponse.up("Ticket microservice is ready");
        }
        return HealthCheckResponse.down("Ticket microservice is not ready");
    }

    /**
     * Checks if the application is ready by verifying dependencies
     */
    private boolean isReady() {
        try {
            // check if the db is functional
            var tickets = _ticketService.getTickets();
            return tickets != null && !tickets.isEmpty();
        } catch (Exception e) {
            return false;
        }
    }
}
