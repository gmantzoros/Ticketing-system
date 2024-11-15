package gr.aueb.Ticketing_System_AUEB.domain;

import static org.junit.jupiter.api.Assertions.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

public class EngineerTest {
	
	private SoftwareSystem system1;
	private Engineer engineer;
	
	
	@BeforeEach
    void setUp() {
		system1 = new SoftwareSystem("Ubuntu");
        engineer = new Engineer("giannis", "papadopoulos", "giannis@example.com", "john", "12345", system1);
    }
	
	@Test
    void makeNamedEngineer() {
        
        assertEquals("giannis", engineer.getFirstName());
        assertEquals("papadopoulos", engineer.getLastName());
        assertEquals("giannis@example.com", engineer.getEmail());
        assertEquals("john", engineer.getUserName());
        assertEquals("12345", engineer.getPassword());
        assertEquals("Ubuntu", engineer.getSystem().getSystemName());
    }
	
	@Test
	void makeDefaultEngineer() {
		
		Engineer defaultEngineer = new Engineer();
		assertEquals("Default", defaultEngineer.getFirstName());
        assertEquals("Default", defaultEngineer.getLastName());
        assertEquals("default@example.com", defaultEngineer.getEmail());
        assertEquals("default", defaultEngineer.getUserName());
        assertEquals("defaultPassword", defaultEngineer.getPassword());
        assertEquals(null, defaultEngineer.getSystem());
	}
	
	@Test
	void editEngineerInfo() {
		
			//Create new system to update assigned  system for engineer
			SoftwareSystem system2 = new SoftwareSystem();
			system2.setSystemName("Windows Vista");
			
			engineer.setFirstName("newFirstName");
	        engineer.setLastName("newLastName");
	        engineer.setEmail("New@mail.com");
	        engineer.setUserName("NewEngineer");
	        engineer.setPassword("NewPassword");
	        engineer.setSystem(system2);

	       
	        String firstName = engineer.getFirstName();
	        String lastName  = engineer.getLastName();
	        String email     = engineer.getEmail();
	        String userName  = engineer.getUserName();
	        String password  = engineer.getPassword();
	        SoftwareSystem system = engineer.getSystem();

	        
	        assertEquals("newFirstName",firstName);
	        assertEquals("newLastName",lastName);
	        assertEquals("New@mail.com",email);
	        assertEquals("NewEngineer",userName);
	        assertEquals("NewPassword",password);
	        assertEquals("Windows Vista", system.getSystemName());
	    }
	
	
	@ParameterizedTest
    @ValueSource(strings = { "","I","3g","bob.mail.com","bob@mail1.com","user@.com"
            ,"@mail.com","bob@mail..com","bob@domain.#com", "bob brown@domain.com"
            ,"bo$b@mail.com","bob@mai#l.#com", "bob@mai_l.com", "234", "12131@3232-com", "bob @ mail.com"
    })
    public void cannotAcceptInvalidEmailFormats(String mail){
        
        Engineer e1 = new Engineer();

        assertThrows(IllegalArgumentException.class, () -> {
            e1.setEmail(mail);
        });
    }
		
	}
	
	
	
	
	
