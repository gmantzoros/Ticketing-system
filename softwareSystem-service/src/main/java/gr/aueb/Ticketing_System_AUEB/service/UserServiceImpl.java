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

import java.util.List;

@RequestScoped
public class UserServiceImpl {

    @Inject
    TicketRepository _ticketRepo;

    @Inject
    UserRepository _userRepo;

    @Inject
    SoftwareSystemRepository _softSysRepo;

    /**
     * Creates a new customer if they do not already exist
     * @param customer The customer to be added to the database
     * @return Whether the operation succeeded
     */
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

    /**
     * Creates a new engineer if they do not already exist
     * @param engineer The engineer to be added to the database
     * @return Whether the operation was successful
     */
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

    /**
     * Searches database for a customer with the requested id
     * @param customerId The given id
     * @return The customer that was found or null
     */
    public Customer getCustomerById(int customerId) {
        return _userRepo.getCustomerById(customerId);
    }

    /**
     * Searches database for an engineer with the requested id
     * @param engineerId The given id
     * @return The engineer that was found or null
     */
    public Engineer getEngineerById(int engineerId) {
        return _userRepo.getEngineerById(engineerId);
    }

    /**
     * Check whether a username exists in the database
     * @param username The requested username
     * @return Whether the username existed in the database
     */
    public boolean userNameExists(String username){
        return _userRepo.userNameExists(username);
    }

    /**
     * Searches the database for a user with the given email and password combination
     * @param username The requested username
     * @param password The requested password
     * @return The user matching the username and password combination
     */
    public User findByUsernameAndPassword(String username, String password) {
        // Find user with the given username and password
        return _userRepo.find("SELECT u FROM User u WHERE u.userName = ?1 AND u.password = ?2", username, password).firstResult();
    }

    /**
     * Updates the personal information of the user with the given id
     * @param id The requested id
     * @param newUserInfo The new information
     */
    public void updateUser(Integer id, User newUserInfo){
        _userRepo.updateUser(id,newUserInfo);
    }

    /**
     * Updates the software system that an engineer is responsible for.
     * @param engId The requested id of the engineer.
     * @param softSysId The requested id of the software system.
     * @return Whether the update operation was successful
     */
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

    /**
     * Extracts the engineers assigned to a specific software system based on its id
     * @param softSystId The id of the required software system
     * @return The list of engineers assigned to the system
     */
    public List<Engineer> getEngineersOfSoftSystem(int softSystId){
        return _userRepo.find("SELECT e FROM Engineer e WHERE e.assignedSystem.id = ?1", softSystId).list();
    }

    /**
     * Updated the performance info of the engineer with the requested id.
     * @param engId The requested id.
     */
    public void updatePerformanceOfEngineer(int engId){
        // Calculate the newest performance based on closed tickets
        var performance = _ticketRepo.getPerformance(engId);

        //No closed tickets means that performance cannot be calculated
        if(performance != null){
            _userRepo.setEngineerPerformance(engId,performance);
        }
    }

    /**
     * Deletes a customer with the given id.
     * @param custId The given customer id.
     */
    public void deleteCustomerById(int custId){
        //First we delete the dms that belong to the specific customer
        _ticketRepo.deleteMessagesByUserId(custId);

        //Go to every ticket that this customer has and null its field
        _ticketRepo.unassignCustomerFromTickets(custId);

        //Delete the user
        _userRepo.deleteById(custId);
    }

    /**
     * Deletes an engineer with the given id.
     * @param engId The given engineer id.
     */
    public void deleteEngineerById(int engId){
        //First we delete the dms that belong to the specific engineer
        _ticketRepo.deleteMessagesByUserId(engId);

        //Go to every ticket that this engineer has and null its field
        _ticketRepo.unassignEngineerFromTickets(engId);

        //Delete the user
        _userRepo.deleteById(engId);
    }
}