package gr.aueb.Ticketing_System_AUEB.representation;

import gr.aueb.Ticketing_System_AUEB.domain.Customer;
import gr.aueb.Ticketing_System_AUEB.domain.Engineer;
import gr.aueb.Ticketing_System_AUEB.domain.SoftwareSystem;
import gr.aueb.Ticketing_System_AUEB.domain.Ticket;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;
import org.wildfly.common.Assert;

import java.time.LocalDateTime;
import java.util.ArrayList;

public class TicketMapperTest
{
    private final LocalDateTime _DATETIME1 = LocalDateTime.of(2023, 10, 23, 14, 10);
    private final LocalDateTime _DATETIME2 = LocalDateTime.of(2023, 10, 26, 21, 11);

    //SUT
    private Ticket _ticket;
    private Ticket _ticket2;
    //private TicketRepresentation _ticketRepr;

    @BeforeEach
    public void setup(){

        //Dependencies - Representations
        var softSysRepr = new SoftwareSystemRepresentation();
        softSysRepr.id = 6;
        softSysRepr.systemName = "Windows 8";

        var engineerRepr = new EngineerRepresentation();
        engineerRepr.id = 8;
        engineerRepr.firstName = "Bob";
        engineerRepr.lastName  = "Smith";
        engineerRepr.email     = "Bob@mail.com";
        engineerRepr.userName  = "BobTheUser";
        engineerRepr.password  = "securePassword123";

        var custRepr = new CustomerRepresentation();
        custRepr.firstName="bob";
        custRepr.lastName = "ross";
        custRepr.email ="bob@mail.com";
        custRepr.userName ="bobTheUser";
        custRepr.password="bobsbSecurePw";

        //Dependencies - Entities
        SoftwareSystem softSys = new SoftwareSystem();
        softSys.setId(8);
        softSys.setSystemName("Windows 11");

        var engineer = new Engineer();
        engineer.setFirstName("Bob3");
        engineer.setLastName("Smith3");
        engineer.setEmail("Bob3@mail.com");
        engineer.setUserName("BobTheUser3");
        engineer.setPassword("securePassword1233");

        var cust = new Customer("jack","ross","jack@mail.com","JackAwesomeUser","jacksSecurePw");

        //SUT
        _ticket = new Ticket();
        _ticket.setDescription("My folders are gone!");
        _ticket.setCreatedTime(_DATETIME1);
        _ticket.setClosedTime(_DATETIME2);
        _ticket.setOpen(false);
        _ticket.setReviewScore(3);

        _ticket.setSoftwareSystem(softSys);
        _ticket.setEngineer(engineer);
        _ticket.setCustomer(cust);

        _ticket2 = new Ticket();
        _ticket2.setDescription("My files are gone!");
        _ticket2.setCreatedTime(_DATETIME1);
        _ticket2.setOpen(true);
    }

    @Test
    public void canMapTicket(){
        //Act
        var ticketRepr = Mappers.getMapper(TicketMapper.class).toRepresentationList(_ticket);

        //Assert
        Assert.assertNotNull(ticketRepr);
        Assertions.assertEquals(_ticket.getDescription(), ticketRepr.description);
        Assertions.assertEquals(_ticket.getOpen()       , ticketRepr.isOpen);
        Assertions.assertEquals(_ticket.getCreatedTime(), ticketRepr.createdTime);
        Assertions.assertEquals(_ticket.getClosedTime() , ticketRepr.closedTime);
        Assertions.assertEquals(_ticket.getReviewScore(), ticketRepr.reviewScore);

        //Check software system representation field
        var softSysRepr = ticketRepr.softwareSystem;
        Assert.assertNotNull(softSysRepr);
        Assertions.assertEquals(_ticket.getSoftwareSystem().getId(), softSysRepr.id);
        Assertions.assertEquals(_ticket.getSoftwareSystem().getSystemName(), softSysRepr.systemName);

        //Check engineer representation field
        var engRepr = ticketRepr.engineer;
        Assert.assertNotNull(engRepr);
        Assertions.assertEquals(_ticket.getEngineer().getId(), engRepr.id);
        Assertions.assertEquals(_ticket.getEngineer().getFirstName(), engRepr.firstName);
        Assertions.assertEquals(_ticket.getEngineer().getLastName() , engRepr.lastName);
        Assertions.assertEquals(_ticket.getEngineer().getEmail()    , engRepr.email);
        Assertions.assertEquals(_ticket.getEngineer().getUserName() , engRepr.userName);
        Assertions.assertNull(engRepr.password);//Password should not be visible to representation

        //Check customer representation field
        var custRepr = ticketRepr.customer;
        Assert.assertNotNull(custRepr);
        Assertions.assertEquals(_ticket.getCustomer().getId(), custRepr.id);
        Assertions.assertEquals(_ticket.getCustomer().getFirstName(), custRepr.firstName);
        Assertions.assertEquals(_ticket.getCustomer().getLastName() , custRepr.lastName);
        Assertions.assertEquals(_ticket.getCustomer().getEmail()    , custRepr.email);
        Assertions.assertEquals(_ticket.getCustomer().getUserName() , custRepr.userName);
        Assertions.assertNull(custRepr.password);//Password should not be visible to representation
    }

    @Test
    public void canMapTicketList(){
        //Arrange
        var ticketList = new ArrayList<Ticket>();
        ticketList.add(_ticket);
        ticketList.add(_ticket2);

        //Act
        var ticketReprList = Mappers.getMapper(TicketMapper.class).toRepresentationList(ticketList);

        //Assert
        Assertions.assertNotNull(ticketReprList);
        Assertions.assertEquals(2,ticketReprList.size());

        var ticketRepr = ticketReprList.get(0);
        Assert.assertNotNull(ticketRepr);
        Assertions.assertEquals(_ticket.getDescription(), ticketRepr.description);
        Assertions.assertEquals(_ticket.getOpen()       , ticketRepr.isOpen);
        Assertions.assertEquals(_ticket.getCreatedTime(), ticketRepr.createdTime);
        Assertions.assertEquals(_ticket.getClosedTime() , ticketRepr.closedTime);
        Assertions.assertEquals(_ticket.getReviewScore(), ticketRepr.reviewScore);

        var ticketRepr2 = ticketReprList.get(1);
        Assert.assertNotNull(ticketRepr2);
        Assertions.assertEquals(_ticket2.getDescription(), ticketRepr2.description);
        Assertions.assertEquals(_ticket2.getOpen()       , ticketRepr2.isOpen);
        Assertions.assertEquals(_ticket2.getCreatedTime(), ticketRepr2.createdTime);
        Assertions.assertEquals(_ticket2.getClosedTime() , ticketRepr2.closedTime);
        Assertions.assertEquals(_ticket2.getReviewScore(), ticketRepr2.reviewScore);

        //Check software system representation field
        var softSysRepr = ticketRepr.softwareSystem;
        Assert.assertNotNull(softSysRepr);
        Assertions.assertEquals(_ticket.getSoftwareSystem().getId(), softSysRepr.id);
        Assertions.assertEquals(_ticket.getSoftwareSystem().getSystemName(), softSysRepr.systemName);

        //Check engineer representation field
        var engRepr = ticketRepr.engineer;
        Assert.assertNotNull(engRepr);
        Assertions.assertEquals(_ticket.getEngineer().getId(), engRepr.id);
        Assertions.assertEquals(_ticket.getEngineer().getFirstName(), engRepr.firstName);
        Assertions.assertEquals(_ticket.getEngineer().getLastName() , engRepr.lastName);
        Assertions.assertEquals(_ticket.getEngineer().getEmail()    , engRepr.email);
        Assertions.assertEquals(_ticket.getEngineer().getUserName() , engRepr.userName);
        Assertions.assertNull(engRepr.password);//Password should not be visible to representation

        //Check customer representation field
        var custRepr = ticketRepr.customer;
        Assert.assertNotNull(custRepr);
        Assertions.assertEquals(_ticket.getCustomer().getId(), custRepr.id);
        Assertions.assertEquals(_ticket.getCustomer().getFirstName(), custRepr.firstName);
        Assertions.assertEquals(_ticket.getCustomer().getLastName() , custRepr.lastName);
        Assertions.assertEquals(_ticket.getCustomer().getEmail()    , custRepr.email);
        Assertions.assertEquals(_ticket.getCustomer().getUserName() , custRepr.userName);
        Assertions.assertNull(custRepr.password);//Password should not be visible to representation
    }
}
