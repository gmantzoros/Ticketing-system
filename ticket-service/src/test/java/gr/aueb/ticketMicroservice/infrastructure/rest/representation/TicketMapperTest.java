package gr.aueb.ticketMicroservice.infrastructure.rest.representation;

import gr.aueb.ticketMicroservice.domain.Ticket;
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
        var engineerId = 3;
        var customerId = 4;
        var softSysId = 8;

        //SUT
        _ticket = new Ticket();
        _ticket.setDescription("My folders are gone!");
        _ticket.setCreatedTime(_DATETIME1);
        _ticket.setClosedTime(_DATETIME2);
        _ticket.setOpen(false);
        _ticket.setReviewScore(3);

        _ticket.setSoftwareSystemId(softSysId);
        _ticket.setEngineerId(engineerId);
        _ticket.setCustomerId(customerId);

        //add another ticket
        _ticket2 = new Ticket();
        _ticket2.setDescription("My files are gone!");
        _ticket2.setCreatedTime(_DATETIME1);
        _ticket2.setOpen(true);
        _ticket2.setSoftwareSystemId(softSysId);
        _ticket2.setEngineerId(engineerId);
        _ticket2.setCustomerId(customerId);


        //SUT
        _ticketRepr = new TicketRepresentation();
        _ticketRepr.description = "My folders are gone!";
        _ticketRepr.createdTime = _DATETIME1;
        _ticketRepr.closedTime = _DATETIME2;
        _ticketRepr.isOpen = false;
        _ticketRepr.reviewScore = 3;

        _ticketRepr.softwareSystemId = softSysId;
        _ticketRepr.engineerId = engineerId;
        _ticketRepr.customerId = customerId;

        //add another ticker representation
        _ticketRepr2 = new TicketRepresentation();
        _ticketRepr2.description = "My files are gone!";
        _ticketRepr2.createdTime = _DATETIME1;
        _ticketRepr2.isOpen = true;
        _ticketRepr2.softwareSystemId = softSysId;
        _ticketRepr2.engineerId = engineerId;
        _ticketRepr2.customerId = customerId;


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
        Assertions.assertEquals(_ticket.getEngineerId(), ticketRepr.engineerId);
        Assertions.assertEquals(_ticket.getCustomerId(), ticketRepr.customerId);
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
        Assertions.assertEquals(_ticket.getEngineerId(), ticketRepr.engineerId);
        Assertions.assertEquals(_ticket.getCustomerId(), ticketRepr.customerId);

        var ticketRepr2 = ticketReprList.get(1);
        Assert.assertNotNull(ticketRepr2);
        Assertions.assertEquals(_ticket2.getDescription(), ticketRepr2.description);
        Assertions.assertEquals(_ticket2.getOpen()       , ticketRepr2.isOpen);
        Assertions.assertEquals(_ticket2.getCreatedTime(), ticketRepr2.createdTime);
        Assertions.assertEquals(_ticket2.getClosedTime() , ticketRepr2.closedTime);
        Assertions.assertEquals(_ticket2.getReviewScore(), ticketRepr2.reviewScore);
        Assertions.assertEquals(_ticket2.getEngineerId(), ticketRepr2.engineerId);
        Assertions.assertEquals(_ticket2.getCustomerId(), ticketRepr2.customerId);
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
        Assertions.assertEquals(_ticketRepr.engineerId, ticket.getEngineerId());
        Assertions.assertEquals(_ticketRepr.customerId, ticket.getCustomerId());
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
        Assertions.assertEquals(_ticketRepr.engineerId, ticket.getEngineerId());
        Assertions.assertEquals(_ticketRepr.customerId, ticket.getCustomerId());

        var ticket2 = ticketList.get(1);
        Assert.assertNotNull(ticket2);
        Assertions.assertEquals(_ticketRepr2.description, ticket2.getDescription());
        Assertions.assertEquals(_ticketRepr2.isOpen, ticket2.getOpen());
        Assertions.assertEquals(_ticketRepr2.createdTime, ticket2.getCreatedTime());
        Assertions.assertEquals(_ticketRepr2.closedTime, ticket2.getClosedTime());
        Assertions.assertEquals(_ticketRepr2.reviewScore, ticket2.getReviewScore());
        Assertions.assertEquals(_ticketRepr2.engineerId, ticket2.getEngineerId());
        Assertions.assertEquals(_ticketRepr2.customerId, ticket2.getCustomerId());

    }
}
