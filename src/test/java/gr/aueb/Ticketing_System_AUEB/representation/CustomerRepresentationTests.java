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
        Assertions.assertEquals(cust.getPassword() ,reprCust.password );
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
        Assertions.assertEquals(cust.getPassword()  ,custRepr.password );
        var custRepr2= reprCustList.get(1);
        Assertions.assertEquals(cust2.getFirstName(),custRepr2.firstName);
        Assertions.assertEquals(cust2.getLastName() ,custRepr2.lastName );
        Assertions.assertEquals(cust2.getEmail()    ,custRepr2.email    );
        Assertions.assertEquals(cust2.getUserName() ,custRepr2.userName );
        Assertions.assertEquals(cust2.getPassword() ,custRepr2.password );
    }
}
