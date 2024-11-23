package gr.aueb.Ticketing_System_AUEB.persistence;

import gr.aueb.Ticketing_System_AUEB.domain.Customer;
import gr.aueb.Ticketing_System_AUEB.domain.Engineer;
import gr.aueb.Ticketing_System_AUEB.domain.SoftwareSystem;
import gr.aueb.Ticketing_System_AUEB.domain.Performance;
import jakarta.persistence.EntityExistsException;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Query;
import jakarta.persistence.TypedQuery;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;


import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.Duration;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

public class EngineerJPATest {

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
	public void canGetEngineers() {
		
		Query query = em.createQuery("SELECT u FROM User u WHERE TYPE(u) = Engineer", Engineer.class);
		List<Engineer> engineers = query.getResultList();
		assertEquals(2,engineers.size());
	}
	
	@Test
	public void canAddEngineers() {
		//Create new system for new Engineer
		SoftwareSystem newSystem = new SoftwareSystem();
		newSystem.setSystemName("Red Hat Linux");
		Engineer newEng = new Engineer("Maria", "Carey", "Maria@mail.com", "Maria", "Mariapassword1", newSystem, 9.2f, Duration.ofMinutes(37), 92);
				
		//Add to db
		EntityTransaction tx = em.getTransaction();
		tx.begin();
		em.persist(newSystem);
		em.persist(newEng);
		tx.commit();
		        
		//Confirm engineer is in db, Initializer has added 2 already
		Query query1 = em.createQuery("SELECT u FROM User u WHERE TYPE(u) = Engineer", Engineer.class);
		List<Engineer> engineers = query1.getResultList();
		assertEquals(3,engineers.size());
		
	}
	
	@Test
	public void canFindEngBySystemName() {
		
		TypedQuery<Engineer> query = em.createQuery(
				"SELECT u FROM User u WHERE TYPE(u) = Engineer and u.assignedSystem.systemName = :systemName", Engineer.class
		 );
		query.setParameter("systemName", "Ubuntu");
		Engineer engineer = query.getSingleResult();
		Assertions.assertEquals("Nikos@mail.com",engineer.getEmail());
	}

	@Test
	public void canDeleteEngineer() {
		// Begin transaction
		em.getTransaction().begin();

		// Set engineer_id to NULL for tickets assigned to the engineer
		Query updateTicketsQuery = em.createQuery(
				"UPDATE Ticket t SET t.engineer = NULL WHERE t.engineer.firstName = :firstName"
		);
		updateTicketsQuery.setParameter("firstName", "Nikos");
		updateTicketsQuery.executeUpdate();

		// Set engineer_id (user_id) to NULL for Discussion Messages written by the engineer
		Query updateDiscussionMessagesQuery = em.createQuery(
				"UPDATE DiscussionMessage dm SET dm.user = NULL WHERE dm.user.firstName = :firstName"
		);
		updateDiscussionMessagesQuery.setParameter("firstName", "Nikos");
		updateDiscussionMessagesQuery.executeUpdate();


		// Delete the engineer
		Query deleteEngineerQuery = em.createQuery(
				"DELETE FROM User u WHERE TYPE(u) = Engineer AND u.firstName = :firstName"
		);
		deleteEngineerQuery.setParameter("firstName", "Nikos");
		deleteEngineerQuery.executeUpdate();

		// Commit the transaction
		em.getTransaction().commit();

		// Confirm there is one engineer left in the database
		Query newQuery = em.createQuery("SELECT u FROM User u WHERE TYPE(u) = Engineer");
		List<Engineer> engineersInDbNew = newQuery.getResultList();

		assertEquals(1, engineersInDbNew.size());
	}


	@Test
	public void canDeleteEngineerswithLowPerformance() {
		
		//SetUp low and high perfomance engineers
		Engineer eng1 = new Engineer("LowPerf1", "Test", "low1@test.com", "user1", "pass1Strong", null, 6.5f, Duration.ofHours(2), 90);
	    Engineer eng2 = new Engineer("LowPerf2", "Test", "low2@test.com", "user2", "pass2Strong", null, 5.9f, Duration.ofHours(3), 80);
	    Engineer eng3 = new Engineer("HighPerf", "Test", "high@test.com", "user3", "pass3Strong", null, 8.0f, Duration.ofMinutes(30), 95);
	    EntityTransaction tx = em.getTransaction();
	    tx.begin();
	    em.persist(eng1);
	    em.persist(eng2);
	    em.persist(eng3);
	    tx.commit();
	    
	    //Get the engineers with low performance
	    Duration minTime = Duration.ofHours(1);
	    TypedQuery<Engineer> query = em.createQuery(
	            "SELECT u FROM User u WHERE TYPE(u) = Engineer AND u.performance.rating < 7 AND u.performance.averageTime > :minTime",
	            Engineer.class
	    );
	    query.setParameter("minTime", minTime);
	    List<Engineer> engineersToDelete = query.getResultList();
	   
	    //Delete the engineers
	    em.getTransaction().begin();
	    for (Engineer engineer : engineersToDelete) {
	        em.remove(engineer);
	    }
	    em.getTransaction().commit();
	    
	    //Verify there is now three(3) engineers left and their names (2 from Initializer and 1 from this test)
	    TypedQuery<Engineer> engineersLeftQuery = em.createQuery("SELECT u FROM User u WHERE TYPE(u) = Engineer", Engineer.class);
	    List<Engineer> remainingEngineers = engineersLeftQuery.getResultList();
	    Assertions.assertEquals(3, remainingEngineers.size());
	    Assertions.assertEquals("Nikos", remainingEngineers.get(0).getFirstName());
	    Assertions.assertEquals("Thanos", remainingEngineers.get(1).getFirstName());
	     Assertions.assertEquals("HighPerf", remainingEngineers.get(2).getFirstName());
		
	}
	
	@Test
	public void canEditEngineer() {
		//Get the engineer 
		 TypedQuery<Engineer> query = em.createQuery(
			        "SELECT u FROM User u WHERE TYPE(u) = Engineer AND  u.email = :email ", 
			        Engineer.class
			    );
		 query.setParameter("email", "Nikos@mail.com");
		 Engineer e1 = query.getSingleResult();
		 
		 //Create new software system
		 SoftwareSystem newSystem = new SoftwareSystem("macOS");
		
		 //Update the engineer
		 
		 e1.setSystem(newSystem);
		 e1.setUserName("NikosnewUsername");
		 e1.setPassword("NikosnewPassword");
		 
		 //Persist the engineer
		 EntityTransaction tx = em.getTransaction();
		 tx.begin();
		 em.persist(newSystem);
		 em.persist(e1);  
		 tx.commit();
		 
		 //Verify the change
		 Engineer updatede1 = query.getSingleResult();
		 Assertions.assertEquals("NikosnewUsername", updatede1.getUserName());
		 Assertions.assertEquals("NikosnewPassword", updatede1.getPassword());
		 Assertions.assertEquals("macOS", updatede1.getSystem().getSystemName());
		 
	}
	
	@Test
	public void canEditEngineerPerformance() {
		
		//Get the engineer 
		 TypedQuery<Engineer> query = em.createQuery(
			        "SELECT u FROM User u WHERE TYPE(u) = Engineer AND u.firstName = :firstName AND u.email = :email ", 
			        Engineer.class
			    );
		 query.setParameter("firstName", "Nikos");
		 query.setParameter("email", "Nikos@mail.com");
		 Engineer e1 = query.getSingleResult();
		 
		 //Create new performance and set it to eng
		 Performance newPerformance = new Performance(6.0f, Duration.ofMinutes(47), 80);
		 e1.setPerformance(newPerformance);
		 //Persist
		 EntityTransaction tx = em.getTransaction();
		 tx.begin();
		 em.persist(e1);  
		 tx.commit(); 
		 
		 //Verify new engineer performance
		 
		 Engineer updatede1 = query.getSingleResult();
		 Assertions.assertEquals(6.0f, updatede1.getPerformance().getRating());
		 Assertions.assertEquals(Duration.ofMinutes(47), updatede1.getPerformance().getAverageTime());
		 Assertions.assertEquals(80, updatede1.getPerformance().getSolvedTickets());
		 
		 
		 
	}
	
	@Test
	public void cannotAddSameEngineer() {
		
		//Add new System and Engineer
		SoftwareSystem newSystem = new SoftwareSystem();
		newSystem.setSystemName("Red Hat Linux");
		Engineer newEng = new Engineer("Jade", "Carey", "Maria@mail.com", "Maria", "Mariapassword1", newSystem, 9.2f, Duration.ofMinutes(37), 92);
		EntityTransaction tx = em.getTransaction();
		tx.begin();
		em.persist(newSystem);
		em.persist(newEng);
		tx.commit();
		
		// Detach the entity to force a duplicate persist
	    em.detach(newEng);

		//Try to add the same engineer again
		Assertions.assertThrows(EntityExistsException.class, () -> {
			EntityTransaction tx1 = em.getTransaction();
			tx1.begin();
			em.persist(newEng);
			tx1.commit();
        });
		
	}
	
	@Test
	public void canLoginWithValidCredentials() {
		
		String correctUserName = "Nikos1";
        String correctPass = "Nikospass";
        
        //Try the username and password combination
        Query validLoginQuery = em.createQuery(
                "select e from Engineer e "
                 + "where e.userName = :un "
                 + "and e.password = :pw");
        validLoginQuery.setParameter("un", correctUserName);
        validLoginQuery.setParameter("pw", correctPass);
        List<Engineer> engineerList = validLoginQuery.getResultList();
        Engineer validEngineer = engineerList.get(0);
        
        //Success
        Assertions.assertEquals(1,engineerList.size());
        Assertions.assertEquals("Nikos",validEngineer.getFirstName());
        Assertions.assertEquals("Smith",validEngineer.getLastName());
        Assertions.assertEquals("Nikos@mail.com",validEngineer.getEmail());
        Assertions.assertEquals("Nikos1",validEngineer.getUserName());
        Assertions.assertEquals("Nikospass",validEngineer.getPassword());
        Assertions.assertEquals("Ubuntu",validEngineer.getSystem().getSystemName());
        Assertions.assertEquals(5.4f,validEngineer.getPerformance().getRating());
        Assertions.assertEquals(Duration.ofMinutes(45),validEngineer.getPerformance().getAverageTime());
        Assertions.assertEquals(75,validEngineer.getPerformance().getSolvedTickets());
        
		
	}
	
	@Test
	public void cannotLoginWithInvalidCredentials(){
		 	String correctUserName = "Nikos1";
	        String correctPass = "Nikospass";
	        String wrongUserName = "Nikos2";
	        String wrongPass = "NikosWrongpass";
	        
	      //Engineer inserts correct username and wrong password
	        Query invalidPwLoginQuery = em.createQuery(
	                "select e from Engineer e "
	                        + "where e.userName = :un "
	                        + "and e.password = :pw");
	        invalidPwLoginQuery.setParameter("un", correctUserName);
	        invalidPwLoginQuery.setParameter("pw", wrongPass);

	        List<Engineer> engineerListEmpty = invalidPwLoginQuery.getResultList();

	        //Engineer inserts wrong username and correct password
	        Query invalidUnLoginQuery = em.createQuery(
	                "select e from Engineer e "
	                        + "where e.userName = :un "
	                        + "and e.password = :pw");
	        invalidUnLoginQuery.setParameter("un", wrongUserName);
	        invalidUnLoginQuery.setParameter("pw", correctPass);

	        List<Engineer> engineerListEmpty2 = invalidUnLoginQuery.getResultList();

	        
	        Assertions.assertEquals(0,engineerListEmpty.size());
	        Assertions.assertEquals(0,engineerListEmpty2.size());
	}
	
}
