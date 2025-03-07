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

    public SoftwareSystem findSystemById(int systemId){
        return _softwareSysRepo.findById(systemId);
    }

    public SoftwareSystem findSystemByName(String systemName){
        return _softwareSysRepo.find("systemName",systemName).firstResult();
    }

    @Transactional
    public void persistNewSystem(SoftwareSystem softwareSystem){
        _softwareSysRepo.persist(softwareSystem);
    }

    public List<SoftwareSystem> getSystems() {
        return _softwareSysRepo.getSystems();
    }

    public void updateSystemName(int id, String systemName){
        _softwareSysRepo.updateSystemName(id, systemName);
    }

    @Transactional
    public boolean tryDeleteSystemById(int systemId){
        var system = _softwareSysRepo.findSystemById(systemId);
        if(system.isEmpty()) return false;

        deleteSystemById(systemId);
        return true;
    }

    @Transactional
    public void deleteSystemById(Integer systemId) {

        //remove the system from the engineer's responsible system
        _userRepo.unassignSystemFromEngineers(systemId);

        //remove the system from the tickets, tickets need to stay for archive purposes
        _ticketRepo.unassignSystemFromTickets(systemId);

        // Check if the system exists and delete it
        SoftwareSystem system = _softwareSysRepo.findById(systemId);
        if (system != null) {
            _softwareSysRepo.getEntityManager().remove(system);
            _softwareSysRepo.getEntityManager().flush();
            _softwareSysRepo.getEntityManager().detach(system);
        }
    }

}
