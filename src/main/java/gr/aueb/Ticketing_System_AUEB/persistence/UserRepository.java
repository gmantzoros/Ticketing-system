package gr.aueb.Ticketing_System_AUEB.persistence;

import gr.aueb.Ticketing_System_AUEB.domain.Customer;
import gr.aueb.Ticketing_System_AUEB.domain.Engineer;
import gr.aueb.Ticketing_System_AUEB.domain.Performance;
import gr.aueb.Ticketing_System_AUEB.domain.User;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.RequestScoped;

import java.util.List;

@RequestScoped
public class UserRepository implements PanacheRepositoryBase<User,Integer> {

    public List<Customer> getCustomers() {

        return find("Select c from Customer c").list();
    }

    public Customer getCustomerById(int customerId) {

        return find("Select c from Customer c WHERE c.id=?1",customerId).firstResult();
    }

    public List<Customer> getEngineers() {

        return find("Select e from Engineer e").list();
    }

    public Engineer getEngineerById(int enginnerId) {

        return find("Select e from Engineer e WHERE e.id=?1",enginnerId).firstResult();
    }

    public List<Customer> getAdmins() {

        return find("Select a from Admin a").list();
    }

    public boolean exists(int id){

        var existingUser = find("SELECT u FROM User u WHERE u.Id=?1",id).firstResult();
        if(existingUser==null) return false;
        return true;
    }

    public void updateUser(Integer id, User newUserInfo){

        if(newUserInfo == null) return;

        var existingUser = findById(id);
        if(existingUser==null) return;

        //overwrite the existing elements
        existingUser.setFirstName( newUserInfo.getFirstName() );
        existingUser.setLastName(  newUserInfo.getLastName()  );
        existingUser.setEmail(     newUserInfo.getEmail()     );
        existingUser.setUserName(  newUserInfo.getUserName() );
        existingUser.setPassword(  newUserInfo.getPassword()  );

        persistAndFlush(existingUser);
    }

    public boolean setEngineerPerformance(int engId, Performance newPerf){

        //get engineer
        var existingEng = getEngineerById(engId);
        if(existingEng ==null) return false;

        //set performance of engineer
        existingEng.setPerformance(newPerf);
        persistAndFlush(existingEng);
        return true;
    }

    public Performance getEngineerPerformance(int engineerId){

        if(engineerId<=0) return null;

        var existingUser = find("SELECT e FROM Engineer e WHERE e.id = ?1", engineerId).firstResult();
        if(existingUser==null) return null;

        var engineer = (Engineer)existingUser; //query format ensures that user is instance of Engineer
        return engineer.getPerformance();
    }

    public Customer findCustomerByUserName(String userName) {
        return find("userName", userName).firstResult();
    }

    public Engineer findEngineerByUserName(String userName) {
        return find("userName", userName).firstResult();
    }

    public boolean userNameExists(String userName){
        var existingUser = find("SELECT u FROM User u WHERE u.userName = ?1", userName).firstResult();
        if(existingUser==null) return false;
        return true;
    }

    public User findByUsernameAndPassword(String username, String password) {
        // Find user with the given username and password
        var existingUser = find("SELECT u FROM User u WHERE u.userName = ?1 AND u.password = ?2", username, password).firstResult();
        return existingUser;
    }

    public void deleteCustomerById(int custId){

        //First we delete the dms that belong to the specific customer
        var query = getEntityManager()
                .createQuery("DELETE FROM DiscussionMessage dm WHERE dm.user.id = :userId").setParameter("userId", custId);
        query.executeUpdate();

        //Go to every ticket that this customer has and null its field
        var query2 = getEntityManager()
        .createQuery("UPDATE Ticket t SET t.customer = null WHERE t.customer.id = :userId").setParameter("userId", custId);
        query2.executeUpdate();

        //Delete the user
        deleteById(custId);
    }

    public void deleteEngineerById(int engId){

        //First we delete the dms that belong to the specific engineer
        var query = getEntityManager()
                .createQuery("DELETE FROM DiscussionMessage dm WHERE dm.user.id = :userId").setParameter("userId", engId);
        query.executeUpdate();

        //Go to every ticket that this engineer has and null its field
        var query2 = getEntityManager()
                .createQuery("UPDATE Ticket t SET t.engineer = null WHERE t.engineer.id = :userId").setParameter("userId", engId);
        query2.executeUpdate();

        //Delete the user
        deleteById(engId);
    }
    
    public void unassignSystemFromEngineers(Integer systemId) {
        var query = getEntityManager()
                .createQuery("UPDATE Engineer e SET e.assignedSystem = null WHERE e.assignedSystem.id = :systemId")
                .setParameter("systemId", systemId);
        query.executeUpdate();
    }
}
