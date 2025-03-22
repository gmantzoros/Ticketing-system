package gr.aueb.softwareSystemMicroservice.infrastructure.persistence;

import gr.aueb.softwareSystemMicroservice.domain.SoftwareSystem;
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
        var optionalSystem = findSystemById(id);

		optionalSystem.ifPresent(system -> {
            system.setSystemName(name);
            persist(system);
        });
	}
}
