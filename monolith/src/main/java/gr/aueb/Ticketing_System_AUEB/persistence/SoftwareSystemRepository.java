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
}
