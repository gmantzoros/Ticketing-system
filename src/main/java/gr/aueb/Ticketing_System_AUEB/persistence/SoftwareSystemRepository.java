package gr.aueb.Ticketing_System_AUEB.persistence;

import gr.aueb.Ticketing_System_AUEB.domain.SoftwareSystem;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.RequestScoped;

import java.util.List;
import java.util.Optional;

@RequestScoped
public class SoftwareSystemRepository implements PanacheRepositoryBase<SoftwareSystem, Integer> {

	public List<SoftwareSystem> getSystems() {

		return find("Select s from SoftwareSystem s").list();
	}

	public Optional<SoftwareSystem> findSystemById(Integer id) {
		return findByIdOptional(id);
	}
	

	public void updateSystemName(Integer id, String name) {
        findSystemById(id).ifPresent(system -> {
            system.setSystemName(name);
            persist(system);
        });

	}
	
	public void deleteSystemById(Integer systemId) {
        
		//remove the system from the engineer's responsible system
		var query2 = getEntityManager()
                .createQuery("UPDATE Engineer e SET e.assignedSystem = null WHERE e.assignedSystem.id = :systemId").setParameter("systemId", systemId);
        query2.executeUpdate();
        
        //remove the system from the tickets, tickets need to stay for archive purposes
		var query3 = getEntityManager()
				.createQuery("UPDATE Ticket t SET t.softwareSystem = null WHERE t.softwareSystem.id = :systemId")
				.setParameter("systemId", systemId);
		query3.executeUpdate();
		
        // Check if the system exists and delete it
		SoftwareSystem system = findById(systemId);
	    if (system != null) {
	        getEntityManager().remove(system);
	        getEntityManager().flush();
	        getEntityManager().detach(system);
	    }
	    
		
    }
}
