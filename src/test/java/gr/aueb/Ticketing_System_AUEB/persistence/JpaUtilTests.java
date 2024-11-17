package gr.aueb.Ticketing_System_AUEB.persistence;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.EntityTransaction;
import org.junit.jupiter.api.Test;

public class JpaUtilTests
{
    @Test
    public void canOpenTransaction()
    {
        //Get Entity manager
        EntityManagerFactory emf = JpaUtil.getEntityManagerFactory();
        EntityManager em = emf.createEntityManager();

        //Have an empty transaction
        EntityTransaction tx = em.getTransaction();
        tx.begin();
        tx.commit();
        em.close();
    }
}
