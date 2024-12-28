package gr.aueb.Ticketing_System_AUEB.persistence;

import gr.aueb.Ticketing_System_AUEB.domain.Customer;
import gr.aueb.Ticketing_System_AUEB.domain.User;
import io.quarkus.hibernate.orm.panache.PanacheRepositoryBase;
import jakarta.enterprise.context.RequestScoped;

import java.util.List;

@RequestScoped
public class UserRepository implements PanacheRepositoryBase<User,Integer> {

    public List<Customer> getCustomers() {

        return find("Select c from Customer c").list();
    }

    public List<Customer> getEngineers() {

        return find("Select e from Engineer e").list();
    }

    public List<Customer> getAdmins() {

        return find("Select a from Admin a").list();
    }
}
