package gr.aueb.Ticketing_System_AUEB.persistence;

import gr.aueb.Ticketing_System_AUEB.domain.Customer;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;


public class Initializer {

    private final EntityManager em;

    public Initializer() {
        em = JpaUtil.getCurrentEntityManager();
    }
    
    public void eraseData() {
        EntityTransaction tx = em.getTransaction();
        tx.begin();
        //ToDo: Add deletions of tables to clean db
        em.createNativeQuery("delete from users").executeUpdate();
        tx.commit();
    }
    
    public void prepareData() {
    	eraseData();

        //======Object Initializations======
        //Note: Customer constructor utilizes the setters
        Customer c1 = new Customer("Bob","Brown","Bob@mail.com","BobTheUser","BobSecurePw");
        Customer c2 = new Customer("George","Ross","George@mail.com","GeorgeR","BetterPw");

        //======Transaction execution======
        EntityTransaction tx = em.getTransaction();
        tx.begin();

        em.persist(c1);
        em.persist(c2);

        tx.commit();
        em.close();
    }
    
    
    
    
}