package gr.aueb.Ticketing_System_AUEB.persistence;



import gr.aueb.Ticketing_System_AUEB.domain.SoftwareSystem;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Query;
import jakarta.persistence.TypedQuery;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.util.List;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

public class SoftwareSystemJPATest {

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
	public void canGetSoftwareSystem() {
		
		//Initializer has added 2 software systems
		Query query =  em.createQuery("select s from SoftwareSystem s");
        List<SoftwareSystem> systemsInDb = query.getResultList();
        
        assertEquals(2,systemsInDb.size());
		
		
	}
	
	@Test
	public void canAddSoftwareSystem() {
		
		//Create new System
		SoftwareSystem newSystem = new SoftwareSystem();
		newSystem.setSystemName("Red Hat Linux");
		
		//Add to db
		EntityTransaction tx = em.getTransaction();
        tx.begin();
        em.persist(newSystem);
        tx.commit();
        
        //Confirm software system is in db 
        TypedQuery<SoftwareSystem> query = em.createQuery(
        	    "SELECT s FROM SoftwareSystem s WHERE s.systemName = :systemName", SoftwareSystem.class
        	);
        query.setParameter("systemName", "Red Hat Linux");
        SoftwareSystem softwareSystem = query.getSingleResult();
        Assertions.assertEquals("Red Hat Linux",softwareSystem.getSystemName());
	}
	
	@Test
	public void canDeleteSoftwareSystem() {
		
		//Initializer has added 2 systems in db
		Query query =  em.createQuery("select s from SoftwareSystem s");
        List<SoftwareSystem> systemsInDb = query.getResultList();
        
        assertEquals(2,systemsInDb.size());
        
        //Delete one of two
       
        em.getTransaction().begin();
        //nullify engineers with that software system name
        //first get the system
        TypedQuery<SoftwareSystem> getquery = em.createQuery(
        	    "SELECT s FROM SoftwareSystem s WHERE s.systemName = :systemName",
        	    SoftwareSystem.class
        	);
        getquery.setParameter("systemName", "Ubuntu"); 
        SoftwareSystem system = getquery.getSingleResult();

        // Nullify the foreign key in the tickets referencing the SoftwareSystem
        Query updateTicketsQuery = em.createQuery(
                "UPDATE Ticket t SET t.softwareSystem = null WHERE t.softwareSystem = :system"
        );
        updateTicketsQuery.setParameter("system", system);
        updateTicketsQuery.executeUpdate();

        //Update engineers
        Query query2 = em.createQuery("UPDATE Engineer e SET e.assignedSystem = null WHERE e.assignedSystem = :system");
        query2.setParameter("system", system);
        query2.executeUpdate();
        // Create the delete query
        Query deleteQuery = em.createQuery(
            "DELETE FROM SoftwareSystem s WHERE s.systemName = :systemName"
        );
        deleteQuery.setParameter("systemName", "Ubuntu"); 
        deleteQuery.executeUpdate();
        em.getTransaction().commit();
        
        //Confirm there is now one left
        Query newQuery =  em.createQuery("select s from SoftwareSystem s");
        List<SoftwareSystem> systemsInDbnew = newQuery.getResultList();
        
        assertEquals(1,systemsInDbnew.size());
        
		
	}
}
