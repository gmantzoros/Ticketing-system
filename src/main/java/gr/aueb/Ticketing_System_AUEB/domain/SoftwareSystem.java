package gr.aueb.Ticketing_System_AUEB.domain;

import jakarta.persistence.Entity;

public class SoftwareSystem {

	private String systemName;
	
	public SoftwareSystem(){
		
	}
	
	public SoftwareSystem(String systemName) {
		this.systemName = systemName;
		
	}
	
	public String getSystemName() {
		return systemName;
	}
	
	public void setSystemName(String systemName) {
		if(systemName == null)
        {
            throw new IllegalArgumentException("Software system name cannot be null");
        }
		this.systemName = systemName;
	}
}
