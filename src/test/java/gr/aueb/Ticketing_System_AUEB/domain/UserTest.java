package gr.aueb.Ticketing_System_AUEB.domain;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

public class UserTest {

    @Test
    public void makeNamedUser()
    {
        User u1 = new User();
        u1.setFirstName("Bob");
        Assertions.assertEquals("Bob",u1.getFirstName());
    }
}
