package gr.aueb.Ticketing_System_AUEB.persistence;

import gr.aueb.Ticketing_System_AUEB.domain.Customer;
import jakarta.persistence.EntityManager;
import jakarta.persistence.Query;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class CustomerJPATest
{
    EntityManager em;

    @BeforeEach
    public void setup()
    {
        Initializer initializer = new Initializer();
        initializer.prepareData();

        em = JpaUtil.getCurrentEntityManager();
    }

    @Test
    public void initializerIsValid() {
        //It will fail if a dB error occurs
    }

    @Test
    public void canCreateCustomer()
    {
        //Initializer has inserted 2 customers in db
        Query query =  em.createQuery("select c from Customer c");
        List<Customer> customersFromDb = query.getResultList();

        Customer c1 = customersFromDb.get(0);
        var firstNameC1= c1.getFirstName();
        var lastNameC1 = c1.getLastName();
        var mailC1     = c1.getEmail();
        var userNameC1 = c1.getUserName();
        var passwordC1 = c1.getPassword();

        Customer c2 = customersFromDb.get(1);
        var firstNameC2= c2.getFirstName();
        var lastNameC2 = c2.getLastName();
        var mailC2     = c2.getEmail();
        var userNameC2 = c2.getUserName();
        var passwordC2 = c2.getPassword();

        assertEquals(2, customersFromDb.size());
        assertEquals("Bob",firstNameC1);
        assertEquals("Brown",lastNameC1);
        assertEquals("Bob@mail.com",mailC1);
        assertEquals("BobTheUser",userNameC1);
        assertEquals("BobSecurePw",passwordC1);
        assertEquals("George",firstNameC2);
        assertEquals("Ross",lastNameC2);
        assertEquals("George@mail.com",mailC2);
        assertEquals("GeorgeR",userNameC2);
        assertEquals("BetterPw",passwordC2);
    }
}

