package gr.aueb.Ticketing_System_AUEB.persistence;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Persistence;

public class JpaUtil
{
    //The unique entity manager factory of the application
    private static EntityManagerFactory emf;
    private static final ThreadLocal<EntityManager> currentEntityManager = new ThreadLocal<EntityManager>();

    /**
     * Private constructor to lock direct initialization
     */
    private JpaUtil(){};

    public static EntityManagerFactory getEntityManagerFactory() {
        if (emf == null) {
            emf = Persistence.createEntityManagerFactory("ticketing-unit");
        }
        return emf;
    }

    public static EntityManager getCurrentEntityManager() {
        EntityManager em = currentEntityManager.get();
        if (em  == null || !em.isOpen()) {
            em = getEntityManagerFactory().createEntityManager();
            currentEntityManager.set(em);
        }
        return em;
    }

    public static EntityManager createEntityManager() {

        return getEntityManagerFactory().createEntityManager();
    }

    public static void transactional(Runnable runnable){

        EntityManager em = getCurrentEntityManager();
        EntityTransaction tx = em.getTransaction();
        tx.begin();

        runnable.run();

        tx.rollback();
        em.close();
    }
}
