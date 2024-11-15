package gr.aueb.Ticketing_System_AUEB.domain;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class SoftwareSystemTest {

	 private SoftwareSystem system1;
	
	 @BeforeEach
	 public void createSoftwareSystem(){
	        system1 = new SoftwareSystem("Ubuntu");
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
		 Assertions.assertThrows(IllegalArgumentException.class, () -> {
	            system1.setSystemName(nullName);
	        });
		 
	 }
	 
	 @Test
	 public void canGetID() {
		 
		// Expected id without jpa creating it is null - could change test later
		Assertions.assertEquals(null,system1.getId());
	 }
	 
	 
	 
}
