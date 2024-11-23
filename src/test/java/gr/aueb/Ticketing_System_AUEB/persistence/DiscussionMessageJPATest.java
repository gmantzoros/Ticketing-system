package gr.aueb.Ticketing_System_AUEB.persistence;

import gr.aueb.Ticketing_System_AUEB.domain.DiscussionMessage;
import gr.aueb.Ticketing_System_AUEB.domain.Engineer;
import gr.aueb.Ticketing_System_AUEB.domain.Ticket;
import gr.aueb.Ticketing_System_AUEB.domain.User;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.time.LocalDateTime;

import java.util.List;

public class DiscussionMessageJPATest {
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
    public void canGetDiscussionMessagesForTicket() {
        // Find ticket1
        Ticket ticket1 = em.createQuery("SELECT t FROM Ticket t WHERE t.description = :description", Ticket.class)
                .setParameter("description", "System crash on startup")
                .getSingleResult();

        // Get all associated discussion messages
        List<DiscussionMessage> messages = em.createQuery(
                        "SELECT dm FROM DiscussionMessage dm WHERE dm.ticket.id = :ticketId", DiscussionMessage.class)
                .setParameter("ticketId", ticket1.getId())
                .getResultList();

        Assertions.assertEquals(2, messages.size());
        Assertions.assertTrue(messages.stream().anyMatch(dm -> dm.getContent().contains("System crash occurs when booting")));
        Assertions.assertTrue(messages.stream().anyMatch(dm -> dm.getContent().contains("Analyzing logs. Found memory leak.")));
    }

    @Test
    public void canCreateDiscussionMessage() {
        EntityTransaction tx = em.getTransaction();
        tx.begin();

        // Create a new discussion message
        //Get a ticket
        Ticket ticket2 = em.createQuery("SELECT t FROM Ticket t WHERE t.description = :description", Ticket.class)
                .setParameter("description", "Login issues after update")
                .getSingleResult();

        //Get a user (engineer this time)
        Engineer e2 = em.createQuery("SELECT e FROM Engineer e WHERE e.userName = :userName", Engineer.class)
                .setParameter("userName", "Thanos2")
                .getSingleResult();

        DiscussionMessage newMessage = new DiscussionMessage("Login system bug fix verified.", LocalDateTime.now());
        newMessage.setTicket(ticket2);
        newMessage.setUser(e2);

        em.persist(newMessage);
        tx.commit();

        // Verify message is persisted
        DiscussionMessage persistedMessage = em.createQuery(
                        "SELECT dm FROM DiscussionMessage dm WHERE dm.content = :content", DiscussionMessage.class)
                .setParameter("content", "Login system bug fix verified.")
                .getSingleResult();

        Assertions.assertNotNull(persistedMessage); //Check that the message is persisted
        Assertions.assertEquals(ticket2.getId(), persistedMessage.getTicket().getId()); //Check that message has the correct ticket id
        Assertions.assertEquals(e2.getId(), persistedMessage.getUser().getId()); //Check that message has the correct user id
    }

    @Test
    public void canDeleteDiscussionMessage() {
        // Fetch the first DiscussionMessage
        DiscussionMessage message = em.createQuery("SELECT dm FROM DiscussionMessage dm", DiscussionMessage.class)
                .getResultList().get(0);

        // Ensure the message exists before deletion
        Assertions.assertNotNull(message);

        EntityTransaction tx = em.getTransaction();
        // Delete the message
        tx.begin();
        em.remove(message);
        tx.commit();

        // Verify that the message was deleted
        DiscussionMessage deletedMessage = em.find(DiscussionMessage.class, message.getId());
        Assertions.assertNull(deletedMessage, "The DiscussionMessage should be deleted.");

        // Verify that other entities (Ticket and User) are still intact
        Ticket ticket = em.find(Ticket.class, message.getTicket().getId());
        User user = em.find(User.class, message.getUser().getId());

        Assertions.assertNotNull(ticket, "The associated Ticket should still exist.");
        Assertions.assertNotNull(user, "The associated User should still exist.");
    }



}
