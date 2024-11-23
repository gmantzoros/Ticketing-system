package gr.aueb.Ticketing_System_AUEB.persistence;

import gr.aueb.Ticketing_System_AUEB.domain.Customer;
import gr.aueb.Ticketing_System_AUEB.domain.Ticket;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Query;
import org.junit.jupiter.api.Assertions;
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
        //Initializer seeds the dB
        Initializer initializer = new Initializer();
        initializer.prepareData();

        //set the entity manager to be available in the tests below
        em = JpaUtil.getCurrentEntityManager();
    }

    @Test
    public void initializerIsValid() {
        //It will fail if a dB error occurs
    }

    @Test
    public void canCreateCustomer()
    {
        //Arrange-Act
        //Initializer has inserted 2 customers in db
        Query query =  em.createQuery("select c from Customer c");
        List<Customer> customersFromDb = query.getResultList(); //transaction automatically begins and is committed here

        //Extract the field of customers from dB for testing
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

        //Assert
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

    @Test
    public void canCreateMoreCustomers()
    {
        //Arrange-Act
        //Prepare a new customer object
        Customer c1 = new Customer();
        c1.setFirstName("NewBob");
        c1.setLastName("BrownNew");
        c1.setEmail("NEwBob@mail.com");
        c1.setUserName("BobTheUserNew");
        c1.setPassword("validPasswNew");

        //add c1 in db
        EntityTransaction tx = em.getTransaction();
        tx.begin();
        em.persist(c1);
        tx.commit();

        //Now there should be 3 customers in the dB
        Query query =  em.createQuery("select c from Customer c");
        List<Customer> customersFromDb = query.getResultList();

        //Assert
        assertEquals(3,customersFromDb.size());
    }

    @Test
    public void canEditCustomer()
    {
        //Arrange-Act
        //Initializer has inserted 2 customers in db
        Query query =  em.createQuery("select c from Customer c");
        List<Customer> customersFromDb = query.getResultList();
        Customer c1 = customersFromDb.get(0);

        //commit the change
        EntityTransaction tx = em.getTransaction();
        tx.begin();

        c1.setFirstName("NewBob");
        c1.setLastName("BrownNew");
        c1.setEmail("NEwBob@mail.com");
        c1.setUserName("BobTheUserNew");
        c1.setPassword("validPasswNew");

        em.persist(c1);
        tx.commit(); // C1 should be updated now

        //Extract again and check for the changed values
        List<Customer> customersFromDbNew = query.getResultList();
        Customer c3 = customersFromDbNew.get(0);
        var firstName= c3.getFirstName();
        var lastName = c3.getLastName();
        var mail     = c3.getEmail();
        var userName = c3.getUserName();
        var password = c3.getPassword();

        //Assert
        Assertions.assertEquals("NewBob",firstName);
        Assertions.assertEquals("BrownNew",lastName);
        Assertions.assertEquals("NEwBob@mail.com",mail);
        Assertions.assertEquals("BobTheUserNew",userName);
        Assertions.assertEquals("validPasswNew",password);
    }

    @Test
    public void canDeleteCustomers()
    {
        //Arrange-act
        //Get existing dB customers
        Query query =  em.createQuery("select c from Customer c");
        List<Customer> customersFromDb = query.getResultList();

        //Remove first customer from dB
        Customer c = customersFromDb.get(0);

        // Retrieve and delete associated tickets first
        Query ticketQuery = em.createQuery("select t from Ticket t where t.customer = :customer");
        ticketQuery.setParameter("customer", c);
        List<Ticket> tickets = ticketQuery.getResultList();

        EntityTransaction tx = em.getTransaction();
        tx.begin();
        //Remove tickets first
        for (Ticket ticket : tickets) {
            em.remove(ticket);
        }
        em.remove(c);
        tx.commit();

        //Now there should be only 1 customer in the dB
        Query queryNew =  em.createQuery("select c from Customer c");
        List<Customer> customersFromDbNew = queryNew.getResultList();

        //Assert
        assertEquals(2,customersFromDb.size());
        assertEquals(1,customersFromDbNew.size());
    }

    @Test
    public void canLoginWithValidUsernameAndPassword(){

        //Arrange
        String correctUserName = "BobTheUser";
        String correctPass = "BobSecurePw";

        //Act
        Query validLoginQuery = em.createQuery(
                "select c from Customer c "
                 + "where c.userName = :un "
                 + "and c.password = :pw");
        validLoginQuery.setParameter("un", correctUserName);
        validLoginQuery.setParameter("pw", correctPass);

        List<Customer> customerList = validLoginQuery.getResultList();
        Customer validCustomer = customerList.get(0);

        //Assert
        Assertions.assertEquals(1,customerList.size());
        Assertions.assertEquals("Bob",validCustomer.getFirstName());
        Assertions.assertEquals("Brown",validCustomer.getLastName());
        Assertions.assertEquals("Bob@mail.com",validCustomer.getEmail());
        Assertions.assertEquals("BobTheUser",validCustomer.getUserName());
        Assertions.assertEquals("BobSecurePw",validCustomer.getPassword());
    }

    @Test
    public void cannotLoginWithInvalidCredentials()
    {
        //Arrange
        String correctUserName = "BobTheUser";
        String correctPass = "BobSecurePw";
        String wrongUserName = "BobTheUserrr";
        String wrongPass = "BobSecurePwww";

        //Act
        //Customer inserts correct username and wrong password
        Query invalidPwLoginQuery = em.createQuery(
                "select c from Customer c "
                        + "where c.userName = :un "
                        + "and c.password = :pw");
        invalidPwLoginQuery.setParameter("un", correctUserName);
        invalidPwLoginQuery.setParameter("pw", wrongPass);

        List<Customer> customerListEmpty = invalidPwLoginQuery.getResultList();

        //Customer inserts wrong username and correct password
        Query invalidUnLoginQuery = em.createQuery(
                "select c from Customer c "
                        + "where c.userName = :un "
                        + "and c.password = :pw");
        invalidUnLoginQuery.setParameter("un", wrongUserName);
        invalidUnLoginQuery.setParameter("pw", correctPass);

        List<Customer> customerListEmpty2 = invalidUnLoginQuery.getResultList();

        //Assert
        Assertions.assertEquals(0,customerListEmpty.size());
        Assertions.assertEquals(0,customerListEmpty2.size());
    }
}

