package gr.aueb.Ticketing_System_AUEB.persistence;

import gr.aueb.Ticketing_System_AUEB.domain.Customer;
import gr.aueb.Ticketing_System_AUEB.domain.SoftwareSystem;
import gr.aueb.Ticketing_System_AUEB.domain.Ticket;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import java.time.LocalDateTime;


public class Initializer {

    private final EntityManager em;

    public Initializer() {
        em = JpaUtil.getCurrentEntityManager();
    }
    
    public void eraseData() {
        EntityTransaction tx = em.getTransaction();
        tx.begin();
        //ToDo: Add deletions of tables to clean db
        em.createNativeQuery("delete from tickets").executeUpdate(); //delete tickets table
        em.createNativeQuery("delete from users").executeUpdate(); //delete users table
        em.createNativeQuery("delete from softwaresystems").executeUpdate(); //delete software systems table
        tx.commit();
    }
    
    public void prepareData() {
    	eraseData();

        //======Object Initializations======
        //Customer Creation
        //Note: Customer constructor utilizes the setters
        Customer c1 = new Customer("Bob","Brown","Bob@mail.com","BobTheUser","BobSecurePw");
        Customer c2 = new Customer("George","Ross","George@mail.com","GeorgeR","BetterPw");

        //Software System Creation
        SoftwareSystem system1 = new SoftwareSystem("Ubuntu");
        SoftwareSystem system2 = new SoftwareSystem("Windows 7");

        //Ticket Creation
        //Constructor is (createdTime, closedTime, description, isOpen, reviewScore)
        Ticket ticket1 = new Ticket(LocalDateTime.now(), null, "System crash on startup", true, null); //Open Ticket
        ticket1.setCustomer(c1); //This is Customer1's Ticket
        ticket1.setSoftwareSystem(system1); //This ticket is associated to System1

        Ticket ticket2 = new Ticket(LocalDateTime.now().minusDays(5), LocalDateTime.now(), "Login issues after update", false, 8); //Closed Ticket
        ticket2.setCustomer(c2); //This is Customer2's Ticket
        ticket1.setSoftwareSystem(system2); //This ticket is associated to System2

        //======Transaction execution======
        EntityTransaction tx = em.getTransaction();
        tx.begin();

        //Persist Customers
        em.persist(c1);
        em.persist(c2);
        //Persist Software Systems
        em.persist(system1);
        em.persist(system2);
        //Persist Tickets
        em.persist(ticket1);
        em.persist(ticket2);

        tx.commit();
        em.close();
    }
    
    
    
    
}