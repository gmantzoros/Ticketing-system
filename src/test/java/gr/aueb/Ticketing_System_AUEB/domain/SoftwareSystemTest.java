package gr.aueb.Ticketing_System_AUEB.domain;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.HashSet;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

public class SoftwareSystemTest {

	 private SoftwareSystem system1;
	 private SoftwareSystem system2;
	 private Engineer eng;
	
	 @BeforeEach
	 public void createSoftwareSystem(){
		 system1 = new SoftwareSystem("Ubuntu");
		 system2 = new SoftwareSystem("Windows 10");

		 eng = new Engineer("Nikos", "Smith", "Nikos@mail.com",
				 "Nikos1","Nikospass", system2, 5.4f,
				 Duration.ofMinutes(45), 75);
	 }
	 
	 @Test
	 public void canGetSoftwareSystem() {
		 
		 String name = system1.getSystemName();
		 Assertions.assertEquals("Ubuntu",name);
	 }
	 
	 @Test
	 public void canSetSoftwareSystem(){
		 
		 system1.setSystemName("Windows Vista");
		 Assertions.assertEquals("Windows Vista",system1.getSystemName());
		 
	 }
	 
	 @Test
	 public void cannotSetNullSoftwareSystem(){
		 String nullName = null;
		 assertThrows(IllegalArgumentException.class, () -> {
	            system1.setSystemName(nullName);
	        });
		 
	 }
	 
	 @Test
	 public void canGetID() {
		 
		// Expected id without jpa creating it is null - could change test later
		Assertions.assertEquals(null,system1.getId());
	 }

	@Test
	 public void canGetResponsibleEngineers(){
		//Act
		 var emptyEngSet = system1.getResponsibleEngineers();

		 //Assert
		 Assertions.assertEquals(0,emptyEngSet.size());
	 }


	@Test
	void canAddValidEngineer() {
		//Act
		system2.addResponsibleEngineer(eng);

		//Assert
		var respEngineers = system2.getResponsibleEngineers();
		assertEquals(1,respEngineers.size());
		assertTrue(respEngineers.contains(eng), "Engineer should be added to the list");
	}

	@Test
	void cannotAddDuplicateEngineer(){
		//Arrange
		system2.addResponsibleEngineer(eng);
		Engineer e2 = new Engineer("Nikos", "Smith", "Nikos@mail.com",
				"Nikos1","Nikospass", system2, 5.4f,
				Duration.ofMinutes(45), 75);

		//Act-Assert
		assertThrows(IllegalArgumentException.class, () -> {
			system2.addResponsibleEngineer(e2);
		});

	}

	@Test
	void canAddMultipleValidEngineers() {
		//Arrange
		Engineer e2 = new Engineer("Nikos2", "Smith", "Nikos@mail.com",
				"Nikos2","Nikospass", system2, 5.4f,
				Duration.ofMinutes(45), 75);
		Engineer e3 = new Engineer("Nikos3", "Smith", "Nikos@mail.com",
				"Nikos3","Nikospass", system2, 5.4f,
				Duration.ofMinutes(45), 75);

		//Act
		system2.addResponsibleEngineer(eng);
		system2.addResponsibleEngineer(e2);
		system2.addResponsibleEngineer(e3);

		//Assert
		var respEngineers = system2.getResponsibleEngineers();
		assertEquals(3,respEngineers.size());
		assertTrue(respEngineers.contains(eng), "Engineer should be added to the list");
		assertTrue(respEngineers.contains(e2), "Engineer should be added to the list");
		assertTrue(respEngineers.contains(e3), "Engineer should be added to the list");
	}

	@Test
	void cannotAddNullEngineer() {
		//Act - Assert
		Exception exception = assertThrows(IllegalArgumentException.class, () -> {
			system2.addResponsibleEngineer(null);
		});
		assertEquals("Engineer cannot be null", exception.getMessage());
	}

	@Test
	void canRemoveValidEngineer() {
		//Arrange
		system2.addResponsibleEngineer(eng);
		Set<Engineer> engineersBeforeRemoval = new HashSet<Engineer>(system2.getResponsibleEngineers()); //make a copy

		//Action
		system2.removeResponsibleEngineer(eng);

		//Assert
		Set<Engineer> engineersAfterRemoval = system2.getResponsibleEngineers();

		assertEquals(1,engineersBeforeRemoval.size());
		assertEquals(0,engineersAfterRemoval.size());
		assertFalse(engineersAfterRemoval.contains(eng), "Engineer should be removed from the list");
	}

	@Test
	void cannotRemoveNullEngineer() {
		//Act - Assert
		Exception exception = assertThrows(IllegalArgumentException.class, () -> {
			system2.removeResponsibleEngineer(null);
		});
		assertEquals("Engineer cannot be null", exception.getMessage());
	}
}
