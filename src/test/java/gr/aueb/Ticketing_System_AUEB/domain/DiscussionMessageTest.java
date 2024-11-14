package gr.aueb.Ticketing_System_AUEB.domain;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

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
}
