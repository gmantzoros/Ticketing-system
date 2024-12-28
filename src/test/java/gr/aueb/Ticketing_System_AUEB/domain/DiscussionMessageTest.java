package gr.aueb.Ticketing_System_AUEB.domain;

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
            Integer id = 5555;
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

        boolean res = message.equals(null);

        Assertions.assertFalse(res,"DiscussionMessage should not be equal to null");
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

    @Test
    public void cannonBeEqualWithDifferentFields()
    {
        //Arrange

        //creating 2 random tickets
        Ticket t1 = new Ticket(LocalDateTime.now(), null, "System crash on startup", true, null);
        Ticket t2 = new Ticket(LocalDateTime.now(), LocalDateTime.now().plusDays(1), "No network", false, null);

        //creating 2 random customers
        Customer c1 = new Customer("Bob","Brown","Bob@mail.com","BobTheUser","BobSecurePw");
        Customer c2 = new Customer("George","Ross","George@mail.com","GeorgeR","BetterPw");

        //creating messages that differ in a single field
        //dm = new DiscussionMessage("Starting message",DATETIME_1);
        dm.setTicket(t1);
        dm.setUser(c1);

        DiscussionMessage dm2 = new DiscussionMessage();
        dm2.setContent("Starting message different");
        dm2.setTicket(t1);
        dm2.setUser(c1);

        DiscussionMessage dm3 = new DiscussionMessage();
        dm3.setContent("Starting message");
        dm3.setTicket(t2);
        dm3.setUser(c1);

        DiscussionMessage dm4 = new DiscussionMessage();
        dm4.setContent("Starting message");
        dm4.setTicket(t1);
        dm4.setUser(c2);

        //Act
        boolean res1 = dm.equals(dm2);
        boolean res2 = dm.equals(dm3);
        boolean res3 = dm.equals(dm4);

        //Assert
        assertFalse(res1);
        assertFalse(res2);
        assertFalse(res3);
    }

}
