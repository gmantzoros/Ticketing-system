package gr.aueb.Ticketing_System_AUEB.domain;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Field;
import java.time.LocalDateTime;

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
        User expectedUser = new User() {}; // Abstract class, instantiate as anonymous class

        message.setUser(expectedUser);
        Assertions.assertEquals(expectedUser, message.getUser(), "User should match the set value");
    }

    @Test
    void testSetAndGetId() {
        DiscussionMessage message = new DiscussionMessage();
        Integer expectedId = 1;

        // Id is only retrieved since it is auto-generated
        Assertions.assertNull(message.getId());
    }

    @Test
    public void testEqualsAndHashCode() {
        DiscussionMessage message1 = new DiscussionMessage("Test Message", LocalDateTime.now());
        DiscussionMessage message2 = new DiscussionMessage("Test Message", LocalDateTime.now());

        // Use reflection to set the IDs for testing
        try {
            Field idField = DiscussionMessage.class.getDeclaredField("id");
            idField.setAccessible(true);

            // Create fake IDs for the sake of the test
            Integer id = 123;
            idField.set(message1, id);
            idField.set(message2, id);

            // Testing equals
            Assertions.assertEquals(message1, message2, "DiscussionMessages with the same ID should be equal");
            Assertions.assertEquals(message2, message1, "Equals should be symmetric");

            // Testing hashCode
            Assertions.assertEquals(message1.hashCode(), message2.hashCode(), "DiscussionMessages with the same ID should have the same hashCode");

            // Testing not equals
            id = 456;  // Changing ID of message2
            idField.set(message2, id);

            Assertions.assertNotEquals(message1, message2, "DiscussionMessages with different IDs should not be equal");

        } catch (NoSuchFieldException | IllegalAccessException e) {
            fail("Failed to set ID using reflection: " + e.getMessage());
        }
    }

    @Test
    public void testEqualsWithNull() {
        DiscussionMessage message = new DiscussionMessage("Test Message", LocalDateTime.now());
        Assertions.assertNotEquals(null, message, "DiscussionMessage should not be equal to null");
    }

    @Test
    public void testEqualsWithAnotherObject() {
        DiscussionMessage message = new DiscussionMessage("Test Message", LocalDateTime.now());
        Ticket ticket = new Ticket();  // Assuming Ticket is another entity in your system

        Assertions.assertNotEquals(message, ticket, "DiscussionMessage should not be equal to Ticket");
    }

    @Test
    public void testEqualsSameObject() {
        DiscussionMessage message = new DiscussionMessage("Test Message", LocalDateTime.now());
        Assertions.assertEquals(message, message, "A DiscussionMessage should be equal to itself (reflexive property)");
    }

    @Test
    public void testEqualsDifferentClass() {
        DiscussionMessage message = new DiscussionMessage("Test Message", LocalDateTime.now());
        String otherObject = "Some string object";
        Assertions.assertNotEquals(message, otherObject, "A DiscussionMessage should not be equal to an object of a different class");
    }

}
