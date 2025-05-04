package gr.aueb.softwareSystemMicroservice.services;

import gr.aueb.softwareSystemMicroservice.domain.SoftwareSystem;

import gr.aueb.softwareSystemMicroservice.infrastructure.client.UserClient;
import gr.aueb.softwareSystemMicroservice.infrastructure.persistence.SoftwareSystemRepository;
import gr.aueb.softwareSystemMicroservice.util.CallServiceResult;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.WebApplicationException;
import org.eclipse.microprofile.faulttolerance.CircuitBreaker;
import org.eclipse.microprofile.faulttolerance.Timeout;
import org.eclipse.microprofile.rest.client.inject.RestClient;

import java.util.List;

@RequestScoped
public class SoftwareSystemServiceImpl {

    @Inject
    private SoftwareSystemRepository _softwareSysRepo;

    @Inject
    @RestClient
    private UserClient _userClient;

    /**
     * Creates a new software system if there is not one with the same name
     * @param softwareSystem The new software system
     * @return Whether the operation was successful
     */
    public boolean tryCreateSoftwareSystem(SoftwareSystem softwareSystem){

        // Check if the software system with the same name already exists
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
    @Timeout(1500)
    @CircuitBreaker(requestVolumeThreshold = 5, failureRatio = 0.6, delay = 10000)
    public CallServiceResult tryDeleteSystemById(int systemId){

        // Check if the requested id exists
        var system = _softwareSysRepo.findById(systemId);
        if(system==null) return CallServiceResult.FAILURE;

        try{
            // Unassign the engineers assigned on this system
            _userClient.unassignEngineerSoftwareSystem(systemId);
            //Note: tickets stay for archive purposes
        }
        catch (WebApplicationException e){
            return CallServiceResult.FAILURE;
        }

        // Delete the system
        _softwareSysRepo.getEntityManager().remove(system);
        _softwareSysRepo.getEntityManager().flush();
        _softwareSysRepo.getEntityManager().detach(system);
        return CallServiceResult.SUCCESS;
    }

}
