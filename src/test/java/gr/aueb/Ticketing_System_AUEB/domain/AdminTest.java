package gr.aueb.Ticketing_System_AUEB.domain;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;

public class AdminTest {

    private SoftwareSystem s1,s2;
    private Engineer e1,e2,e3;
    private Ticket t1,t2,t3,t4;
    private Admin admin;

    @BeforeEach
    public void setup(){
        admin = new Admin();
        s1 = new SoftwareSystem("Ubuntu");
        s2 = new SoftwareSystem("Windows 95");
        e1 = new Engineer();e1.setFirstName("Kwstas");
        e2 = new Engineer();e2.setFirstName("Giorgos");
        e3 = new Engineer();e3.setFirstName("Fanis");
        t1 = new Ticket(LocalDateTime.now(), null, "Fix critical bug", true, null);
        t2 = new Ticket(LocalDateTime.now(), null, "Fix critical bug2", true, null);
        t3 = new Ticket(LocalDateTime.now(), null, "Fix critical bug3", true, null);
        t4 = new Ticket(LocalDateTime.now(), null, "Fix critical bug4", true, null);

        //The two Engineers are assigned to the system s1, s2 has no engineers
        e1.setSystem(s1);
        e2.setSystem(s1);
        e3.setSystem(s1);
        s1.addResponsibleEngineer(e1);
        s1.addResponsibleEngineer(e2);
        s1.addResponsibleEngineer(e3);

        //All tickets belong to the software system s1
        t1.setSoftwareSystem(s1);
        t2.setSoftwareSystem(s1);
        t3.setSoftwareSystem(s1);
        t4.setSoftwareSystem(s1);

        //Add open tickets to the 2 engineers, e1 is busier than e2, e3 is free
        e1.addOpenTicket(t1);
        e1.addOpenTicket(t2);
        e1.addOpenTicket(t3);
        e2.addOpenTicket(t1);
        e2.addOpenTicket(t2);
    }

    @Test
    void validSetup(){
        Assertions.assertEquals(3,s1.getResponsibleEngineers().size());
    }


    @Test
    void canFindSuitableEngineer() {
        // Act
        Engineer suitableEngineer = Admin.findSuitableEngineer(t4);

        // Assert
        Assertions.assertNotNull(suitableEngineer);
        Assertions.assertEquals(e3, suitableEngineer, "Engineer with fewer open tickets should be chosen");
    }

    @Test
    void cannotFindSuitableEngineerForNullTicket() {
        // Arrange & Act & Assert
        IllegalArgumentException exception = Assertions.assertThrows(IllegalArgumentException.class, () -> {
            Admin.findSuitableEngineer(null);
        });

        Assertions.assertEquals("Ticket for assignment cannot be null", exception.getMessage());
    }

    @Test
    void cannotFindEngineerForTicketWithoutSoftwareSystem() {
        // This ticket ahs its software system as null
        Ticket t = new Ticket(LocalDateTime.now(), null, "Fix critical bug", true, null);

        // Act & Assert
        IllegalArgumentException exception = Assertions.assertThrows(IllegalArgumentException.class, () -> {
            Admin.findSuitableEngineer(t);
        });

        Assertions.assertEquals("Ticket for assignment must have a software system", exception.getMessage());
    }

    @Test
    void testFindSuitableEngineer_NoResponsibleEngineers() {
        //Ticket t is for s2, but s2 has no engineers available
        Ticket t = new Ticket(LocalDateTime.now(), null, "Fix critical bug4", true, null);
        t.setSoftwareSystem(s2);

        // Act & Assert
        IllegalArgumentException exception = Assertions.assertThrows(IllegalArgumentException.class, () -> {
            Admin.findSuitableEngineer(t);
        });

        Assertions.assertEquals("No engineers available for the requested system", exception.getMessage());
    }

}
