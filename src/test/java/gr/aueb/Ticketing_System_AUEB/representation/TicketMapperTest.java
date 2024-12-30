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
    //SUT
    private TicketRepresentation _ticketRepr;
    private TicketRepresentation _ticketRepr2;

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
        
        //SUT
        _ticketRepr = new TicketRepresentation();
        _ticketRepr.description = "My folders are gone!";
        _ticketRepr.createdTime = _DATETIME1;
        _ticketRepr.closedTime = _DATETIME2;
        _ticketRepr.isOpen = false;
        _ticketRepr.reviewScore = 3;

        _ticketRepr.softwareSystem = softSysRepr;
        _ticketRepr.engineer = engineerRepr;
        _ticketRepr.customer = custRepr;

        _ticketRepr2 = new TicketRepresentation();
        _ticketRepr2.description = "My files are gone!";
        _ticketRepr2.createdTime = _DATETIME1;
        _ticketRepr2.isOpen = true;
        
        
    }

    @Test
    public void canMapTicket(){
        //Act
        var ticketRepr = Mappers.getMapper(TicketMapper.class).toRepresentation(_ticket);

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
    
    @Test
    public void canMapTicketRepresentation(){
        //Act
        var ticket = Mappers.getMapper(TicketMapper.class).toEntity(_ticketRepr);

        //Assert
        Assert.assertNotNull(ticket);
        Assertions.assertEquals(_ticketRepr.description, ticket.getDescription());
        Assertions.assertEquals(_ticketRepr.isOpen, ticket.getOpen());
        Assertions.assertEquals(_ticketRepr.createdTime, ticket.getCreatedTime());
        Assertions.assertEquals(_ticketRepr.closedTime, ticket.getClosedTime());
        Assertions.assertEquals(_ticketRepr.reviewScore, ticket.getReviewScore());

        //Check software system entity field
        var softSys = ticket.getSoftwareSystem();
        Assert.assertNotNull(softSys);
        Assertions.assertEquals(_ticketRepr.softwareSystem.id, softSys.getId());
        Assertions.assertEquals(_ticketRepr.softwareSystem.systemName, softSys.getSystemName());

        //Check engineer entity field
        var engineer = ticket.getEngineer();
        Assert.assertNotNull(engineer);
        Assertions.assertEquals(_ticketRepr.engineer.id, engineer.getId());
        Assertions.assertEquals(_ticketRepr.engineer.firstName, engineer.getFirstName());
        Assertions.assertEquals(_ticketRepr.engineer.lastName, engineer.getLastName());
        Assertions.assertEquals(_ticketRepr.engineer.email, engineer.getEmail());
        Assertions.assertEquals(_ticketRepr.engineer.userName, engineer.getUserName());
        Assertions.assertEquals(_ticketRepr.engineer.password, engineer.getPassword());

        //Check customer entity field
        var customer = ticket.getCustomer();
        Assert.assertNotNull(customer);
        Assertions.assertEquals(_ticketRepr.customer.id, customer.getId());
        Assertions.assertEquals(_ticketRepr.customer.firstName, customer.getFirstName());
        Assertions.assertEquals(_ticketRepr.customer.lastName, customer.getLastName());
        Assertions.assertEquals(_ticketRepr.customer.email, customer.getEmail());
        Assertions.assertEquals(_ticketRepr.customer.userName, customer.getUserName());
        Assertions.assertEquals(_ticketRepr.customer.password, customer.getPassword());
    }
    @Test
    public void canMapTicketRepresentationList(){
        //Arrange
        var ticketReprList = new ArrayList<TicketRepresentation>();
        ticketReprList.add(_ticketRepr);
        ticketReprList.add(_ticketRepr2);

        //Act
        var ticketList = Mappers.getMapper(TicketMapper.class).toEntityList(ticketReprList);

        //Assert
        Assertions.assertNotNull(ticketList);
        Assertions.assertEquals(2, ticketList.size());

        var ticket = ticketList.get(0);
        Assert.assertNotNull(ticket);
        Assertions.assertEquals(_ticketRepr.description, ticket.getDescription());
        Assertions.assertEquals(_ticketRepr.isOpen, ticket.getOpen());
        Assertions.assertEquals(_ticketRepr.createdTime, ticket.getCreatedTime());
        Assertions.assertEquals(_ticketRepr.closedTime, ticket.getClosedTime());
        Assertions.assertEquals(_ticketRepr.reviewScore, ticket.getReviewScore());

        var ticket2 = ticketList.get(1);
        Assert.assertNotNull(ticket2);
        Assertions.assertEquals(_ticketRepr2.description, ticket2.getDescription());
        Assertions.assertEquals(_ticketRepr2.isOpen, ticket2.getOpen());
        Assertions.assertEquals(_ticketRepr2.createdTime, ticket2.getCreatedTime());
        Assertions.assertEquals(_ticketRepr2.closedTime, ticket2.getClosedTime());
        Assertions.assertEquals(_ticketRepr2.reviewScore, ticket2.getReviewScore());

        //Check software system entity field
        var softSys = ticket.getSoftwareSystem();
        Assert.assertNotNull(softSys);
        Assertions.assertEquals(_ticketRepr.softwareSystem.id, softSys.getId());
        Assertions.assertEquals(_ticketRepr.softwareSystem.systemName, softSys.getSystemName());

        //Check engineer entity field
        var engineer = ticket.getEngineer();
        Assert.assertNotNull(engineer);
        Assertions.assertEquals(_ticketRepr.engineer.id, engineer.getId());
        Assertions.assertEquals(_ticketRepr.engineer.firstName, engineer.getFirstName());
        Assertions.assertEquals(_ticketRepr.engineer.lastName, engineer.getLastName());
        Assertions.assertEquals(_ticketRepr.engineer.email, engineer.getEmail());
        Assertions.assertEquals(_ticketRepr.engineer.userName, engineer.getUserName());
        Assertions.assertEquals(_ticketRepr.engineer.password, engineer.getPassword());

        //Check customer entity field
        var customer = ticket.getCustomer();
        Assert.assertNotNull(customer);
        Assertions.assertEquals(_ticketRepr.customer.id, customer.getId());
        Assertions.assertEquals(_ticketRepr.customer.firstName, customer.getFirstName());
        Assertions.assertEquals(_ticketRepr.customer.lastName, customer.getLastName());
        Assertions.assertEquals(_ticketRepr.customer.email, customer.getEmail());
        Assertions.assertEquals(_ticketRepr.customer.userName, customer.getUserName());
        Assertions.assertEquals(_ticketRepr.customer.password, customer.getPassword());
    }
    
}
