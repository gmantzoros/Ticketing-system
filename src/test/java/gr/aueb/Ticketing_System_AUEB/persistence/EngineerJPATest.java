package gr.aueb.Ticketing_System_AUEB.persistence;

import gr.aueb.Ticketing_System_AUEB.domain.Engineer;
import gr.aueb.Ticketing_System_AUEB.domain.SoftwareSystem;
import gr.aueb.Ticketing_System_AUEB.domain.Performance;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Query;
import jakarta.persistence.TypedQuery;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Assertions;

import static org.junit.jupiter.api.Assertions.assertEquals;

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
	
	
	
}
