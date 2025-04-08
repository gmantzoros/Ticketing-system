package gr.aueb.ticketMicroservice.infrastructure.rest.representation;

import gr.aueb.ticketMicroservice.domain.DiscussionMessage;
import gr.aueb.ticketMicroservice.domain.Ticket;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mapstruct.factory.Mappers;

import java.time.LocalDateTime;
import java.util.ArrayList;

public class DiscussionMessageMapperTests
{
    private static final LocalDateTime DATETIME_1 = LocalDateTime.of(2024, 2, 2,12,45);
    private static final LocalDateTime DATETIME_2 = LocalDateTime.of(2024, 3, 7,12,45);
    private DiscussionMessage _dm;

    @BeforeEach
    public void setup(){

        //Dependencies
        var custId = 10001;

        // Create DM for tests
        _dm = new DiscussionMessage("Starting message",DATETIME_1);
        _dm.setUserId(custId);
        _dm.setTicket(new Ticket());

        // Create DM representation for tests
        DiscussionMessageRepresentation _dmRepr = new DiscussionMessageRepresentation();
        _dmRepr.userId = 2; //User ID
        _dmRepr.content="It was fixed! Thanks";
        _dmRepr.sentTime = DATETIME_2;
    }

    @Test
    public void canMapDiscMessage(){
        //Act:  DM to DM representation
        var dmRepr = Mappers.getMapper(DiscussionMessageMapper.class).toRepresentation(_dm);

        //Assert
        Assertions.assertNotNull(dmRepr);
        Assertions.assertEquals(_dm.getContent() , dmRepr.content);
        Assertions.assertEquals(_dm.getSentTime(), dmRepr.sentTime);
        Assertions.assertEquals(_dm.getUserId(), dmRepr.userId);
        Assertions.assertEquals(_dm.getTicket().getId(), dmRepr.ticketId);
    }

    @Test
    public void canMapDiscMessageList(){
        //Arrange
        var dmList = new ArrayList<DiscussionMessage>();
        dmList.add(_dm);
        dmList.add(_dm);
        dmList.add(_dm);

        //Act
        var dmReprList = Mappers.getMapper(DiscussionMessageMapper.class).toRepresentationList(dmList);

        //Assert
        Assertions.assertNotNull(dmReprList);
        Assertions.assertEquals(3, dmReprList.size());

        var dmRepr = dmReprList.get(2);
        Assertions.assertNotNull(dmRepr);
        Assertions.assertEquals(_dm.getContent() , dmRepr.content);
        Assertions.assertEquals(_dm.getSentTime(), dmRepr.sentTime);
        Assertions.assertEquals(_dm.getUserId(), dmRepr.userId);
        Assertions.assertEquals(_dm.getTicket().getId(), dmRepr.ticketId);
    }

}
