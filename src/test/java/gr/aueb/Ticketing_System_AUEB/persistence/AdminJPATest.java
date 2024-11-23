package gr.aueb.Ticketing_System_AUEB.persistence;

import gr.aueb.Ticketing_System_AUEB.domain.Admin;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;
import jakarta.persistence.Query;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

public class AdminJPATest {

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
    public void canEditAdmin()
    {
        //Arrange-Act
        //Initializer has inserted an admin in db
        Query query =  em.createQuery("select a from Admin a");
        List<Admin> adminFromDb = query.getResultList();
        Admin ad = adminFromDb.get(0);

        //commit the change
        EntityTransaction tx = em.getTransaction();
        tx.begin();

        ad.setFirstName("NewBob");
        ad.setLastName("BrownNew");
        ad.setEmail("adminSecond@mail.com");
        ad.setUserName("adminNew");
        ad.setPassword("adminPwNew");

        em.persist(ad);
        tx.commit(); // Admin should be updated now

        //Extract again and check for the changed values
        adminFromDb = query.getResultList();
        Admin ad2 = adminFromDb.get(0);
        var firstName= ad2.getFirstName();
        var lastName = ad2.getLastName();
        var mail     = ad2.getEmail();
        var userName = ad2.getUserName();
        var password = ad2.getPassword();

        //Assert
        Assertions.assertEquals("NewBob",firstName);
        Assertions.assertEquals("BrownNew",lastName);
        Assertions.assertEquals("adminSecond@mail.com",mail);
        Assertions.assertEquals("adminNew",userName);
        Assertions.assertEquals("adminPwNew",password);
    }

    @Test
    public void canLoginWithValidUsernameAndPassword(){

        //Arrange
        String correctUserName = "admin";
        String correctPass = "adminPassword9578453";

        //Act
        Query validLoginQuery = em.createQuery(
                "select a from Admin a "
                + "where a.userName = :un "
                + "and a.password = :pw");
        validLoginQuery.setParameter("un", correctUserName);
        validLoginQuery.setParameter("pw", correctPass);

        List<Admin> adminList = validLoginQuery.getResultList();
        Admin validAdmin = adminList.get(0);

        //Assert
        Assertions.assertEquals(1,adminList.size());
        Assertions.assertEquals("BobTheAdmin",validAdmin.getFirstName());
        Assertions.assertEquals("AdminFamilyName",validAdmin.getLastName());
        Assertions.assertEquals("admin@mail.com",validAdmin.getEmail());
        Assertions.assertEquals("admin",validAdmin.getUserName());
        Assertions.assertEquals("adminPassword9578453",validAdmin.getPassword());
    }

    @Test
    public void cannotLoginWithInvalidCredentials()
    {
        //Arrange
        String correctUserName = "admin";
        String correctPass = "adminPassword9578453";
        String wrongUserName = "admiinnn";
        String wrongPass   = "adminPassword9578454";

        //Act
        //Admin inserts correct username and wrong password
        Query invalidPwLoginQuery = em.createQuery(
                "select a from Admin a "
                + "where a.userName = :un "
                + "and a.password = :pw");
        invalidPwLoginQuery.setParameter("un", correctUserName);
        invalidPwLoginQuery.setParameter("pw", wrongPass);

        List<Admin> adminListEmpty = invalidPwLoginQuery.getResultList();

        //Admin inserts wrong username and correct password
        Query invalidUnLoginQuery = em.createQuery(
                "select a from Admin a "
                + "where a.userName = :un "
                + "and a.password = :pw");
        invalidUnLoginQuery.setParameter("un", wrongUserName);
        invalidUnLoginQuery.setParameter("pw", correctPass);

        List<Admin> adminListEmpty2 = invalidUnLoginQuery.getResultList();

        //Assert
        Assertions.assertEquals(0,adminListEmpty.size());
        Assertions.assertEquals(0,adminListEmpty2.size());
    }
}
