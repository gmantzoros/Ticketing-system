package gr.aueb.Ticketing_System_AUEB.service;

import gr.aueb.Ticketing_System_AUEB.domain.Customer;
import gr.aueb.Ticketing_System_AUEB.domain.Engineer;
import gr.aueb.Ticketing_System_AUEB.domain.User;
import gr.aueb.Ticketing_System_AUEB.persistence.SoftwareSystemRepository;
import gr.aueb.Ticketing_System_AUEB.persistence.TicketRepository;
import gr.aueb.Ticketing_System_AUEB.persistence.UserRepository;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;

@RequestScoped
public class UserServiceImpl {

    @Inject
    TicketRepository _ticketRepo;

    @Inject
    UserRepository _userRepo;

    @Inject
    SoftwareSystemRepository _softSysRepo;

    @Transactional
    public boolean tryCreateCustomer(Customer customer){

        //Check if username exists
        var username = customer.getUserName();
        if(_userRepo.userNameExists(username)){
            return false;
        }

        _userRepo.persist(customer);
        return true;
    }

    @Transactional
    public boolean tryCreateEngineer(Engineer engineer){

        //Check if username exists
        var username = engineer.getUserName();
        if(_userRepo.userNameExists(username)){
            return false;
        }

        _userRepo.persist(engineer);
        return true;
    }

    public Customer getCustomerById(int customerId) {
        return _userRepo.getCustomerById(customerId);
    }

    public Engineer getEngineerById(int engineerId) {
        return _userRepo.getEngineerById(engineerId);
    }

    public boolean userNameExists(String username){
        return _userRepo.userNameExists(username);
    }

    public User findByUsernameAndPassword(String username, String password) {
        return _userRepo.findByUsernameAndPassword(username, password);
    }

    public void updateUser(Integer id, User newUserInfo){
        _userRepo.updateUser(id,newUserInfo);
    }

    public boolean updateSoftSysOfEngineer(int engId, int softSysId){

        // Try get Engineer with given Id
        var engineer = _userRepo.getEngineerById(engId);
        if(engineer==null){
            return false;
        }

        // Try Get SoftwareSystem with given Id
        var softSys = _softSysRepo.findSystemById(softSysId);
        if(softSys.isEmpty()){
            return false;
        }

        // Update the software system of the engineer
        engineer.setSystem(softSys.get());
        _userRepo.persist(engineer);
        return true;
    }

    public void updatePerformanceOfEngineer(int engId){
        // Calculate the newest performance based on closed tickets
        var performance = _ticketRepo.getPerformance(engId);

        //No closed tickets means that performance cannot be calculated
        if(performance != null){
            _userRepo.setEngineerPerformance(engId,performance);
        }
    }

    public void deleteCustomerById(int custId){
        //First we delete the dms that belong to the specific customer
        _ticketRepo.deleteMessagesByUserId(custId);

        //Go to every ticket that this customer has and null its field
        _ticketRepo.unassignCustomerFromTickets(custId);

        //Delete the user
        _userRepo.deleteById(custId);
    }

    public void deleteEngineerById(int engId){
        //First we delete the dms that belong to the specific engineer
        _ticketRepo.deleteMessagesByUserId(engId);

        //Go to every ticket that this engineer has and null its field
        _ticketRepo.unassignEngineerFromTickets(engId);

        //Delete the user
        _userRepo.deleteById(engId);
    }
}