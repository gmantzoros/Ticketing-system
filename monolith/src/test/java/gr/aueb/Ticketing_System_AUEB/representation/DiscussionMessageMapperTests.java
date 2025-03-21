package gr.aueb.Ticketing_System_AUEB.representation;

import gr.aueb.Ticketing_System_AUEB.domain.Customer;
import gr.aueb.Ticketing_System_AUEB.domain.DiscussionMessage;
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
    private DiscussionMessageRepresentation _dmRepr;

    @BeforeEach
    public void setup(){
        var cust= new Customer("Bob","Brown","Bob@mail.com","BobTheUser","BobPassword");

        _dm = new DiscussionMessage("Starting message",DATETIME_1);
        _dm.setUser(cust);

        _dmRepr = new DiscussionMessageRepresentation();
        _dmRepr.userName = "JackAwesomeUser";
        _dmRepr.content="It was fixed! Thanks";
        _dmRepr.sentTime = DATETIME_2;
    }

    @Test
    public void canMapDiscMessage(){
        //Act
        var dmRepr = Mappers.getMapper(DiscussionMessageMapper.class).toRepresentation(_dm);

        //Assert
        Assertions.assertNotNull(dmRepr);
        Assertions.assertEquals(_dm.getContent() , dmRepr.content);
        Assertions.assertEquals(_dm.getSentTime(), dmRepr.sentTime);
        Assertions.assertEquals(_dm.getUser().getUserName(), dmRepr.userName);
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
        Assertions.assertEquals(_dm.getUser().getUserName(), dmRepr.userName);
    }

}
