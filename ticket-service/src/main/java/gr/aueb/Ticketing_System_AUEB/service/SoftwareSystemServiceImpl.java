package gr.aueb.Ticketing_System_AUEB.service;

import gr.aueb.Ticketing_System_AUEB.domain.SoftwareSystem;
import gr.aueb.Ticketing_System_AUEB.persistence.SoftwareSystemRepository;
import gr.aueb.Ticketing_System_AUEB.persistence.TicketRepository;
import gr.aueb.Ticketing_System_AUEB.persistence.UserRepository;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.List;

@RequestScoped
public class SoftwareSystemServiceImpl {

    @Inject
    SoftwareSystemRepository _softwareSysRepo;

    //TODO: Replace with rest client
    @Inject
    TicketRepository _ticketRepo;

    //TODO: Replace with rest client
    @Inject
    UserRepository _userRepo;

    /**
     * Creates a new software system if there is not one with the same name
     * @param softwareSystem The new software system
     * @return Whether the operation was successful
     */
    public boolean tryCreateSoftwareSystem(SoftwareSystem softwareSystem){

        // Check if the software system already exists
        var systemName = softwareSystem.getSystemName();
        if (findSystemByName(systemName) != null) return false;

        // Save the new system in the database
        _softwareSysRepo.persist(softwareSystem);
        return true;
    }

    /**
     * Finds a software system with a requested id.
     * @param systemId The requested id.
     * @return The software system with the requested id or null
     */
    public SoftwareSystem findSystemById(int systemId){
        return _softwareSysRepo.findById(systemId);
    }

    /**
     * Finds a software system with a requested system name.
     * @param systemName The requested system name.
     * @return The software system with the requested id or null
     */
    public SoftwareSystem findSystemByName(String systemName){
        return _softwareSysRepo.find("systemName",systemName).firstResult();
    }

    /**
     * Finds all the software systems in the database
     * @return A list of the software systems in the database
     */
    public List<SoftwareSystem> getSystems() {
        return _softwareSysRepo.getSystems();
    }

    /**
     * Updates the name of the software system with the requested id, if it exists
     * @param id The id of the software system.
     * @param systemName The new name for the system.
     */
    public void updateSystemName(int id, String systemName){
        _softwareSysRepo.updateSystemName(id, systemName);
    }

    /**
     * Deletes the system with the requested id, if it exists.
     * @param systemId the requested system id
     * @return Whether the operation was successful
     */
    @Transactional
    public boolean tryDeleteSystemById(int systemId){

        // Check if the requested id exists
        var system = _softwareSysRepo.findById(systemId);
        if(system==null) return false;

        //remove the system from the engineer's responsible system
        _userRepo.unassignSystemFromEngineers(systemId);

        // Remove the system from the tickets, tickets need to stay for archive purposes
        _ticketRepo.unassignSystemFromTickets(systemId);

        // Delete the system
        _softwareSysRepo.getEntityManager().remove(system);
        _softwareSysRepo.getEntityManager().flush();
        _softwareSysRepo.getEntityManager().detach(system);
        return true;
    }

}
