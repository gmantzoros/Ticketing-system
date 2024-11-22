package gr.aueb.Ticketing_System_AUEB.persistence;

import gr.aueb.Ticketing_System_AUEB.domain.Customer;
import gr.aueb.Ticketing_System_AUEB.domain.SoftwareSystem;
import gr.aueb.Ticketing_System_AUEB.domain.Ticket;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import java.time.LocalDateTime;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

public class TicketJPATest {

    EntityManager em;

    @BeforeEach
    public void setup()
    {
        //Initializer seeds the dB
        Initializer initializer = new Initializer();
        initializer.prepareData();

        //set the entity manager to be available in the tests below
        em = JpaUtil.getCurrentEntityManager();
    }

    //Close entity manager after every test
    @AfterEach
    public void cleanup() {
        em.close();
    }

    @Test
    public void canReadTicket(){

        List<Ticket> tickets = em.createQuery("SELECT t FROM Ticket t", Ticket.class).getResultList(); //Select list of tickets

        Assertions.assertFalse(tickets.isEmpty(), "Should find at least one ticket");
        Ticket ticket = tickets.get(0); //Get the first ticket on the list
        Assertions.assertNotNull(ticket.getId(), "Ticket should have an ID");
        Assertions.assertNotNull(ticket.getCustomer(), "Ticket should have a customer");
        Assertions.assertNotNull(ticket.getSoftwareSystem(), "Ticket should have a software system");
    }

    @Test
    public void canCreateTicket(){
        //For Ticket creation we need customer and software system examples
        Customer customer = new Customer("Charles","White","Cwhite@mail.com","Charles123","CharlesSecurePw");
        SoftwareSystem system = new SoftwareSystem("Windows 11");

        //Creating Ticket
        Ticket ticket = new Ticket(LocalDateTime.now(), null, "System randomly stops", true, null); //Open Ticket
        ticket.setCustomer(customer); //Assign ticket's customer
        ticket.setSoftwareSystem(system); //Assign ticket's system

        //Add customer,system,ticket to db
        EntityTransaction tx = em.getTransaction();
        tx.begin();
        em.persist(customer);
        em.persist(system);
        em.persist(ticket);
        tx.commit();

        //Verify ticket was correctly saved to db
        Ticket ticket_db = em.createQuery("SELECT t FROM Ticket t WHERE t.description = :desc", Ticket.class)
                .setParameter("desc", "System randomly stops")
                .getSingleResult();
        Assertions.assertEquals("System randomly stops", ticket_db.getDescription()); //Check it's the correct ticket
    }

    @Test
    void canFindSpecificTicket() {
        // Select a certain ticket by description
        Ticket ticket = em.createQuery("SELECT t FROM Ticket t WHERE t.description = :desc", Ticket.class)
                .setParameter("desc", "System crash on startup")
                .getSingleResult();

        // Test it exists
        Assertions.assertNotNull(ticket);
        Assertions.assertTrue(ticket.getOpen());
        Assertions.assertNull(ticket.getClosedTime());
        Assertions.assertEquals("System crash on startup", ticket.getDescription());
    }

    @Test
    void canUpdateTicket() { //can also close Ticket (same functionality)
        // Select a certain ticket by description
        Ticket ticket = em.createQuery("SELECT t FROM Ticket t WHERE t.description = :desc", Ticket.class)
                .setParameter("desc", "System crash on startup")
                .getSingleResult();

        // Close the ticket
        em.getTransaction().begin();
        ticket.setDescription("Updated: System crash on startup - resolved");
        //It's important to set closed time first before putting isOpen to false due to validation logic inside setIsOpen()
        ticket.setClosedTime(LocalDateTime.now());
        ticket.setOpen(false);
        ticket.setReviewScore(9);
        em.getTransaction().commit();

        // Clear persistence context to ensure cache isn't used and entity manager gets fresh data
        em.clear();

        // Test that the changes went through
        Ticket updatedTicket = em.find(Ticket.class, ticket.getId());
        Assertions.assertEquals("Updated: System crash on startup - resolved", updatedTicket.getDescription());
        Assertions.assertFalse(updatedTicket.getOpen());
        Assertions.assertNotNull(updatedTicket.getClosedTime());
        Assertions.assertEquals(Integer.valueOf(9), updatedTicket.getReviewScore());
    }

    @Test
    void canDeleteTicket() {
        // Select a certain ticket by description
        Ticket ticket = em.createQuery("SELECT t FROM Ticket t WHERE t.description = :desc", Ticket.class)
                .setParameter("desc", "Login issues after update")
                .getSingleResult();
        Integer ticketId = ticket.getId();

        // Delete the ticket
        em.getTransaction().begin();
        Ticket ticketToDelete = em.find(Ticket.class, ticketId);
        em.remove(ticketToDelete);
        em.getTransaction().commit();

        // Test that the ticket is actually deleted
        Assertions.assertNull(em.find(Ticket.class, ticketId), "Ticket should be deleted");
    }

    @Test
    void canFindClosedTickets() {
        // Find closed tickets and put them in a list
        List<Ticket> closedTickets = em.createQuery(
                        "SELECT t FROM Ticket t WHERE t.isOpen = false", Ticket.class)
                .getResultList();

        // Test if they are all closed and that they have a closedTime
        Assertions.assertFalse(closedTickets.isEmpty(), "Should find at least one closed ticket");
        closedTickets.forEach(ticket -> {
            Assertions.assertFalse(ticket.getOpen());
            Assertions.assertNotNull(ticket.getClosedTime());
        });
    }

    @Test
    void canFindOpenTickets() {
        // Find open tickets and put them in a list
        List<Ticket> openTickets = em.createQuery(
                        "SELECT t FROM Ticket t WHERE t.isOpen = true", Ticket.class)
                .getResultList();

        // Test if they are all open and that they don't have a closedTime
        Assertions.assertFalse(openTickets.isEmpty(), "Should find at least one open ticket");
        openTickets.forEach(ticket -> {
            Assertions.assertTrue(ticket.getOpen());
            Assertions.assertNull(ticket.getClosedTime());
        });
    }
}
