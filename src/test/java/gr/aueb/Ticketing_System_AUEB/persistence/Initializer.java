package gr.aueb.Ticketing_System_AUEB.persistence;

import gr.aueb.Ticketing_System_AUEB.domain.*;
import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityTransaction;

import java.time.Duration;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;


public class Initializer {

    private final EntityManager em;

    public Initializer() {
        em = JpaUtil.getCurrentEntityManager();
    }
    
    public void eraseData() {
        EntityTransaction tx = em.getTransaction();
        tx.begin();
        //Add deletions of tables to clean db
        em.createNativeQuery("delete from discussion_messages").executeUpdate(); //delete discussion messages table
        em.createNativeQuery("delete from tasks").executeUpdate(); //delete tasks table
        em.createNativeQuery("delete from tickets").executeUpdate(); //delete tickets table
        em.createNativeQuery("delete from users").executeUpdate(); //delete users table
        em.createNativeQuery("delete from softwaresystems").executeUpdate(); //delete software systems table
        
        tx.commit();
    }
    
    public void prepareData() {
    	eraseData();

        //======Object Initializations======
        //Admin Creation
        Admin ad1 = new Admin();
        ad1.setFirstName("BobTheAdmin");
        ad1.setLastName("AdminFamilyName");
        ad1.setEmail("admin@mail.com");
        ad1.setUserName("admin");
        ad1.setPassword("adminPassword9578453");

        //Customer Creation
        //Note: Customer constructor utilizes the setters
        Customer c1 = new Customer("Bob","Brown","Bob@mail.com","BobTheUser","BobSecurePw");
        Customer c2 = new Customer("George","Ross","George@mail.com","GeorgeR","BetterPw");

        //Software System Creation
        SoftwareSystem system1 = new SoftwareSystem("Ubuntu");
        SoftwareSystem system2 = new SoftwareSystem("Windows 7");
        
        //Engineer Creation
        
       
        
        Engineer e1 = new Engineer("Nikos", "Smith", "Nikos@mail.com", "Nikos1","Nikospass", system1, 5.4f, Duration.ofMinutes(45), 75);
        
        Engineer e2 = new Engineer("Thanos", "Lock", "Thanos@mail.com", "Thanos2", "Thanospassword1", system2, 8.2f, Duration.ofMinutes(35), 122);
        

        //Ticket Creation
        //Constructor is (createdTime, closedTime, description, isOpen, reviewScore)
        Ticket ticket1 = new Ticket(LocalDateTime.now(), null, "System crash on startup", true, null); //Open Ticket
        ticket1.setCustomer(c1); //This is Customer1's Ticket
        ticket1.setSoftwareSystem(system1); //This ticket is associated to System1
        ticket1.setEngineer(e1); //This ticket is assigned to Engineer1

        Ticket ticket2 = new Ticket(LocalDateTime.now().minusDays(5), LocalDateTime.now(), "Login issues after update", false, 8); //Closed Ticket
        ticket2.setCustomer(c2); //This is Customer2's Ticket
        ticket2.setSoftwareSystem(system2); //This ticket is associated to System2
        ticket2.setEngineer(e2); //This ticket is assigned to Engineer2


        //Task Creation
        //Tasks for Ticket1 (system crash) (tasks not completed)
        Task diagnosisTask = new Task("Diagnose system crash cause", false);
        diagnosisTask.setTicket(ticket1); //This is Ticket1's Task 1

        Task logsAnalysisTask = new Task("Analyze system logs", false);
        logsAnalysisTask.setTicket(ticket1); //This is Ticket1's Task 2

        Task memoryCheckTask = new Task("Check memory usage and allocation", false);
        memoryCheckTask.setTicket(ticket1); //This is Ticket1's Task 3

        // Set task dependencies for ticket1
        //Task 1 is master Task --> Task 2 , Task3
        Set<Task> diagnosisPreviousTasks = new HashSet<>();
        diagnosisPreviousTasks.add(logsAnalysisTask); //Add Task 2 as previous Task
        diagnosisPreviousTasks.add(memoryCheckTask); //Add Task 3 as previous Task
        diagnosisTask.setPreviousTasks(diagnosisPreviousTasks); //Set previous tasks for Task 1

        // Tasks for ticket2 (Login issues) (Already completed)
        Task authCheckTask = new Task("Check authentication system", true);
        authCheckTask.setTicket(ticket2); //This is Ticket2's Task 1

        Task dbConnectionTask = new Task("Verify database connections", true);
        dbConnectionTask.setTicket(ticket2); //This is Ticket2's Task 2

        Task fixLoginTask = new Task("Fix login system bugs", true);
        fixLoginTask.setTicket(ticket2); //This is Ticket2's Task 3

        // Set task dependencies for ticket2
        //Task 3 is master Task --> Task 1, Task2
        Set<Task> fixLoginPreviousTasks = new HashSet<>();
        fixLoginPreviousTasks.add(authCheckTask); //Add Task 1 as previous task
        fixLoginPreviousTasks.add(dbConnectionTask); //Add Task 2 as previous task
        fixLoginTask.setPreviousTasks(fixLoginPreviousTasks); //Set previous tasks for task 3

        // Create Discussion Messages
        DiscussionMessage dm1 = new DiscussionMessage("System crash occurs when booting", LocalDateTime.now().minusDays(2));
        dm1.setTicket(ticket1); // Associate with Ticket 1
        dm1.setUser(c1); // Associated with Customer 1 who reported the issue

        DiscussionMessage dm2 = new DiscussionMessage("Analyzing logs. Found memory leak.", LocalDateTime.now().minusDays(1));
        dm2.setTicket(ticket1); // Associate with Ticket 1
        dm2.setUser(e1); // Associated with Engineer 1 who is handling the ticket

        DiscussionMessage dm3 = new DiscussionMessage("Issue resolved by updating drivers.", LocalDateTime.now());
        dm3.setTicket(ticket2); // Associate with Ticket 2
        dm3.setUser(e2); // Associated with Engineer 2 who is handling the ticket

        //======Transaction execution======
        EntityTransaction tx = em.getTransaction();
        tx.begin();
        //Persist Admins
        em.persist(ad1);

        //Persist Customers
        em.persist(c1);
        em.persist(c2);

        //Persist Software Systems
        em.persist(system1);
        em.persist(system2);

        //Persist Engineers
        em.persist(e1);
        em.persist(e2);

        //Persist Tickets
        em.persist(ticket1);
        em.persist(ticket2);
        //Persist Tasks
        //Ticket 1 Tasks
        em.persist(logsAnalysisTask);
        em.persist(memoryCheckTask);
        em.persist(diagnosisTask);

        //Ticket 2 Tasks
        em.persist(authCheckTask);
        em.persist(dbConnectionTask);
        em.persist(fixLoginTask);

        //Persist Discussion Messages
        em.persist(dm1);
        em.persist(dm2);
        em.persist(dm3);

        tx.commit();
        em.close();
    }
    
    
    
    
}