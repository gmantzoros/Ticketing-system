package gr.aueb.Ticketing_System_AUEB.service;

import gr.aueb.Ticketing_System_AUEB.IntegrationBase;
import gr.aueb.Ticketing_System_AUEB.domain.Ticket;
import gr.aueb.Ticketing_System_AUEB.persistence.TicketRepository;
import io.quarkus.test.junit.QuarkusTest;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.util.Optional;

@QuarkusTest
public class TicketServiceImplTests extends IntegrationBase {

    //SUT
    @Inject
    private TicketServiceImpl _ticketService;
    private final TicketRepository _ticketRepo =  new TicketRepository();

    @Test
    @Transactional
    public void testUpdateTicketDescription() {
        // Retrieve an existing ticket
        Optional<Ticket> existingTicket = Optional.ofNullable(_ticketService.findTicketById(2001));
        Assertions.assertTrue(existingTicket.isPresent(), "Ticket with ID 2001 should exist in the database");

        // Update the ticket's description
        _ticketService.updateTicketDescription(existingTicket.get().getId(), "Updated Description");

        // Retrieve the updated ticket
        Optional<Ticket> updatedTicket = Optional.ofNullable(_ticketService.findTicketById(existingTicket.get().getId()));

        // Verify the ticket's description has been updated
        Assertions.assertTrue(updatedTicket.isPresent(), "Updated ticket should be retrievable");
        Assertions.assertEquals("Updated Description", updatedTicket.get().getDescription(), "Ticket description should be updated");
    }
}
