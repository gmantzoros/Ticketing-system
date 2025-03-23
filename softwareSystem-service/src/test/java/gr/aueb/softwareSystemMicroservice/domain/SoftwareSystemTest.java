package gr.aueb.softwareSystemMicroservice.domain;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class SoftwareSystemTest {

	 private SoftwareSystem system1;
	
	 @BeforeEach
	 public void createSoftwareSystem(){
		 system1 = new SoftwareSystem("Ubuntu");
	 }

	@Test
	public void canGetDefaultSoftwareSystemId() {

		 var system = new SoftwareSystem();

		 Assertions.assertNotNull(system);
		 assertNull(system.getSystemName());
		 assertNull(system.getId());
	}

	@Test
	public void canGetSoftwareSystemId() {

		var id = system1.getId();
		Assertions.assertNull(id);
	}

	@Test
	public void canSetSoftwareSystemId() {

		system1.setId(10);

		var id = system1.getId();
		Assertions.assertNotNull(id);
		assertEquals(10,id);
	}
	 
	 @Test
	 public void canGetSoftwareSystemName() {
		 
		 String name = system1.getSystemName();
		 Assertions.assertEquals("Ubuntu",name);
	 }
	 
	 @Test
	 public void canSetSoftwareSystemName(){
		 
		 system1.setSystemName("Windows Vista");
		 Assertions.assertEquals("Windows Vista",system1.getSystemName());
		 
	 }
	 
	 @Test
	 public void cannotSetNullSoftwareSystemName(){
		 String nullName = null;
		 assertThrows(IllegalArgumentException.class, () -> {
	            system1.setSystemName(nullName);
	        });
		 
	 }

}
