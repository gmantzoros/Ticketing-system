package gr.aueb.Ticketing_System_AUEB.service;

import gr.aueb.Ticketing_System_AUEB.domain.SoftwareSystem;
import gr.aueb.Ticketing_System_AUEB.persistence.SoftwareSystemRepository;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

import java.util.List;

@RequestScoped
public class SoftwareSystemServiceImpl {

    @Inject
    SoftwareSystemRepository _softwareSysRepo;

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

    public boolean tryDeleteSystemById(int systemId){
        var system = _softwareSysRepo.findSystemById(systemId);
        if(system.isEmpty()) return false;

        _softwareSysRepo.deleteSystemById(systemId);
        return true;
    }



}
