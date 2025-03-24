package gr.aueb.ticketMicroservice.domain;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.fail;

public class DiscussionMessageTest
{
    private DiscussionMessage dm;

    //Some Datetime values for testing: 2nd Fed 2024 - 12:45 and 7th Mar 2024 - 12:45
    private static final LocalDateTime DATETIME_1 = LocalDateTime.of(2024, 2, 2,12,45);
    private static final LocalDateTime DATETIME_2 = LocalDateTime.of(2024, 3, 7,12,45);

    @BeforeEach
    public void makeMessage(){
        dm = new DiscussionMessage("Starting message",DATETIME_1);
    }

    //Testing getters and setters
    @Test
    public void canGetContentAndTime()
    {
        //Act
        String content = dm.getContent();
        LocalDateTime dateTime = dm.getSentTime();

        //Assert
        Assertions.assertEquals("Starting message",content);
        Assertions.assertEquals(DATETIME_1,dateTime);
    }

    @Test
    public void canSetContentAndTime()
    {
        //Act
        dm.setContent("A new message description");
        dm.setSentTime(DATETIME_2);

        //Assert
        Assertions.assertEquals("A new message description",dm.getContent());
        Assertions.assertEquals(DATETIME_2,dm.getSentTime());

    }

    @Test
    void testSetAndGetTicket() {
        DiscussionMessage message = new DiscussionMessage();
        Ticket expectedTicket = new Ticket();

        message.setTicket(expectedTicket);
        Assertions.assertEquals(expectedTicket, message.getTicket(), "Ticket should match the set value");
    }

    @Test
    void testSetAndGetUser() {
        DiscussionMessage message = new DiscussionMessage();
        Integer expectedUser_id = 1;

        message.setUserId(expectedUser_id);
        Assertions.assertEquals(expectedUser_id, message.getUserId(), "User should match the set value");
    }

    @Test
    void testSetAndGetId() {
        DiscussionMessage message = new DiscussionMessage();
        Integer expectedId = 1;

        // Id is only retrieved since it is auto-generated
        Assertions.assertNull(message.getId());
    }
}
