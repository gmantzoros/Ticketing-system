package gr.aueb.Ticketing_System_AUEB.persistence;

import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.Persistence;

public class JpaUtil
{
    //The unique entity manager factory of the application
    private static EntityManagerFactory emf;

    /**
     * Private constructor to lock direct initialization
     */
    private JpaUtil(){};

    /**
     * Returns the existing (and unique) entity manager factory.
     * If there is not an existing one, it is created based on the persistence unit defined on persistence.xml
     * @return The entity manager factory
     */
    public static EntityManagerFactory getEntityManagerFactory() {
        if (emf == null) {
            emf = Persistence.createEntityManagerFactory("ticketing-unit");
        }
        return emf;
    }
}
