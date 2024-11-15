package gr.aueb.Ticketing_System_AUEB.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "softwaresystems")
public class SoftwareSystem {

	
	@Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Integer id;
	
	@Column(name="system_name", length=200, nullable=false, unique = true)
	private String systemName;
	
	public SoftwareSystem(){
		
	}
	
	public SoftwareSystem(String systemName) {
		this.systemName = systemName;
		
	}
	
	public String getSystemName() {
		return systemName;
	}
	
	public Integer getId() {
        return id;
    }
	
	public void setSystemName(String systemName) {
		if(systemName == null)
        {
            throw new IllegalArgumentException("Software system name cannot be null");
        }
		this.systemName = systemName;
	}
}
