package gr.aueb.userMicroservice.service;


import gr.aueb.userMicroservice.domain.Customer;
import gr.aueb.userMicroservice.domain.Engineer;
import gr.aueb.userMicroservice.domain.User;
import gr.aueb.userMicroservice.infrastructure.client.SoftwareSystemClient;
import gr.aueb.userMicroservice.infrastructure.client.TicketClient;
import gr.aueb.userMicroservice.infrastructure.persistence.UserRepository;
import gr.aueb.userMicroservice.infrastructure.rest.representation.PerformanceMapper;
import gr.aueb.userMicroservice.util.CallServiceResult;
import jakarta.enterprise.context.RequestScoped;
import jakarta.inject.Inject;
import jakarta.transaction.Transactional;
import jakarta.ws.rs.ProcessingException;
import jakarta.ws.rs.WebApplicationException;
import org.eclipse.microprofile.faulttolerance.CircuitBreaker;
import org.eclipse.microprofile.faulttolerance.Retry;
import org.eclipse.microprofile.faulttolerance.Timeout;
import org.eclipse.microprofile.rest.client.inject.RestClient;

import java.util.List;

@RequestScoped
public class UserServiceImpl {

    @Inject
    @RestClient
    private SoftwareSystemClient _softwareSystemClient;

    @Inject
    @RestClient
    private TicketClient _ticketClient;

    @Inject
    private PerformanceMapper _performanceMapper;

    @Inject
    private UserRepository _userRepo;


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
     * Searches database for customers
     * @return The list of customers found
     */
    public List<Customer> getCustomers() {
        return _userRepo.find("Select c from Customer c").list();
    }

    /**
     * Searches database for engineers
     * @return The list of engineers found
     */
    public List<Engineer> getEngineers() {
        return _userRepo.find("Select e from Engineer e").list();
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
     * @param newSoftSysId The requested id of the software system.
     * @return Whether the update operation was successful
     */
    @Timeout(2000)
    //@Retry(maxRetries = 1)
    @CircuitBreaker(requestVolumeThreshold = 5, failureRatio = 0.6, delay = 20000)
    public CallServiceResult updateSoftSysOfEngineer(int engId, int newSoftSysId){

        // Try to get Engineer with given engId
        var engineer = _userRepo.getEngineerById(engId);
        if(engineer==null){
            return CallServiceResult.FAILURE;
        }

        //Try to Get SoftwareSystem with given Id (api call)
        try{
            var softsysRepr = _softwareSystemClient.getSystemById(newSoftSysId);

            // Update the software system of the engineer
            engineer.setSoftwareSystemId(softsysRepr.id);
            _userRepo.persist(engineer);
            return CallServiceResult.SUCCESS;
        }
        catch (WebApplicationException e) { //40X returned
            return CallServiceResult.FAILURE;
        }
    }

    /**
     * Extracts the engineers assigned to a specific software system based on its id
     * @param softSystId The id of the required software system
     * @return The list of engineers assigned to the system
     */
    public List<Engineer> getEngineersOfSoftSystem(int softSystId){
        return _userRepo.find("SELECT e FROM Engineer e WHERE e.softwareSystemId = ?1", softSystId).list();
    }

    /**
     * Find engineers with the requested software system id and sets their system id to null.
     * @param systemId The requested software system id.
     */
    @Transactional
    public void unassignSystemFromEngineers(int systemId) {

        var query = _userRepo.getEntityManager()
                .createQuery("UPDATE Engineer e SET e.softwareSystemId = 0 WHERE e.softwareSystemId = :systemId")
                .setParameter("systemId", systemId);
        query.executeUpdate();
    }

    /**
     * Updated the performance info of the engineer with the requested id.
     * @param engId The requested id.
     */
    public CallServiceResult updatePerformanceOfEngineer(int engId){

        //get engineer
        var existingEng = getEngineerById(engId);
        if(existingEng ==null) return CallServiceResult.FAILURE;

        try {
            var performanceRepr = _ticketClient.getPerformanceByEngineerId(engId);
            var newPerformance = _performanceMapper.toPerformance(performanceRepr);

            //set performance of engineer
            existingEng.setPerformance(newPerformance);
            _userRepo.persistAndFlush(existingEng);
            return CallServiceResult.SUCCESS;
        }
        catch (WebApplicationException e) {
            return CallServiceResult.FAILURE;
        }
        catch (ProcessingException e) {
            return CallServiceResult.TIMEOUT;
        }
    }


    /**
     * Deletes a customer with the given id.
     * @param custId The given customer id.
     */
    public CallServiceResult deleteCustomerById(int custId){

        // Delete customer's open tickets
        try{
            _ticketClient.deleteOpenTicketsOfCustomer(custId);

            //Delete the user
            _userRepo.deleteById(custId);
            return CallServiceResult.SUCCESS;
        }
        catch (ProcessingException e) {
            return CallServiceResult.TIMEOUT;
        }

    }

    /**
     * Deletes an engineer with the given id.
     * @param engId The given engineer id.
     */
    public CallServiceResult deleteEngineerById(int engId){

        try{
            // Unassign engineer's open tickets (api-call)
            _ticketClient.unassignOpenTicketsOfEngineer(engId);

            //Delete the engineer
            _userRepo.deleteById(engId);
            return CallServiceResult.SUCCESS;
        }
        catch (ProcessingException e) {
            return CallServiceResult.TIMEOUT;
        }
    }
}