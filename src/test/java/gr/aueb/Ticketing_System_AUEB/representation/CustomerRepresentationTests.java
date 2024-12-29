package gr.aueb.Ticketing_System_AUEB.representation;

import gr.aueb.Ticketing_System_AUEB.domain.Customer;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.sql.Array;
import java.util.ArrayList;
import java.util.List;

public class CustomerRepresentationTests
{
    @Test
    public void canMapCustomerRepresentation(){
        //Arrange
        var custRepr = new CustomerRepresentation();
        custRepr.firstName="bob";
        custRepr.lastName = "ross";
        custRepr.email ="bob@mail.com";
        custRepr.userName ="bobTheUser";
        custRepr.password="bobsbSecurePw";

        //Act
        var cust = Mappers.getMapper( CustomerMapper.class ).toCustomer(custRepr);

        //Assert
        Assertions.assertNotNull(cust);
        Assertions.assertEquals(custRepr.firstName, cust.getFirstName());
        Assertions.assertEquals(custRepr.lastName ,cust.getLastName());
        Assertions.assertEquals(custRepr.email    ,cust.getEmail() );
        Assertions.assertEquals(custRepr.userName ,cust.getUserName());
        Assertions.assertEquals(custRepr.password ,cust.getPassword());
    }

    @Test
    public void canMapCustomerRepresentationList(){
        //Arrange
        var custRepr = new CustomerRepresentation();
        custRepr.firstName="bob";
        custRepr.lastName = "ross";
        custRepr.email ="bob@mail.com";
        custRepr.userName ="bobTheUser";
        custRepr.password="bobsbSecurePw";

        var custRepr2 = new CustomerRepresentation();
        custRepr2.firstName="bob2";
        custRepr2.lastName = "ross2";
        custRepr2.email ="bob2@mail.com";
        custRepr2.userName ="bobTheUser2";
        custRepr2.password="bobsbSecurePw2";

        var custReprList = new ArrayList<CustomerRepresentation>();
        custReprList.add(custRepr);
        custReprList.add(custRepr2);

        //Act
        var custList = Mappers.getMapper( CustomerMapper.class ).toCustomerList(custReprList);

        //Assert
        Assertions.assertNotNull(custList);
        Assertions.assertEquals(2,custList.size());

        var cust = custList.get(0);
        Assertions.assertEquals(custRepr.firstName, cust.getFirstName());
        Assertions.assertEquals(custRepr.lastName ,cust.getLastName());
        Assertions.assertEquals(custRepr.email    ,cust.getEmail() );
        Assertions.assertEquals(custRepr.userName ,cust.getUserName());
        Assertions.assertEquals(custRepr.password ,cust.getPassword());

        var cust2 = custList.get(1);
        Assertions.assertEquals(custRepr2.firstName, cust2.getFirstName());
        Assertions.assertEquals(custRepr2.lastName ,cust2.getLastName());
        Assertions.assertEquals(custRepr2.email    ,cust2.getEmail() );
        Assertions.assertEquals(custRepr2.userName ,cust2.getUserName());
        Assertions.assertEquals(custRepr2.password ,cust2.getPassword());
    }

    @Test
    public void canMapCustomer(){
        //Arrange
        var cust = new Customer("bob","ross","bob@mail.com","bobTheUser","bobsbSecurePw");

        //Act
        var reprCust = Mappers.getMapper( CustomerMapper.class ).toRepresentation(cust);

        //Assert
        Assertions.assertNotNull(reprCust);
        Assertions.assertEquals(cust.getFirstName(),reprCust.firstName);
        Assertions.assertEquals(cust.getLastName() ,reprCust.lastName );
        Assertions.assertEquals(cust.getEmail()    ,reprCust.email    );
        Assertions.assertEquals(cust.getUserName() ,reprCust.userName );
        Assertions.assertNull(reprCust.password);
    }

    @Test
    public void canMapCustomerList(){
        //Arrange
        var cust  = new Customer("bob","ross","bob@mail.com","bobTheUser","bobsbSecurePw");
        var cust2 = new Customer("bob2","ross2","bob2@mail.com","bobTheUser2","bobsbSecurePw2");
        var custList = new ArrayList<Customer>();
        custList.add(cust);
        custList.add(cust2);

        //Act
        var reprCustList = Mappers.getMapper( CustomerMapper.class ).toRepresentationList(custList);

        //Assert
        Assertions.assertNotNull(reprCustList);
        Assertions.assertEquals(2, reprCustList.size());

        var custRepr = reprCustList.get(0);
        Assertions.assertEquals(cust.getFirstName() ,custRepr.firstName);
        Assertions.assertEquals(cust.getLastName()  ,custRepr.lastName );
        Assertions.assertEquals(cust.getEmail()     ,custRepr.email    );
        Assertions.assertEquals(cust.getUserName()  ,custRepr.userName );
        Assertions.assertNull(custRepr.password);
        var custRepr2= reprCustList.get(1);
        Assertions.assertEquals(cust2.getFirstName(),custRepr2.firstName);
        Assertions.assertEquals(cust2.getLastName() ,custRepr2.lastName );
        Assertions.assertEquals(cust2.getEmail()    ,custRepr2.email    );
        Assertions.assertEquals(cust2.getUserName() ,custRepr2.userName );
        Assertions.assertNull(custRepr2.password);
    }
}
