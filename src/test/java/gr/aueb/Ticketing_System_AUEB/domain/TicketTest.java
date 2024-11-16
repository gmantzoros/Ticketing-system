package gr.aueb.Ticketing_System_AUEB.domain;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class TicketTest {

    private Ticket ticket;

    @BeforeEach
    void createTicket() {
        ticket = new Ticket(LocalDateTime.now(), null, "Sample ticket description", true, null);
    }

    @Test
    public void canSetAndGetFields() {
        // Test Get, Set Created Time
        LocalDateTime createdTime = LocalDateTime.now().minusDays(1);
        ticket.setCreatedTime(createdTime);
        Assertions.assertEquals(createdTime, ticket.getCreatedTime());

        // Test Get, Set Closed Time
        LocalDateTime closedTime = createdTime.plusDays(1);
        ticket.setClosedTime(closedTime);
        Assertions.assertEquals(closedTime, ticket.getClosedTime());

        // Test Get, Set Description
        ticket.setDescription("Updated Description");
        Assertions.assertEquals("Updated Description", ticket.getDescription());

        // Test Get, Set isOpen
        ticket.setOpen(false);
        Assertions.assertFalse(ticket.getOpen());

        // Test Get, Set Review Score
        ticket.setReviewScore(8);
        Assertions.assertEquals(8, ticket.getReviewScore());
    }

    @Test
    public void cannotSetInvalidReviewScore() {
        Assertions.assertThrows(IllegalArgumentException.class, () -> {
            ticket.setReviewScore(-1);
        });

        Assertions.assertThrows(IllegalArgumentException.class, () -> {
            ticket.setReviewScore(11); // Max score is 10
        });

        Assertions.assertDoesNotThrow(() -> {
            ticket.setReviewScore(5);
        });
    }

    @Test
    public void cannotSetNullDescription() {
        Assertions.assertThrows(IllegalArgumentException.class, () -> {
            ticket.setDescription(null);
        });
    }

    @Test
    public void cannotHaveNullCreatedTime() {
        Assertions.assertThrows(IllegalArgumentException.class, () -> {
            new Ticket(null, null, "Test Description", true, 5);
        });

        Assertions.assertThrows(IllegalArgumentException.class, () -> {
            ticket.setCreatedTime(null);
        });
    }

    @Test
    public void cannotSetClosedTimeBeforeCreatedTime() {
        LocalDateTime createdTime = LocalDateTime.now();
        LocalDateTime invalidClosedTime = createdTime.minusHours(1);

        ticket.setCreatedTime(createdTime); // Ensure createdTime is set first

        Assertions.assertThrows(IllegalArgumentException.class, () -> {
            ticket.setClosedTime(invalidClosedTime);
        });
    }

    @Test
    public void canAllowNullClosedTime() {
        ticket.setClosedTime(null); // Should not throw an exception
        Assertions.assertNull(ticket.getClosedTime());
    }

    @Test
    public void cannotSetIsOpenFalseWithNullClosedTime() {
        ticket.setClosedTime(null);

        Assertions.assertThrows(IllegalArgumentException.class, () -> {
            ticket.setOpen(false); // This should throw an exception
        });
    }

    @Test
    public void canSetIsOpenFalseWithValidClosedTime() {
        LocalDateTime createdTime = LocalDateTime.now();
        LocalDateTime closedTime = createdTime.plusDays(1);

        ticket.setCreatedTime(createdTime);
        ticket.setClosedTime(closedTime); // Set valid closedTime
        Assertions.assertDoesNotThrow(() -> ticket.setOpen(false)); // Should not throw
        Assertions.assertFalse(ticket.getOpen());
    }

    @Test
    public void canSetIsOpenTrueWithNullClosedTime() {
        ticket.setClosedTime(null); // Ensure closedTime is null
        Assertions.assertDoesNotThrow(() -> ticket.setOpen(true)); // Should not throw
        Assertions.assertTrue(ticket.getOpen());
    }
}
