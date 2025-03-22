package gr.aueb.softwareSystemMicroservice.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "softwaresystems")
public class SoftwareSystem {

	// Fields
	@Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Integer id;
	
	@Column(name="system_name", length=200, nullable=false, unique = true)
	private String systemName;

	/**
	 * Default Constructor
	 */
	public SoftwareSystem(){}

	/**
	 * Helper constructor with args
	 * @param systemName The name of the system to eb created
	 */
	public SoftwareSystem(String systemName) {
		this.systemName = systemName;
	}

	// getters and setters
	//TODO: Try to move this to helper constructor
	public void setId(Integer id) {
        this.id = id;
    }

	public Integer getId() {
        return id;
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
