package gr.aueb.Ticketing_System_AUEB.domain;

import jakarta.persistence.*;

import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "softwaresystems")
public class SoftwareSystem {

	
	@Id
    @Column(name = "id")
    @GeneratedValue(strategy = GenerationType.AUTO)
    private Integer id;
	
	@Column(name="system_name", length=200, nullable=false, unique = true)
	private String systemName;

	//One Software system can have many responsible engineers
	@OneToMany(mappedBy = "assignedSystem",orphanRemoval = true, fetch = FetchType.LAZY)
	private Set<Engineer> responsibleEngineers = new HashSet<>();
	
	// getters and setters
	public SoftwareSystem(){
		
	}
	
	public SoftwareSystem(String systemName) {
		this.systemName = systemName;
		
	}
	
	public String getSystemName() {
		return systemName;
	}
	
	public void setId(Integer id) {
        this.id = id;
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

	/**
	 * Adds an engineer to the responsible engineers of the system
	 * @param e The engineer to be added to the responsible engineers of the system
	 */
	public void addResponsibleEngineer(Engineer e)
	{
		if(e == null){
			throw new IllegalArgumentException("Engineer cannot be null");
		}

		if (responsibleEngineers.contains(e)) {
			throw new IllegalArgumentException("Duplicate engineer cannot be added");
		}

		responsibleEngineers.add(e);
	}

	/**
	 * Removes an engineer from the responsible engineers of the system
	 * @param e The engineer to be removed from the responsible engineers of the system
	 */
	public void removeResponsibleEngineer(Engineer e)
	{
		if(e == null){
			throw new IllegalArgumentException("Engineer cannot be null");
		}

		responsibleEngineers.remove(e);
	}

	/**
	 * Get the engineers responsible for this software system
	 * @return the set of responsible engineers
	 */
	public Set<Engineer> getResponsibleEngineers()	{
		return responsibleEngineers;
	}
}
