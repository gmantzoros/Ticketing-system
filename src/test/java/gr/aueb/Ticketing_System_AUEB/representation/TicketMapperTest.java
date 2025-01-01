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

    //SUT
    private TicketRepresentation _ticketRepr;
    private TicketRepresentation _ticketRepr2;

    @BeforeEach
    public void setup(){

        //Dependencies - Representations
        var softSysRepr = new SoftwareSystemRepresentation();
        softSysRepr.id = 6;
        softSysRepr.systemName = "Windows 8";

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

        //add another ticket
        _ticket2 = new Ticket();
        _ticket2.setDescription("My files are gone!");
        _ticket2.setCreatedTime(_DATETIME1);
        _ticket2.setOpen(true);
        _ticket2.setSoftwareSystem(softSys);
        _ticket2.setEngineer(engineer);
        _ticket2.setCustomer(cust);

        
        //SUT
        _ticketRepr = new TicketRepresentation();
        _ticketRepr.description = "My folders are gone!";
        _ticketRepr.createdTime = _DATETIME1;
        _ticketRepr.closedTime = _DATETIME2;
        _ticketRepr.isOpen = false;
        _ticketRepr.reviewScore = 3;

        _ticketRepr.softwareSystem = softSysRepr;
        _ticketRepr.engineer = "BobTheUser3";
        _ticketRepr.customer = "JackAwesomeUser";

        //add another ticker representation
        _ticketRepr2 = new TicketRepresentation();
        _ticketRepr2.description = "My files are gone!";
        _ticketRepr2.createdTime = _DATETIME1;
        _ticketRepr2.isOpen = true;
        _ticketRepr2.softwareSystem = softSysRepr;
        _ticketRepr2.engineer = "BobTheUser3";
        _ticketRepr2.customer = "JackAwesomeUser";
        
        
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
        Assertions.assertEquals(_ticket.getEngineer().getUserName(), ticketRepr.engineer);
        Assertions.assertEquals(_ticket.getCustomer().getUserName(), ticketRepr.customer);

        //Check software system representation field
        var softSysRepr = ticketRepr.softwareSystem;
        Assert.assertNotNull(softSysRepr);
        Assertions.assertEquals(_ticket.getSoftwareSystem().getId(), softSysRepr.id);
        Assertions.assertEquals(_ticket.getSoftwareSystem().getSystemName(), softSysRepr.systemName);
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
        Assertions.assertEquals(_ticket.getEngineer().getUserName(), ticketRepr.engineer);
        Assertions.assertEquals(_ticket.getCustomer().getUserName(), ticketRepr.customer);

        var ticketRepr2 = ticketReprList.get(1);
        Assert.assertNotNull(ticketRepr2);
        Assertions.assertEquals(_ticket2.getDescription(), ticketRepr2.description);
        Assertions.assertEquals(_ticket2.getOpen()       , ticketRepr2.isOpen);
        Assertions.assertEquals(_ticket2.getCreatedTime(), ticketRepr2.createdTime);
        Assertions.assertEquals(_ticket2.getClosedTime() , ticketRepr2.closedTime);
        Assertions.assertEquals(_ticket2.getReviewScore(), ticketRepr2.reviewScore);
        Assertions.assertEquals(_ticket2.getEngineer().getUserName(), ticketRepr2.engineer);
        Assertions.assertEquals(_ticket2.getCustomer().getUserName(), ticketRepr2.customer);

        //Check software system representation field
        var softSysRepr = ticketRepr.softwareSystem;
        Assert.assertNotNull(softSysRepr);
        Assertions.assertEquals(_ticket.getSoftwareSystem().getId(), softSysRepr.id);
        Assertions.assertEquals(_ticket.getSoftwareSystem().getSystemName(), softSysRepr.systemName);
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
        Assertions.assertEquals(_ticketRepr.engineer, ticket.getEngineer().getUserName());
        Assertions.assertEquals(_ticketRepr.customer, ticket.getCustomer().getUserName());

        //Check software system entity field
        var softSys = ticket.getSoftwareSystem();
        Assert.assertNotNull(softSys);
        Assertions.assertEquals(_ticketRepr.softwareSystem.id, softSys.getId());
        Assertions.assertEquals(_ticketRepr.softwareSystem.systemName, softSys.getSystemName());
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
        Assertions.assertEquals(_ticketRepr.engineer, ticket.getEngineer().getUserName());
        Assertions.assertEquals(_ticketRepr.customer, ticket.getCustomer().getUserName());

        var ticket2 = ticketList.get(1);
        Assert.assertNotNull(ticket2);
        Assertions.assertEquals(_ticketRepr2.description, ticket2.getDescription());
        Assertions.assertEquals(_ticketRepr2.isOpen, ticket2.getOpen());
        Assertions.assertEquals(_ticketRepr2.createdTime, ticket2.getCreatedTime());
        Assertions.assertEquals(_ticketRepr2.closedTime, ticket2.getClosedTime());
        Assertions.assertEquals(_ticketRepr2.reviewScore, ticket2.getReviewScore());
        Assertions.assertEquals(_ticketRepr2.engineer, ticket2.getEngineer().getUserName());
        Assertions.assertEquals(_ticketRepr2.customer, ticket2.getCustomer().getUserName());

        //Check software system entity field
        var softSys = ticket.getSoftwareSystem();
        Assert.assertNotNull(softSys);
        Assertions.assertEquals(_ticketRepr.softwareSystem.id, softSys.getId());
        Assertions.assertEquals(_ticketRepr.softwareSystem.systemName, softSys.getSystemName());
    }
    
}
